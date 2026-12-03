package com.happypuppy.mathx_ray.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.happypuppy.mathx_ray.R
import com.happypuppy.mathx_ray.domain.ActiveColumns
import com.happypuppy.mathx_ray.domain.AdditionDisplayState
import com.happypuppy.mathx_ray.domain.AdditionStage
import com.happypuppy.mathx_ray.domain.MathPlace
import com.happypuppy.mathx_ray.domain.activeColumns
import com.happypuppy.mathx_ray.domain.additionDisplayState
import com.happypuppy.mathx_ray.domain.numericalSummary
import com.happypuppy.mathx_ray.ui.theme.BigDigit
import com.happypuppy.mathx_ray.ui.theme.LocalExtendedColors
import com.happypuppy.mathx_ray.ui.theme.MathCardElevation
import com.happypuppy.mathx_ray.ui.theme.MathOperator
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme
import com.happypuppy.mathx_ray.ui.theme.SmallLabel

@Composable
fun NumericalViewAdd(
    state: AdditionDisplayState,
    topInput: Int,
    bottomInput: Int,
    modifier: Modifier = Modifier,
    stage: AdditionStage? = null,
    maskStageResult: AdditionStage? = null,
) {
    val a = state.top
    val b = state.bottom
    val result = state.sum

    val slot = numericalSlotWidth()
    val onBg = MaterialTheme.colorScheme.onSurface
    val primary = MaterialTheme.colorScheme.primary
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val carryColor = MaterialTheme.colorScheme.error
    val placeAccent = LocalExtendedColors.current.placeAccent
    val description = numericalDescription(state.numericalSummary())
    val spotlight = stage?.activeColumns(state) ?: ActiveColumns()

    Card(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = MathCardElevation.Numerical),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primaryContainer),
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
            Row(
                modifier = Modifier.align(Alignment.TopStart),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(primary, CircleShape),
                )
                Text(stringResource(R.string.label_numerical_view), style = MaterialTheme.typography.labelSmall, color = onSurfaceVariant)
            }
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(top = 16.dp)
                    .numericalColumnSpotlight(
                        slotWidth = slot,
                        active = spotlight,
                        places = listOf(MathPlace.Thousands, MathPlace.Hundreds, MathPlace.Tens, MathPlace.Ones),
                    ),
                horizontalAlignment = Alignment.End,
            ) {
                Row(horizontalArrangement = Arrangement.End) {
                    Slot(slot, 18.dp) {
                        if (result >= 1000) {
                            Text(
                                stringResource(R.string.place_abbr_thousands),
                                style = SmallLabel.copy(fontWeight = FontWeight.Bold),
                                color = placeAccent.thousands,
                            )
                        }
                    }
                    Slot(slot, 18.dp) {
                        if (topInput >= 100 || bottomInput >= 100 || result >= 100) {
                            Text(
                                stringResource(R.string.place_abbr_hundreds),
                                style = SmallLabel.copy(fontWeight = FontWeight.Bold),
                                color = placeAccent.hundreds,
                            )
                        }
                    }
                    Slot(slot, 18.dp) {
                        if (topInput >= 10 || bottomInput >= 10 || result >= 10) {
                            Text(
                                stringResource(R.string.place_abbr_tens),
                                style = SmallLabel.copy(fontWeight = FontWeight.Bold),
                                color = placeAccent.tens,
                            )
                        }
                    }
                    Slot(slot, 18.dp) {
                        Text(
                            stringResource(R.string.place_abbr_ones),
                            style = SmallLabel.copy(fontWeight = FontWeight.Bold),
                            color = placeAccent.ones,
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.End) {
                    Slot(slot, 20.dp) { if (state.showCarryToThousands && maskStageResult != AdditionStage.AddHundreds) Text(state.carryHundreds.toString(), style = SmallLabel, color = carryColor) }
                    Slot(slot, 20.dp) { if (state.showCarryToHundreds && maskStageResult != AdditionStage.AddTens) Text(state.carryTens.toString(), style = SmallLabel, color = carryColor) }
                    Slot(slot, 20.dp) { if (state.showCarryToTens && maskStageResult != AdditionStage.AddOnes) Text(state.carryOnes.toString(), style = SmallLabel, color = carryColor) }
                    Slot(slot, 20.dp) {}
                }
                Row(horizontalArrangement = Arrangement.End) {
                    Slot(slot, 44.dp) {}
                    Slot(slot, 44.dp) { if (topInput >= 100) Text(a.hundreds.toString(), style = BigDigit, color = onBg) }
                    Slot(slot, 44.dp) { if (topInput >= 10) Text(a.tens.toString(), style = BigDigit, color = onBg) }
                    Slot(slot, 44.dp) { Text(a.ones.toString(), style = BigDigit, color = onBg) }
                }
                Row(horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.separator_add), style = MathOperator, color = onSurfaceVariant, modifier = Modifier.padding(end = 6.dp))
                    Slot(slot, 44.dp) {}
                    Slot(slot, 44.dp) { if (bottomInput >= 100) Text(b.hundreds.toString(), style = BigDigit, color = onSurfaceVariant) }
                    Slot(slot, 44.dp) { if (bottomInput >= 10) Text(b.tens.toString(), style = BigDigit, color = onSurfaceVariant) }
                    Slot(slot, 44.dp) { Text(b.ones.toString(), style = BigDigit, color = onSurfaceVariant) }
                }
                Box(
                    modifier = Modifier
                        .padding(start = 22.dp)
                        .width(slot * 4)
                        .height(4.dp)
                        .background(onBg, CircleShape),
                )
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.padding(top = 4.dp, start = 22.dp)) {
                    Slot(slot, 44.dp) {
                        when {
                            result < 1000 -> {}
                            maskStageResult == AdditionStage.AddHundreds -> QuizQuestionDigitSlot()
                            state.hundredsAdded -> Text(state.finalThousands.toString(), style = BigDigit, color = placeAccent.thousands)
                            else -> EmptyDigitSlot()
                        }
                    }
                    Slot(slot, 44.dp) {
                        when {
                            result < 100 -> {}
                            maskStageResult == AdditionStage.AddHundreds -> QuizQuestionDigitSlot()
                            state.hundredsAdded -> Text(state.finalHundreds.toString(), style = BigDigit, color = placeAccent.hundreds)
                            else -> EmptyDigitSlot()
                        }
                    }
                    Slot(slot, 44.dp) {
                        when {
                            result < 10 -> {}
                            maskStageResult == AdditionStage.AddTens -> QuizQuestionDigitSlot()
                            state.tensAdded -> Text(state.finalTens.toString(), style = BigDigit, color = placeAccent.tens)
                            else -> EmptyDigitSlot()
                        }
                    }
                    Slot(slot, 44.dp) {
                        when {
                            maskStageResult == AdditionStage.AddOnes -> QuizQuestionDigitSlot()
                            state.onesAdded -> Text(state.finalOnes.toString(), style = BigDigit, color = placeAccent.ones)
                            else -> EmptyDigitSlot()
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 480, heightDp = 520)
@Preview(name = "font scale 2.0", showBackground = true, fontScale = 2f, widthDp = 480)
@Preview(name = "landscape phone", showBackground = true, device = "spec:width=891dp,height=411dp")
@Composable
private fun NumericalViewAddPreview() {
    MathXRayTheme(dynamicColor = false) {
        val state = additionDisplayState(256, 378, AdditionStage.Finish)
        NumericalViewAdd(state, 256, 378, modifier = Modifier.padding(16.dp), stage = AdditionStage.Finish)
    }
}
