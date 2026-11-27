package com.happypuppy.mathx_ray.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happypuppy.mathx_ray.R
import com.happypuppy.mathx_ray.domain.Stage
import com.happypuppy.mathx_ray.domain.SubtractionDisplayState
import com.happypuppy.mathx_ray.domain.subtractionDisplayState
import com.happypuppy.mathx_ray.ui.theme.BigDigit
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme
import com.happypuppy.mathx_ray.ui.theme.Red500
import com.happypuppy.mathx_ray.ui.theme.SmallLabel

@Composable
internal fun EmptyDigitSlot() {
    Box(
        modifier = Modifier
            .size(width = 28.dp, height = 4.dp)
            .background(
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                shape = RoundedCornerShape(2.dp),
            ),
    )
}

@Composable
fun NumericalView(
    state: SubtractionDisplayState,
    stage: Stage,
    topInput: Int,
    bottomInput: Int,
    modifier: Modifier = Modifier,
) {
    val t = state.top
    val b = state.bottom
    val slot = 44.dp
    val onBg = MaterialTheme.colorScheme.onSurface
    val primary = MaterialTheme.colorScheme.primary

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primaryContainer),
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.align(Alignment.TopStart),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(Icons.Rounded.Info, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                Text(stringResource(R.string.label_numerical_view), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(
                modifier = Modifier.align(Alignment.Center).padding(top = 18.dp),
                horizontalAlignment = Alignment.End,
            ) {
                Row(horizontalArrangement = Arrangement.End) {
                    Slot(slot) { if (state.ungroupedTens) Text((t.hundreds - 1).toString(), style = SmallLabel, color = Red500) }
                    Slot(slot) { if (state.ungroupedTens) Text((state.currentTens + 10).toString(), style = SmallLabel, color = Red500) }
                    Slot(slot) {}
                }
                Row(horizontalArrangement = Arrangement.End) {
                    Slot(slot) {}
                    Slot(slot) {
                        if (state.ungroupedOnes) {
                            if (state.needsUngroupTens && stage == Stage.Finish) {
                                StrikeThroughText((t.tens - 1).toString(), SmallLabel, Red500)
                            } else {
                                Text((t.tens - 1).toString(), style = SmallLabel, color = Red500)
                            }
                        }
                    }
                    Slot(slot) { if (state.ungroupedOnes) Text((t.ones + 10).toString(), style = SmallLabel, color = Red500) }
                }
                Row(horizontalArrangement = Arrangement.End) {
                    Slot(slot, 52.dp) {
                        if (topInput >= 100) {
                            if (state.ungroupedTens) StrikeThroughText(t.hundreds.toString(), BigDigit, onBg)
                            else Text(t.hundreds.toString(), style = BigDigit, color = onBg)
                        }
                    }
                    Slot(slot, 52.dp) {
                        if (topInput >= 10) {
                            if (state.ungroupedOnes) StrikeThroughText(t.tens.toString(), BigDigit, onBg)
                            else Text(t.tens.toString(), style = BigDigit, color = onBg)
                        }
                    }
                    Slot(slot, 52.dp) {
                        if (state.ungroupedOnes) StrikeThroughText(t.ones.toString(), BigDigit, onBg)
                        else Text(t.ones.toString(), style = BigDigit, color = onBg)
                    }
                }
                Row(horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    Text("−", style = BigDigit.copy(fontSize = 28.sp), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(end = 6.dp))
                    Slot(slot, 52.dp) { if (bottomInput >= 100) Text(b.hundreds.toString(), style = BigDigit, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    Slot(slot, 52.dp) { if (bottomInput >= 10) Text(b.tens.toString(), style = BigDigit, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    Slot(slot, 52.dp) { Text(b.ones.toString(), style = BigDigit, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                Box(
                    modifier = Modifier
                        .padding(start = 22.dp)
                        .width(slot * 3)
                        .height(4.dp)
                        .background(onBg, RoundedCornerShape(2.dp)),
                )
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.padding(top = 4.dp, start = 22.dp)) {
                    val result = topInput - bottomInput
                    Slot(slot, 52.dp) {
                        when {
                            result < 100 -> {}
                            state.showResult -> Text(state.finalHundreds.toString(), style = BigDigit, color = primary)
                            else -> EmptyDigitSlot()
                        }
                    }
                    Slot(slot, 52.dp) {
                        when {
                            result < 10 -> {}
                            state.showResult -> Text(state.finalTens.toString(), style = BigDigit, color = primary)
                            else -> EmptyDigitSlot()
                        }
                    }
                    Slot(slot, 52.dp) {
                        if (stage != Stage.Start && stage != Stage.UngroupOnes) {
                            Text(state.finalOnes.toString(), style = BigDigit, color = primary)
                        } else {
                            EmptyDigitSlot()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Slot(width: androidx.compose.ui.unit.Dp, height: androidx.compose.ui.unit.Dp = 22.dp, content: @Composable () -> Unit) {
    Box(modifier = Modifier.widthIn(min = width).heightIn(min = height), contentAlignment = Alignment.Center) { content() }
}

@Preview(showBackground = true, widthDp = 420, heightDp = 520)
@Preview(name = "font scale 2.0", showBackground = true, fontScale = 2f, widthDp = 420)
@Preview(name = "landscape phone", showBackground = true, device = "spec:width=891dp,height=411dp")
@Composable
private fun NumericalViewPreview() {
    MathXRayTheme(dynamicColor = false) {
        val state = subtractionDisplayState(423, 156, Stage.Finish)
        NumericalView(state, Stage.Finish, 423, 156, modifier = Modifier.padding(16.dp))
    }
}
