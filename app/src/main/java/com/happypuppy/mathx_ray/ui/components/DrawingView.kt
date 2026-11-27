package com.happypuppy.mathx_ray.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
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
import com.happypuppy.mathx_ray.domain.isTenStickSubtracted
import com.happypuppy.mathx_ray.domain.isTenStickTraded
import com.happypuppy.mathx_ray.domain.subtractionDisplayState
import com.happypuppy.mathx_ray.ui.theme.Blue400
import com.happypuppy.mathx_ray.ui.theme.Blue600
import com.happypuppy.mathx_ray.ui.theme.Emerald300
import com.happypuppy.mathx_ray.ui.theme.Emerald500
import com.happypuppy.mathx_ray.ui.theme.Emerald700
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme
import com.happypuppy.mathx_ray.ui.theme.PlaceColumnLabel
import com.happypuppy.mathx_ray.ui.theme.Orange300
import com.happypuppy.mathx_ray.ui.theme.Orange500
import com.happypuppy.mathx_ray.ui.theme.Orange700
import com.happypuppy.mathx_ray.ui.theme.Red500
import com.happypuppy.mathx_ray.ui.theme.Red600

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
    Card(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(3.dp, MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Rounded.Info, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                Text(stringResource(R.string.label_proof_drawing), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .fillMaxWidth()
                    .heightIn(min = 160.dp, max = 280.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                    .padding(8.dp),
            ) {
                Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    if (showHundreds) {
                        PlaceColumn(stringResource(R.string.label_place_hundreds), divider = true) {
                            HundredsGrid(t.hundreds, b.hundreds, state.ungroupedTens, state.showResult)
                        }
                    }
                    if (showTens) {
                        PlaceColumn(stringResource(R.string.label_place_tens), divider = true) {
                            TensRow(state)
                        }
                    }
                    PlaceColumn(stringResource(R.string.label_place_ones), divider = false) {
                        OnesGrid(t.ones, b.ones, state.ungroupedOnes, stage)
                    }
                }
            }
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
private fun PlaceColumn(label: String, divider: Boolean, content: @Composable () -> Unit) {
    Row(modifier = Modifier.fillMaxHeight()) {
        Column(
            modifier = Modifier.widthIn(min = 60.dp).fillMaxHeight().padding(horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                label,
                style = PlaceColumnLabel,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp),
            )
            content()
        }
        if (divider) {
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.outline),
            )
        }
    }
}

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
    Box(
        modifier = Modifier
            .size(22.dp)
            .background(Blue400, RoundedCornerShape(3.dp))
            .border(1.5.dp, Blue600, RoundedCornerShape(3.dp))
            .alpha(if (isTraded) 0.3f else 1f),
        contentAlignment = Alignment.Center,
    ) {
        if (isSubtracted) {
            Icon(Icons.Rounded.Close, contentDescription = null, tint = Red600, modifier = Modifier.size(16.dp))
        }
        if (isTraded) StrikeBar(color = Red500)
    }
}

@Composable
private fun TensRow(state: SubtractionDisplayState) {
    val subtract = state.bottom.tens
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
                    TenStick(primary = false, subtracted = i < subtract, traded = false)
                }
            }
        }
    }
}

@Composable
private fun TenStick(primary: Boolean, subtracted: Boolean, traded: Boolean) {
    val fill = if (primary) Emerald500 else Emerald300
    val stroke = if (primary) Emerald700 else Emerald500
    Box(
        modifier = Modifier
            .width(5.dp)
            .height(if (primary) 50.dp else 40.dp)
            .background(fill, RoundedCornerShape(3.dp))
            .border(1.dp, stroke, RoundedCornerShape(3.dp))
            .alpha(if (traded || subtracted) 0.3f else 1f),
        contentAlignment = Alignment.Center,
    ) { if (traded || subtracted) StrikeBar(color = Red600) }
}

@Composable
private fun OnesGrid(total: Int, subtract: Int, ungroupedOnes: Boolean, stage: Stage) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        val rows = (total + 4) / 5
        for (r in 0 until rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                for (c in 0 until 5) {
                    val i = r * 5 + c
                    if (i >= total) break
                    val isSubtracted = (stage != Stage.Start && stage != Stage.UngroupOnes) && i < subtract
                    OneDot(color = Orange500, stroke = Orange700, subtracted = isSubtracted)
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
                            OneDot(color = Orange300, stroke = Orange500, subtracted = isSubtracted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OneDot(color: Color, stroke: Color, subtracted: Boolean) {
    Box(
        modifier = Modifier
            .size(10.dp)
            .background(color, CircleShape)
            .border(1.dp, stroke, CircleShape)
            .alpha(if (subtracted) 0.3f else 1f),
    ) { if (subtracted) StrikeBar(color = Red600) }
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
