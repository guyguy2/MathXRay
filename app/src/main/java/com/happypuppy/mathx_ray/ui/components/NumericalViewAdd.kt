package com.happypuppy.mathx_ray.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happypuppy.mathx_ray.domain.AdditionStage
import com.happypuppy.mathx_ray.domain.digits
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
fun NumericalViewAdd(
    top: Int,
    bottom: Int,
    stage: AdditionStage,
    modifier: Modifier = Modifier,
) {
    val a = digits(top)
    val b = digits(bottom)
    val sumOnes = a.ones + b.ones
    val carryOnes = sumOnes / 10
    val sumTens = a.tens + b.tens + carryOnes
    val carryTens = sumTens / 10
    val sumHundreds = a.hundreds + b.hundreds + carryTens
    val carryHundreds = sumHundreds / 10
    val finalOnes = sumOnes % 10
    val finalTens = sumTens % 10
    val finalHundreds = sumHundreds % 10
    val finalThousands = carryHundreds
    val result = top + bottom

    val onesAdded = stage != AdditionStage.Start
    val tensAdded = stage == AdditionStage.AddTens || stage == AdditionStage.AddHundreds || stage == AdditionStage.Finish
    val hundredsAdded = stage == AdditionStage.AddHundreds || stage == AdditionStage.Finish
    val showResult = stage == AdditionStage.Finish

    val showCarryToTens = onesAdded && carryOnes > 0
    val showCarryToHundreds = tensAdded && carryTens > 0
    val showCarryToThousands = hundredsAdded && carryHundreds > 0

    val slot = 44.dp
    val onBg = MaterialTheme.colorScheme.onSurface
    val primary = MaterialTheme.colorScheme.primary
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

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
                Icon(Icons.Rounded.Info, null, tint = onSurfaceVariant, modifier = Modifier.size(12.dp))
                Text("NUMERICAL VIEW", style = MaterialTheme.typography.labelSmall, color = onSurfaceVariant)
            }
            Column(
                modifier = Modifier.align(Alignment.Center).padding(top = 18.dp),
                horizontalAlignment = Alignment.End,
            ) {
                Row(horizontalArrangement = Arrangement.End) {
                    Slot(slot) { if (showCarryToThousands) Text(carryHundreds.toString(), style = SmallLabel, color = Red500) }
                    Slot(slot) { if (showCarryToHundreds) Text(carryTens.toString(), style = SmallLabel, color = Red500) }
                    Slot(slot) { if (showCarryToTens) Text(carryOnes.toString(), style = SmallLabel, color = Red500) }
                    Slot(slot) {}
                }
                Row(horizontalArrangement = Arrangement.End) {
                    Slot(slot, 52.dp) {}
                    Slot(slot, 52.dp) { if (top >= 100) Text(a.hundreds.toString(), style = BigDigit, color = onBg) }
                    Slot(slot, 52.dp) { if (top >= 10) Text(a.tens.toString(), style = BigDigit, color = onBg) }
                    Slot(slot, 52.dp) { Text(a.ones.toString(), style = BigDigit, color = onBg) }
                }
                Row(horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    Text("+", style = BigDigit.copy(fontSize = 28.sp), color = onSurfaceVariant, modifier = Modifier.padding(end = 6.dp))
                    Slot(slot, 52.dp) {}
                    Slot(slot, 52.dp) { if (bottom >= 100) Text(b.hundreds.toString(), style = BigDigit, color = onSurfaceVariant) }
                    Slot(slot, 52.dp) { if (bottom >= 10) Text(b.tens.toString(), style = BigDigit, color = onSurfaceVariant) }
                    Slot(slot, 52.dp) { Text(b.ones.toString(), style = BigDigit, color = onSurfaceVariant) }
                }
                Box(
                    modifier = Modifier
                        .padding(start = 22.dp)
                        .width(slot * 4)
                        .height(4.dp)
                        .background(Slate800, RoundedCornerShape(2.dp)),
                )
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.padding(top = 4.dp, start = 22.dp)) {
                    val thText = when {
                        result < 1000 -> ""
                        hundredsAdded -> finalThousands.toString()
                        else -> "?"
                    }
                    val hText = when {
                        result < 100 -> ""
                        hundredsAdded -> finalHundreds.toString()
                        else -> "?"
                    }
                    val tText = when {
                        result < 10 -> ""
                        tensAdded -> finalTens.toString()
                        else -> "?"
                    }
                    val oText = if (onesAdded) finalOnes.toString() else "?"
                    Slot(slot, 52.dp) { if (thText.isNotEmpty()) Text(thText, style = BigDigit, color = primary) }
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

@Preview(showBackground = true, widthDp = 480, heightDp = 520)
@Composable
private fun NumericalViewAddPreview() {
    MathXRayTheme(dynamicColor = false) {
        NumericalViewAdd(256, 378, AdditionStage.Finish, modifier = Modifier.padding(16.dp))
    }
}
