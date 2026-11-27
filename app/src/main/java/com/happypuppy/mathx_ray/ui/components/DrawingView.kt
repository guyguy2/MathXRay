package com.happypuppy.mathx_ray.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.happypuppy.mathx_ray.R
import com.happypuppy.mathx_ray.domain.DigitRange
import com.happypuppy.mathx_ray.domain.DrawingSummary
import com.happypuppy.mathx_ray.domain.MathOperation
import com.happypuppy.mathx_ray.domain.MathPlace
import com.happypuppy.mathx_ray.domain.Stage
import com.happypuppy.mathx_ray.domain.SubtractionDisplayState
import com.happypuppy.mathx_ray.domain.drawingSummary
import com.happypuppy.mathx_ray.domain.isBorrowedTenStickSubtracted
import com.happypuppy.mathx_ray.domain.isBorrowedTenStickTraded
import com.happypuppy.mathx_ray.domain.isTenStickSubtracted
import com.happypuppy.mathx_ray.domain.isTenStickTraded
import com.happypuppy.mathx_ray.domain.subtractionDisplayState
import com.happypuppy.mathx_ray.ui.theme.LocalExtendedColors
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme
import com.happypuppy.mathx_ray.ui.theme.PieceColors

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
    ProofDrawing(description, minBoardHeight = 160.dp, modifier = modifier) {
        if (showHundreds) {
            ProofPlace(stringResource(R.string.label_place_hundreds)) {
                HundredsGrid(t.hundreds, b.hundreds, state.ungroupedTens, state.showResult)
            }
        }
        if (showTens) {
            ProofPlace(stringResource(R.string.label_place_tens)) {
                TensRow(state)
            }
        }
        ProofPlace(stringResource(R.string.label_place_ones)) {
            OnesGrid(t.ones, b.ones, state.ungroupedOnes, stage)
        }
    }
}

@Composable
internal fun drawingDescription(summary: DrawingSummary): String {
    val pieces = summary.places.map { place -> pieceCount(place.place, place.pieces + place.regroupedIn) }
    val separator = stringResource(R.string.a11y_piece_separator)
    val regroupedIn = if (summary.operation == MathOperation.Addition) {
        R.string.a11y_pieces_carried_in
    } else {
        R.string.a11y_pieces_regrouped_in
    }

    return buildList {
        add(stringResource(R.string.a11y_proof_drawing, pieces.joinToString(separator)))
        for (place in summary.places) {
            if (place.regroupedIn > 0) {
                add(stringResource(regroupedIn, pieceCount(place.place, place.regroupedIn)))
            }
            if (place.tradedOut > 0) {
                add(stringResource(R.string.a11y_pieces_traded_out, pieceCount(place.place, place.tradedOut)))
            }
            if (place.crossedOut > 0) {
                add(stringResource(R.string.a11y_pieces_crossed_out, pieceCount(place.place, place.crossedOut)))
            }
        }
    }.joinToString(" ")
}

@Composable
private fun pieceCount(place: MathPlace, count: Int): String = pluralStringResource(
    when (place) {
        MathPlace.Ones -> R.plurals.a11y_count_ones
        MathPlace.Tens -> R.plurals.a11y_count_tens
        MathPlace.Hundreds -> R.plurals.a11y_count_hundreds
        MathPlace.Thousands -> R.plurals.a11y_count_thousands
    },
    count,
    count,
)

@Composable
private fun HundredsGrid(total: Int, subtract: Int, tradedLast: Boolean, showResult: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        val rows = (total + 1) / 2
        for (r in 0 until rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                for (c in 0 until 2) {
                    val i = r * 2 + c
                    if (i >= total) break
                    val isTraded = tradedLast && i == total - 1
                    val isSubtracted = showResult && i < subtract
                    HundredBlock(isTraded = isTraded, isSubtracted = isSubtracted)
                }
            }
        }
    }
}

@Composable
private fun HundredBlock(isTraded: Boolean, isSubtracted: Boolean) {
    val colors = LocalExtendedColors.current
    val shape = MaterialTheme.shapes.extraSmall
    Box(
        modifier = Modifier
            .size(22.dp)
            .background(colors.hundreds.fill, shape)
            .border(1.5.dp, colors.hundreds.outline, shape)
            .alpha(if (isTraded) 0.3f else 1f),
        contentAlignment = Alignment.Center,
    ) {
        if (isSubtracted) {
            Icon(Icons.Rounded.Close, contentDescription = null, tint = colors.pieceStrike, modifier = Modifier.size(16.dp))
        }
        if (isTraded) StrikeBar(color = colors.pieceStrike)
    }
}

@Composable
private fun TensRow(state: SubtractionDisplayState) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        for (i in 0 until state.top.tens) {
            TenStick(primary = true, subtracted = state.isTenStickSubtracted(i), traded = state.isTenStickTraded(i))
        }
        AnimatedVisibility(
            visible = state.ungroupedTens,
            enter = slideInHorizontally(initialOffsetX = { -it }) + fadeIn(),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.padding(start = 2.dp)) {
                for (i in 0 until 10) {
                    TenStick(
                        primary = false,
                        subtracted = state.isBorrowedTenStickSubtracted(i),
                        traded = state.isBorrowedTenStickTraded(i),
                    )
                }
            }
        }
    }
}

@Composable
private fun TenStick(primary: Boolean, subtracted: Boolean, traded: Boolean) {
    val colors = LocalExtendedColors.current
    val piece = if (primary) colors.tens else colors.borrowedTens
    val shape = MaterialTheme.shapes.extraSmall
    Box(
        modifier = Modifier
            .width(5.dp)
            .height(if (primary) 50.dp else 40.dp)
            .background(piece.fill, shape)
            .border(1.dp, piece.outline, shape)
            .alpha(if (traded || subtracted) 0.3f else 1f),
        contentAlignment = Alignment.Center,
    ) { if (traded || subtracted) StrikeBar(color = colors.pieceStrike) }
}

@Composable
private fun OnesGrid(total: Int, subtract: Int, ungroupedOnes: Boolean, stage: Stage) {
    val colors = LocalExtendedColors.current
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
                    OneDot(colors.ones, subtracted = isSubtracted)
                }
            }
        }
        AnimatedVisibility(visible = ungroupedOnes, enter = fadeIn() + scaleIn()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                val extraRows = 2
                for (r in 0 until extraRows) {
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        for (c in 0 until 5) {
                            val i = r * 5 + c
                            val isSubtracted = i < (subtract - total)
                            OneDot(colors.borrowedOnes, subtracted = isSubtracted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OneDot(colors: PieceColors, subtracted: Boolean) {
    Box(
        modifier = Modifier
            .size(10.dp)
            .background(colors.fill, CircleShape)
            .border(1.dp, colors.outline, CircleShape)
            .alpha(if (subtracted) 0.3f else 1f),
    ) { if (subtracted) StrikeBar(color = LocalExtendedColors.current.pieceStrike) }
}

@Composable
private fun StrikeBar(color: Color) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(color),
        )
    }
}

@Preview(showBackground = true, widthDp = 420, heightDp = 500)
@Preview(name = "font scale 2.0", showBackground = true, fontScale = 2f, widthDp = 420)
@Preview(name = "landscape phone", showBackground = true, device = "spec:width=891dp,height=411dp")
@Composable
private fun DrawingViewPreview() {
    MathXRayTheme(dynamicColor = false) {
        val state = subtractionDisplayState(423, 156, Stage.Finish)
        DrawingView(state, Stage.Finish, DigitRange.Three, modifier = Modifier.padding(16.dp))
    }
}
