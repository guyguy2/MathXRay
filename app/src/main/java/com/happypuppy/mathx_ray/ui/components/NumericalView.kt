package com.happypuppy.mathx_ray.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happypuppy.mathx_ray.domain.Stage
import com.happypuppy.mathx_ray.domain.digits
import com.happypuppy.mathx_ray.domain.generateSteps
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme
import com.happypuppy.mathx_ray.ui.theme.Red500
import com.happypuppy.mathx_ray.ui.theme.Slate800

private val BigDigit = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.Black,
    fontSize = 36.sp,
    textAlign = TextAlign.Center,
)

private val SmallLabel = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.Bold,
    fontSize = 14.sp,
    textAlign = TextAlign.Center,
)

@Composable
fun NumericalView(
    top: Int,
    bottom: Int,
    stage: Stage,
    modifier: Modifier = Modifier,
) {
    val t = digits(top)
    val b = digits(bottom)
    val needsUngroupOnes = t.ones < b.ones
    val ungroupedOnes = needsUngroupOnes && stage != Stage.Start && stage != Stage.UngroupOnes
    val currentT = if (needsUngroupOnes) t.tens - 1 else t.tens
    val needsUngroupTens = currentT < b.tens
    val ungroupedTens = needsUngroupTens && stage == Stage.Finish
    val showResult = stage == Stage.Finish
    val finalOnes = if (needsUngroupOnes) t.ones + 10 - b.ones else t.ones - b.ones
    val finalTens = if (needsUngroupTens) currentT + 10 - b.tens else currentT - b.tens
    val finalHundreds = if (needsUngroupTens) t.hundreds - 1 - b.hundreds else t.hundreds - b.hundreds

    val slot = 44.dp
    val onBg = MaterialTheme.colorScheme.onSurface
    val primary = MaterialTheme.colorScheme.primary

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primaryContainer),
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.align(Alignment.TopStart),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(Icons.Rounded.Info, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(12.dp))
                Text("NUMERICAL VIEW", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(
                modifier = Modifier.align(Alignment.Center).padding(top = 18.dp),
                horizontalAlignment = Alignment.End,
            ) {
                Row(horizontalArrangement = Arrangement.End) {
                    Slot(slot) { if (ungroupedTens) Text((t.hundreds - 1).toString(), style = SmallLabel, color = Red500) }
                    Slot(slot) { if (ungroupedTens) Text((currentT + 10).toString(), style = SmallLabel, color = Red500) }
                    Slot(slot) {}
                }
                Row(horizontalArrangement = Arrangement.End) {
                    Slot(slot) {}
                    Slot(slot) {
                        if (ungroupedOnes) {
                            if (needsUngroupTens && stage == Stage.Finish) {
                                StrikeThroughText((t.tens - 1).toString(), SmallLabel, Red500)
                            } else {
                                Text((t.tens - 1).toString(), style = SmallLabel, color = Red500)
                            }
                        }
                    }
                    Slot(slot) { if (ungroupedOnes) Text((t.ones + 10).toString(), style = SmallLabel, color = Red500) }
                }
                Row(horizontalArrangement = Arrangement.End) {
                    Slot(slot, 52.dp) {
                        if (top >= 100) {
                            if (ungroupedTens) StrikeThroughText(t.hundreds.toString(), BigDigit, onBg)
                            else Text(t.hundreds.toString(), style = BigDigit, color = onBg)
                        }
                    }
                    Slot(slot, 52.dp) {
                        if (top >= 10) {
                            if (ungroupedOnes) StrikeThroughText(t.tens.toString(), BigDigit, onBg)
                            else Text(t.tens.toString(), style = BigDigit, color = onBg)
                        }
                    }
                    Slot(slot, 52.dp) {
                        if (ungroupedOnes) StrikeThroughText(t.ones.toString(), BigDigit, onBg)
                        else Text(t.ones.toString(), style = BigDigit, color = onBg)
                    }
                }
                Row(horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    Text("−", style = BigDigit.copy(fontSize = 28.sp), color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(end = 6.dp))
                    Slot(slot, 52.dp) { if (bottom >= 100) Text(b.hundreds.toString(), style = BigDigit, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    Slot(slot, 52.dp) { if (bottom >= 10) Text(b.tens.toString(), style = BigDigit, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    Slot(slot, 52.dp) { Text(b.ones.toString(), style = BigDigit, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                Box(
                    modifier = Modifier
                        .padding(start = 22.dp)
                        .width(slot * 3)
                        .height(4.dp)
                        .background(Slate800, RoundedCornerShape(2.dp)),
                )
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.padding(top = 4.dp, start = 22.dp)) {
                    val result = top - bottom
                    val hText = when {
                        result < 100 -> ""
                        showResult -> finalHundreds.toString()
                        else -> "?"
                    }
                    val tText = when {
                        result < 10 -> ""
                        showResult -> finalTens.toString()
                        else -> "?"
                    }
                    val oText = if (stage != Stage.Start && stage != Stage.UngroupOnes) finalOnes.toString() else "?"
                    Slot(slot, 52.dp) { if (hText.isNotEmpty()) Text(hText, style = BigDigit, color = primary) }
                    Slot(slot, 52.dp) { if (tText.isNotEmpty()) Text(tText, style = BigDigit, color = primary) }
                    Slot(slot, 52.dp) { Text(oText, style = BigDigit, color = primary) }
                }
            }
        }
    }
}

@Composable
private fun Slot(width: androidx.compose.ui.unit.Dp, height: androidx.compose.ui.unit.Dp = 22.dp, content: @Composable () -> Unit) {
    Box(modifier = Modifier.width(width).height(height), contentAlignment = Alignment.Center) { content() }
}

@Preview(showBackground = true, widthDp = 420, heightDp = 520)
@Composable
private fun NumericalViewPreview() {
    MathXRayTheme(dynamicColor = false) {
        NumericalView(423, 156, Stage.Finish, modifier = Modifier.padding(16.dp))
    }
}
