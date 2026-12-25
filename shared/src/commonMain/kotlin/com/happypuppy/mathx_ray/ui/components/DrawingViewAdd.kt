package com.happypuppy.mathx_ray.ui.components

import com.happypuppy.mathx_ray.resources.Res
import com.happypuppy.mathx_ray.resources.label_place_hundreds
import com.happypuppy.mathx_ray.resources.label_place_ones
import com.happypuppy.mathx_ray.resources.label_place_tens
import com.happypuppy.mathx_ray.resources.label_place_thousands

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.happypuppy.mathx_ray.domain.ActiveColumns
import com.happypuppy.mathx_ray.domain.AdditionDisplayState
import com.happypuppy.mathx_ray.domain.AdditionStage
import com.happypuppy.mathx_ray.domain.DigitRange
import com.happypuppy.mathx_ray.domain.MathPlace
import com.happypuppy.mathx_ray.domain.activeColumns
import com.happypuppy.mathx_ray.domain.additionDisplayState
import com.happypuppy.mathx_ray.domain.drawingSummary
import com.happypuppy.mathx_ray.ui.theme.LocalExtendedColors
import com.happypuppy.mathx_ray.ui.theme.LocalReducedMotion
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme

@Composable
fun DrawingViewAdd(
    state: AdditionDisplayState,
    digitRange: DigitRange,
    modifier: Modifier = Modifier,
    stage: AdditionStage? = null,
) {
    val a = state.top
    val b = state.bottom
    val carriedToTens = state.carriedToTens
    val carriedToHundreds = state.carriedToHundreds
    val carriedToThousands = state.carriedToThousands
    val showHundreds = digitRange == DigitRange.Three ||
        carriedToHundreds > 0 || a.hundreds + b.hundreds > 0
    val showTens = digitRange != DigitRange.One ||
        carriedToTens > 0 || a.tens + b.tens > 0

    val description = drawingDescription(state.drawingSummary(digitRange))
    val spotlight = stage?.activeColumns(state) ?: ActiveColumns()
    val effectStyle = when (stage) {
        null, AdditionStage.Start -> XRayEffectStyle.None
        AdditionStage.AddOnes -> if (state.showCarryToTens) XRayEffectStyle.Carry else XRayEffectStyle.Scan
        AdditionStage.AddTens -> if (state.showCarryToHundreds) XRayEffectStyle.Carry else XRayEffectStyle.Scan
        AdditionStage.AddHundreds -> if (state.showCarryToThousands) XRayEffectStyle.Carry else XRayEffectStyle.Scan
        AdditionStage.Finish -> XRayEffectStyle.Scan
    }

    ProofDrawing(
        description = description,
        minBoardHeight = 128.dp,
        modifier = modifier,
        effectTrigger = stage,
        effectStyle = effectStyle,
    ) {
        if (carriedToThousands > 0) {
            ProofPlace(
                label = stringResource(Res.string.label_place_thousands),
                place = MathPlace.Thousands,
                spotlight = spotlight.levelFor(MathPlace.Thousands),
            ) {
                ThousandsCol(carriedToThousands)
            }
        }
        if (showHundreds) {
            ProofPlace(
                label = stringResource(Res.string.label_place_hundreds),
                place = MathPlace.Hundreds,
                spotlight = spotlight.levelFor(MathPlace.Hundreds),
            ) {
                HundredsCol(a.hundreds, b.hundreds, carriedToHundreds)
            }
        }
        if (showTens) {
            ProofPlace(
                label = stringResource(Res.string.label_place_tens),
                place = MathPlace.Tens,
                spotlight = spotlight.levelFor(MathPlace.Tens),
            ) {
                TensCol(a.tens, b.tens, carriedToTens)
            }
        }
        ProofPlace(
            label = stringResource(Res.string.label_place_ones),
            place = MathPlace.Ones,
            spotlight = spotlight.levelFor(MathPlace.Ones),
        ) {
            OnesCol(a.ones, b.ones)
        }
    }
}

@Composable
private fun carryEnterTransition(): EnterTransition {
    if (LocalReducedMotion.current) return EnterTransition.None
    return slideInHorizontally(
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        initialOffsetX = { it / 2 },
    ) + scaleIn(
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        initialScale = 0.65f,
    ) + fadeIn()
}

@Composable
private fun OnesCol(topCount: Int, bottomCount: Int) {
    val colors = LocalExtendedColors.current
    val total = topCount + bottomCount
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        val rows = (total + 4) / 5
        for (r in 0 until rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                for (c in 0 until 5) {
                    val i = r * 5 + c
                    if (i >= total) break
                    val isFromBottom = i >= topCount
                    TactileOneDot(
                        colors = colors.ones,
                        alpha = if (isFromBottom) 0.58f else 1f,
                    )
                }
            }
        }
    }
}

@Composable
private fun TensCol(topCount: Int, bottomCount: Int, carriedIn: Int) {
    val colors = LocalExtendedColors.current
    val regular = topCount + bottomCount
    val stickHeight = if (regular > 10) 32.dp else 38.dp
    val exitTransition = if (LocalReducedMotion.current) ExitTransition.None else fadeOut()
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        val rows = (regular + 4) / 5
        for (r in 0 until rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                for (c in 0 until 5) {
                    val i = r * 5 + c
                    if (i >= regular) break
                    val isFromBottom = i >= topCount
                    TactileTenStick(
                        colors = colors.tens,
                        height = stickHeight,
                        width = 6.dp,
                        alpha = if (isFromBottom) 0.58f else 1f,
                    )
                }
            }
        }
        AnimatedVisibility(
            visible = carriedIn > 0,
            enter = carryEnterTransition(),
            exit = exitTransition,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                for (i in 0 until carriedIn) {
                    TactileTenStick(
                        colors = colors.tens,
                        height = stickHeight,
                        width = 6.dp,
                        outlineColor = colors.carriedOutline,
                        outlineWidth = 1.5.dp,
                    )
                }
            }
        }
    }
}

@Composable
private fun HundredsCol(topCount: Int, bottomCount: Int, carriedIn: Int) {
    val colors = LocalExtendedColors.current
    val regular = topCount + bottomCount
    val columns = when {
        regular > 8 -> 5
        regular > 4 -> 3
        else -> 2
    }
    val blockSize = when {
        regular > 8 -> 14.dp
        regular > 4 -> 18.dp
        else -> 22.dp
    }
    val exitTransition = if (LocalReducedMotion.current) ExitTransition.None else fadeOut()
    Column(verticalArrangement = Arrangement.spacedBy(3.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        val rows = (regular + columns - 1) / columns
        for (r in 0 until rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                for (c in 0 until columns) {
                    val i = r * columns + c
                    if (i >= regular) break
                    val isFromBottom = i >= topCount
                    TactileHundredFlat(
                        colors = colors.hundreds,
                        size = blockSize,
                        alpha = if (isFromBottom) 0.58f else 1f,
                    )
                }
            }
        }
        AnimatedVisibility(
            visible = carriedIn > 0,
            enter = carryEnterTransition(),
            exit = exitTransition,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                for (i in 0 until carriedIn) {
                    TactileHundredFlat(
                        colors = colors.hundreds,
                        size = blockSize,
                        outlineColor = colors.carriedOutline,
                        outlineWidth = 1.6.dp,
                    )
                }
            }
        }
    }
}

@Composable
private fun ThousandsCol(count: Int) {
    val colors = LocalExtendedColors.current.thousands
    Column(verticalArrangement = Arrangement.spacedBy(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        for (i in 0 until count) {
            TactileThousandCube(colors = colors, size = 30.dp)
        }
    }
}

@Preview
@Preview
@Preview
@Composable
private fun DrawingViewAddPreview() {
    MathXRayTheme(dynamicColor = false) {
        val state = additionDisplayState(256, 378, AdditionStage.Finish)
        DrawingViewAdd(state, DigitRange.Three, modifier = Modifier.padding(16.dp), stage = AdditionStage.Finish)
    }
}
