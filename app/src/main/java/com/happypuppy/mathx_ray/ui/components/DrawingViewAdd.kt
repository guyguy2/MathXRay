package com.happypuppy.mathx_ray.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.happypuppy.mathx_ray.R
import com.happypuppy.mathx_ray.domain.AdditionDisplayState
import com.happypuppy.mathx_ray.domain.AdditionStage
import com.happypuppy.mathx_ray.domain.DigitRange
import com.happypuppy.mathx_ray.domain.additionDisplayState
import com.happypuppy.mathx_ray.domain.drawingSummary
import com.happypuppy.mathx_ray.ui.theme.LocalExtendedColors
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme

@Composable
fun DrawingViewAdd(
    state: AdditionDisplayState,
    digitRange: DigitRange,
    modifier: Modifier = Modifier,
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

    ProofDrawing(description, minBoardHeight = 200.dp, modifier = modifier) {
        if (carriedToThousands > 0) {
            ProofPlace(stringResource(R.string.label_place_thousands)) {
                ThousandsCol(carriedToThousands)
            }
        }
        if (showHundreds) {
            ProofPlace(stringResource(R.string.label_place_hundreds)) {
                HundredsCol(a.hundreds, b.hundreds, carriedToHundreds)
            }
        }
        if (showTens) {
            ProofPlace(stringResource(R.string.label_place_tens)) {
                TensCol(a.tens, b.tens, carriedToTens)
            }
        }
        ProofPlace(stringResource(R.string.label_place_ones)) {
            OnesCol(a.ones, b.ones)
        }
    }
}

@Composable
private fun OnesCol(topCount: Int, bottomCount: Int) {
    val total = topCount + bottomCount
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        val rows = (total + 4) / 5
        for (r in 0 until rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                for (c in 0 until 5) {
                    val i = r * 5 + c
                    if (i >= total) break
                    val isFromBottom = i >= topCount
                    OneDot(faded = isFromBottom)
                }
            }
        }
    }
}

@Composable
private fun TensCol(topCount: Int, bottomCount: Int, carriedIn: Int) {
    val regular = topCount + bottomCount
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        val rows = (regular + 4) / 5
        for (r in 0 until rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                for (c in 0 until 5) {
                    val i = r * 5 + c
                    if (i >= regular) break
                    val isFromBottom = i >= topCount
                    TenStick(faded = isFromBottom)
                }
            }
        }
        if (carriedIn > 0) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                for (i in 0 until carriedIn) {
                    TenStick(faded = false, carried = true)
                }
            }
        }
    }
}

@Composable
private fun HundredsCol(topCount: Int, bottomCount: Int, carriedIn: Int) {
    val regular = topCount + bottomCount
    Column(verticalArrangement = Arrangement.spacedBy(3.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        val rows = (regular + 1) / 2
        for (r in 0 until rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                for (c in 0 until 2) {
                    val i = r * 2 + c
                    if (i >= regular) break
                    val isFromBottom = i >= topCount
                    HundredBlockAdd(faded = isFromBottom)
                }
            }
        }
        if (carriedIn > 0) {
            for (i in 0 until carriedIn) {
                HundredBlockAdd(faded = false, carried = true)
            }
        }
    }
}

@Composable
private fun ThousandsCol(count: Int) {
    val colors = LocalExtendedColors.current.thousands
    val shape = MaterialTheme.shapes.extraSmall
    Column(verticalArrangement = Arrangement.spacedBy(3.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        for (i in 0 until count) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(colors.fill, shape)
                    .border(1.5.dp, colors.outline, shape),
            )
        }
    }
}

@Composable
private fun OneDot(faded: Boolean) {
    val colors = LocalExtendedColors.current.ones
    Box(
        modifier = Modifier
            .size(10.dp)
            .background(colors.fill, CircleShape)
            .border(1.dp, colors.outline, CircleShape)
            .alpha(if (faded) 0.55f else 1f),
    )
}

@Composable
private fun TenStick(faded: Boolean, carried: Boolean = false) {
    val colors = LocalExtendedColors.current
    val shape = MaterialTheme.shapes.extraSmall
    Box(
        modifier = Modifier
            .width(5.dp)
            .height(40.dp)
            .background(colors.tens.fill, shape)
            .border(if (carried) 1.5.dp else 1.dp, if (carried) colors.carriedOutline else colors.tens.outline, shape)
            .alpha(if (faded) 0.55f else 1f),
    )
}

@Composable
private fun HundredBlockAdd(faded: Boolean, carried: Boolean = false) {
    val colors = LocalExtendedColors.current
    val shape = MaterialTheme.shapes.extraSmall
    Box(
        modifier = Modifier
            .size(20.dp)
            .background(colors.hundreds.fill, shape)
            .border(if (carried) 1.5.dp else 1.dp, if (carried) colors.carriedOutline else colors.hundreds.outline, shape)
            .alpha(if (faded) 0.55f else 1f),
    )
}

@Preview(showBackground = true, widthDp = 480, heightDp = 520)
@Preview(name = "font scale 2.0", showBackground = true, fontScale = 2f, widthDp = 480)
@Preview(name = "landscape phone", showBackground = true, device = "spec:width=891dp,height=411dp")
@Composable
private fun DrawingViewAddPreview() {
    MathXRayTheme(dynamicColor = false) {
        val state = additionDisplayState(256, 378, AdditionStage.Finish)
        DrawingViewAdd(state, DigitRange.Three, modifier = Modifier.padding(16.dp))
    }
}
