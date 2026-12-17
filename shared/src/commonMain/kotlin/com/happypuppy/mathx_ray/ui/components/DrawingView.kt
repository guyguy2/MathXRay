package com.happypuppy.mathx_ray.ui.components

import com.happypuppy.mathx_ray.resources.Res
import com.happypuppy.mathx_ray.resources.a11y_piece_separator
import com.happypuppy.mathx_ray.resources.a11y_pieces_carried_in
import com.happypuppy.mathx_ray.resources.a11y_pieces_crossed_out
import com.happypuppy.mathx_ray.resources.a11y_pieces_regrouped_in
import com.happypuppy.mathx_ray.resources.a11y_pieces_traded_out
import com.happypuppy.mathx_ray.resources.a11y_proof_drawing
import com.happypuppy.mathx_ray.resources.label_place_hundreds
import com.happypuppy.mathx_ray.resources.label_place_ones
import com.happypuppy.mathx_ray.resources.label_place_tens
import com.happypuppy.mathx_ray.resources.a11y_count_hundreds
import com.happypuppy.mathx_ray.resources.a11y_count_ones
import com.happypuppy.mathx_ray.resources.a11y_count_tens
import com.happypuppy.mathx_ray.resources.a11y_count_thousands

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.happypuppy.mathx_ray.domain.DigitRange
import com.happypuppy.mathx_ray.domain.DrawingSummary
import com.happypuppy.mathx_ray.domain.MathOperation
import com.happypuppy.mathx_ray.domain.MathPlace
import com.happypuppy.mathx_ray.domain.Stage
import com.happypuppy.mathx_ray.domain.SubtractionDisplayState
import com.happypuppy.mathx_ray.domain.activeColumns
import com.happypuppy.mathx_ray.domain.drawingSummary
import com.happypuppy.mathx_ray.domain.isBorrowedTenStickSubtracted
import com.happypuppy.mathx_ray.domain.isBorrowedTenStickTraded
import com.happypuppy.mathx_ray.domain.isTenStickSubtracted
import com.happypuppy.mathx_ray.domain.isTenStickTraded
import com.happypuppy.mathx_ray.domain.subtractionDisplayState
import com.happypuppy.mathx_ray.ui.theme.LocalExtendedColors
import com.happypuppy.mathx_ray.ui.theme.LocalReducedMotion
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme

@Composable
fun DrawingView(
    state: SubtractionDisplayState,
    stage: Stage,
    digitRange: DigitRange,
    modifier: Modifier = Modifier,
) {
    val t = state.top
    val b = state.bottom
    val showHundreds = digitRange == DigitRange.Three
    val showTens = digitRange != DigitRange.One
    val description = drawingDescription(state.drawingSummary(stage, digitRange))
    val spotlight = stage.activeColumns(acrossZero = state.acrossZero)
    val effectStyle = when (stage) {
        Stage.Start -> XRayEffectStyle.None
        Stage.UngroupOnes, Stage.UngroupHundredsForOnes, Stage.UngroupTens -> XRayEffectStyle.Regroup
        else -> XRayEffectStyle.Scan
    }

    ProofDrawing(
        description = description,
        minBoardHeight = 124.dp,
        modifier = modifier,
        effectTrigger = stage,
        effectStyle = effectStyle,
    ) {
        if (showHundreds) {
            ProofPlace(
                label = stringResource(Res.string.label_place_hundreds),
                place = MathPlace.Hundreds,
                spotlight = spotlight.levelFor(MathPlace.Hundreds),
            ) {
                HundredsGrid(t.hundreds, b.hundreds, state.ungroupedTens, state.showResult)
            }
        }
        if (showTens) {
            ProofPlace(
                label = stringResource(Res.string.label_place_tens),
                place = MathPlace.Tens,
                spotlight = spotlight.levelFor(MathPlace.Tens),
            ) {
                TensRow(state)
            }
        }
        ProofPlace(
            label = stringResource(Res.string.label_place_ones),
            place = MathPlace.Ones,
            spotlight = spotlight.levelFor(MathPlace.Ones),
        ) {
            OnesGrid(t.ones, b.ones, state.ungroupedOnes, stage)
        }
    }
}

@Composable
internal fun drawingDescription(summary: DrawingSummary): String {
    val pieces = summary.places.map { place -> pieceCount(place.place, place.pieces + place.regroupedIn) }
    val separator = stringResource(Res.string.a11y_piece_separator)
    val regroupedIn = if (summary.operation == MathOperation.Addition) {
        Res.string.a11y_pieces_carried_in
    } else {
        Res.string.a11y_pieces_regrouped_in
    }

    return buildList {
        add(stringResource(Res.string.a11y_proof_drawing, pieces.joinToString(separator)))
        for (place in summary.places) {
            if (place.regroupedIn > 0) {
                add(stringResource(regroupedIn, pieceCount(place.place, place.regroupedIn)))
            }
            if (place.tradedOut > 0) {
                add(stringResource(Res.string.a11y_pieces_traded_out, pieceCount(place.place, place.tradedOut)))
            }
            if (place.crossedOut > 0) {
                add(stringResource(Res.string.a11y_pieces_crossed_out, pieceCount(place.place, place.crossedOut)))
            }
        }
    }.joinToString(" ")
}

@Composable
private fun pieceCount(place: MathPlace, count: Int): String = pluralStringResource(
    when (place) {
        MathPlace.Ones -> Res.plurals.a11y_count_ones
        MathPlace.Tens -> Res.plurals.a11y_count_tens
        MathPlace.Hundreds -> Res.plurals.a11y_count_hundreds
        MathPlace.Thousands -> Res.plurals.a11y_count_thousands
    },
    count,
    count,
)

@Composable
private fun HundredsGrid(total: Int, subtract: Int, tradedLast: Boolean, showResult: Boolean) {
    val colors = LocalExtendedColors.current
    val columns = if (total > 6) 3 else 2
    val blockSize = if (total > 6) 19.dp else 22.dp
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        val rows = (total + columns - 1) / columns
        for (r in 0 until rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                for (c in 0 until columns) {
                    val i = r * columns + c
                    if (i >= total) break
                    val isTraded = tradedLast && i == total - 1
                    val isSubtracted = showResult && i < subtract
                    TactileHundredFlat(
                        colors = colors.hundreds,
                        size = blockSize,
                        isSubtracted = isSubtracted,
                        isTraded = isTraded,
                        alpha = if (isTraded) 0.35f else 1f,
                    )
                }
            }
        }
    }
}

@Composable
private fun TensRow(state: SubtractionDisplayState) {
    val colors = LocalExtendedColors.current
    val reducedMotion = LocalReducedMotion.current
    val enterTransition = if (reducedMotion) {
        EnterTransition.None
    } else {
        slideInHorizontally(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
            initialOffsetX = { -it / 2 },
        ) + scaleIn(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
            initialScale = 0.8f,
        ) + fadeIn()
    }
    val exitTransition = if (reducedMotion) ExitTransition.None else fadeOut()

    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        for (i in 0 until state.top.tens) {
            val struck = state.isTenStickSubtracted(i) || state.isTenStickTraded(i)
            TactileTenStick(
                colors = colors.tens,
                height = 46.dp,
                width = 6.dp,
                struck = struck,
                alpha = if (struck) 0.35f else 1f,
            )
        }
        AnimatedVisibility(
            visible = state.ungroupedTens,
            enter = enterTransition,
            exit = exitTransition,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.padding(start = 2.dp)) {
                for (i in 0 until 10) {
                    val struck = state.isBorrowedTenStickSubtracted(i) || state.isBorrowedTenStickTraded(i)
                    TactileTenStick(
                        colors = colors.borrowedTens,
                        height = 38.dp,
                        width = 6.dp,
                        struck = struck,
                        alpha = if (struck) 0.35f else 1f,
                    )
                }
            }
        }
    }
}

@Composable
private fun OnesGrid(total: Int, subtract: Int, ungroupedOnes: Boolean, stage: Stage) {
    val colors = LocalExtendedColors.current
    val reducedMotion = LocalReducedMotion.current
    val enterTransition = if (reducedMotion) {
        EnterTransition.None
    } else {
        scaleIn(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
            initialScale = 0.65f,
        ) + slideInVertically(
            animationSpec = spring<IntOffset>(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
            initialOffsetY = { -it / 3 },
        ) + fadeIn()
    }
    val exitTransition = if (reducedMotion) ExitTransition.None else fadeOut()

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        val rows = (total + 4) / 5
        for (r in 0 until rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                for (c in 0 until 5) {
                    val i = r * 5 + c
                    if (i >= total) break
                    val onesSubtracted = stage != Stage.Start &&
                        stage != Stage.UngroupOnes &&
                        stage != Stage.UngroupHundredsForOnes
                    val isSubtracted = onesSubtracted && i < subtract
                    TactileOneDot(
                        colors = colors.ones,
                        struck = isSubtracted,
                        alpha = if (isSubtracted) 0.35f else 1f,
                    )
                }
            }
        }
        AnimatedVisibility(
            visible = ungroupedOnes,
            enter = enterTransition,
            exit = exitTransition,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                val extraRows = 2
                for (r in 0 until extraRows) {
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        for (c in 0 until 5) {
                            val i = r * 5 + c
                            val isSubtracted = i < (subtract - total)
                            TactileOneDot(
                                colors = colors.borrowedOnes,
                                struck = isSubtracted,
                                alpha = if (isSubtracted) 0.35f else 1f,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Preview
@Preview
@Composable
private fun DrawingViewPreview() {
    MathXRayTheme(dynamicColor = false) {
        val state = subtractionDisplayState(423, 156, Stage.Finish)
        DrawingView(state, Stage.Finish, DigitRange.Three, modifier = Modifier.padding(16.dp))
    }
}
