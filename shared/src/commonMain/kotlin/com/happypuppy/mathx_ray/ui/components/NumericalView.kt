package com.happypuppy.mathx_ray.ui.components

import com.happypuppy.mathx_ray.resources.Res
import com.happypuppy.mathx_ray.resources.a11y_answer
import com.happypuppy.mathx_ray.resources.a11y_carry_out
import com.happypuppy.mathx_ray.resources.a11y_column_addition
import com.happypuppy.mathx_ray.resources.a11y_column_addition_with_carry
import com.happypuppy.mathx_ray.resources.a11y_column_subtraction
import com.happypuppy.mathx_ray.resources.a11y_digit_replaced
import com.happypuppy.mathx_ray.resources.a11y_digit_written
import com.happypuppy.mathx_ray.resources.a11y_numerical_addition
import com.happypuppy.mathx_ray.resources.a11y_numerical_subtraction
import com.happypuppy.mathx_ray.resources.a11y_place_hundreds
import com.happypuppy.mathx_ray.resources.a11y_place_ones
import com.happypuppy.mathx_ray.resources.a11y_place_tens
import com.happypuppy.mathx_ray.resources.a11y_place_thousands
import com.happypuppy.mathx_ray.resources.label_numerical_view
import com.happypuppy.mathx_ray.resources.place_abbr_hundreds
import com.happypuppy.mathx_ray.resources.place_abbr_ones
import com.happypuppy.mathx_ray.resources.place_abbr_tens
import com.happypuppy.mathx_ray.resources.separator_subtract

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.happypuppy.mathx_ray.domain.ActiveColumns
import com.happypuppy.mathx_ray.domain.MathOperation
import com.happypuppy.mathx_ray.domain.MathPlace
import com.happypuppy.mathx_ray.domain.NumericalSummary
import com.happypuppy.mathx_ray.domain.SpotlightLevel
import com.happypuppy.mathx_ray.domain.Stage
import com.happypuppy.mathx_ray.domain.SubtractionDisplayState
import com.happypuppy.mathx_ray.domain.activeColumns
import com.happypuppy.mathx_ray.domain.numericalSummary
import com.happypuppy.mathx_ray.domain.subtractionDisplayState
import com.happypuppy.mathx_ray.ui.theme.BigDigit
import com.happypuppy.mathx_ray.ui.theme.LocalExtendedColors
import com.happypuppy.mathx_ray.ui.theme.LocalIsDarkTheme
import com.happypuppy.mathx_ray.ui.theme.LocalReducedMotion
import com.happypuppy.mathx_ray.ui.theme.MathCardElevation
import com.happypuppy.mathx_ray.ui.theme.MathOperator
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme
import com.happypuppy.mathx_ray.ui.theme.SmallLabel

@Composable
internal fun EmptyDigitSlot() {
    Box(
        modifier = Modifier
            .size(width = 28.dp, height = 4.dp)
            .background(
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                shape = CircleShape,
            ),
    )
}

@Composable
internal fun QuizQuestionDigitSlot() {
    Text(
        text = "?",
        style = BigDigit,
        color = MaterialTheme.colorScheme.tertiary,
    )
}

internal fun spotlightFillAlpha(level: SpotlightLevel, darkTheme: Boolean): Float = when (level) {
    SpotlightLevel.None -> 0f
    SpotlightLevel.Primary -> if (darkTheme) 0.16f else 0.08f
    SpotlightLevel.Secondary -> if (darkTheme) 0.07f else 0.04f
}

internal fun DrawScope.drawColumnSpotlight(
    slotWidthPx: Float,
    place: MathPlace,
    level: SpotlightLevel,
    alphaMultiplier: Float,
    fillColor: Color,
    borderColor: Color,
    darkTheme: Boolean,
) {
    if (level == SpotlightLevel.None || alphaMultiplier <= 0f) return
    val columnFromRight = when (place) {
        MathPlace.Ones -> 0
        MathPlace.Tens -> 1
        MathPlace.Hundreds -> 2
        MathPlace.Thousands -> 3
    }
    val rightEdge = size.width - columnFromRight * slotWidthPx
    val leftEdge = rightEdge - slotWidthPx
    if (leftEdge < 0f) return
    val inset = 2.dp.toPx()
    val corner = CornerRadius(10.dp.toPx(), 10.dp.toPx())
    val fillAlpha = spotlightFillAlpha(level, darkTheme) * alphaMultiplier
    val strokeAlpha = (if (level == SpotlightLevel.Primary) 0.65f else 0.32f) * alphaMultiplier
    drawRoundRect(
        color = fillColor.copy(alpha = fillAlpha),
        topLeft = Offset(leftEdge + inset, 0f),
        size = Size(slotWidthPx - inset * 2f, size.height),
        cornerRadius = corner,
    )
    drawRoundRect(
        color = borderColor.copy(alpha = strokeAlpha),
        topLeft = Offset(leftEdge + inset, 0f),
        size = Size(slotWidthPx - inset * 2f, size.height),
        cornerRadius = corner,
        style = Stroke(width = 1.4.dp.toPx()),
    )
}

@Composable
internal fun Modifier.numericalColumnSpotlight(
    slotWidth: Dp,
    active: ActiveColumns,
    places: List<MathPlace>,
): Modifier {
    val reducedMotion = LocalReducedMotion.current
    val darkTheme = LocalIsDarkTheme.current
    val placeAccents = LocalExtendedColors.current.placeAccent
    val hasSpotlight = active.primary != null || active.secondary != null
    val spotlightAlpha by animateFloatAsState(
        targetValue = if (hasSpotlight) 1f else 0f,
        animationSpec = if (reducedMotion) snap() else tween(durationMillis = 220),
        label = "numericalSpotlightAlpha",
    )
    return drawBehind {
        val slotPx = slotWidth.toPx()
        for (place in places) {
            val accent = placeAccents.forPlace(place)
            drawColumnSpotlight(
                slotWidthPx = slotPx,
                place = place,
                level = active.levelFor(place),
                alphaMultiplier = spotlightAlpha,
                fillColor = accent,
                borderColor = accent,
                darkTheme = darkTheme,
            )
        }
    }
}

@Composable
fun NumericalView(
    state: SubtractionDisplayState,
    stage: Stage,
    topInput: Int,
    bottomInput: Int,
    modifier: Modifier = Modifier,
    maskOnesResult: Boolean = false,
) {
    val t = state.top
    val b = state.bottom
    val slot = numericalSlotWidth()
    val onBg = MaterialTheme.colorScheme.onSurface
    val primary = MaterialTheme.colorScheme.primary
    val carryColor = MaterialTheme.colorScheme.error
    val placeAccent = LocalExtendedColors.current.placeAccent
    val description = numericalDescription(state.numericalSummary(stage))
    val spotlight = stage.activeColumns(acrossZero = state.acrossZero)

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
                Text(stringResource(Res.string.label_numerical_view), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            val headerClearance = (16f * LocalDensity.current.fontScale.coerceAtLeast(1f)).dp
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(top = headerClearance)
                    .numericalColumnSpotlight(
                        slotWidth = slot,
                        active = spotlight,
                        places = listOf(MathPlace.Hundreds, MathPlace.Tens, MathPlace.Ones),
                    ),
                horizontalAlignment = Alignment.End,
            ) {
                val onesSubtracted = stage != Stage.Start &&
                    stage != Stage.UngroupOnes &&
                    stage != Stage.UngroupHundredsForOnes
                Row(horizontalArrangement = Arrangement.End) {
                    Slot(slot, 18.dp) {
                        if (topInput >= 100) {
                            Text(
                                stringResource(Res.string.place_abbr_hundreds),
                                style = SmallLabel.copy(fontWeight = FontWeight.Bold),
                                color = placeAccent.hundreds,
                            )
                        }
                    }
                    Slot(slot, 18.dp) {
                        if (topInput >= 10) {
                            Text(
                                stringResource(Res.string.place_abbr_tens),
                                style = SmallLabel.copy(fontWeight = FontWeight.Bold),
                                color = placeAccent.tens,
                            )
                        }
                    }
                    Slot(slot, 18.dp) {
                        Text(
                            stringResource(Res.string.place_abbr_ones),
                            style = SmallLabel.copy(fontWeight = FontWeight.Bold),
                            color = placeAccent.ones,
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.End) {
                    Slot(slot, 20.dp) { if (state.ungroupedTens) Text((t.hundreds - 1).toString(), style = SmallLabel, color = carryColor) }
                    Slot(slot, 20.dp) {
                        when {
                            state.acrossZero && state.ungroupedOnes -> Text("9", style = SmallLabel, color = carryColor)
                            !state.acrossZero && state.ungroupedTens -> Text((state.currentTens + 10).toString(), style = SmallLabel, color = carryColor)
                        }
                    }
                    Slot(slot, 20.dp) {}
                }
                Row(horizontalArrangement = Arrangement.End) {
                    Slot(slot, 20.dp) {}
                    Slot(slot, 20.dp) {
                        when {
                            state.acrossZero && state.ungroupedTens -> {
                                if (state.ungroupedOnes) {
                                    StrikeThroughText("10", SmallLabel, carryColor)
                                } else {
                                    Text("10", style = SmallLabel, color = carryColor)
                                }
                            }
                            !state.acrossZero && state.ungroupedOnes -> {
                                if (state.needsUngroupTens && stage == Stage.Finish) {
                                    StrikeThroughText((t.tens - 1).toString(), SmallLabel, carryColor)
                                } else {
                                    Text((t.tens - 1).toString(), style = SmallLabel, color = carryColor)
                                }
                            }
                        }
                    }
                    Slot(slot, 20.dp) { if (state.ungroupedOnes) Text((t.ones + 10).toString(), style = SmallLabel, color = carryColor) }
                }
                Row(horizontalArrangement = Arrangement.End) {
                    Slot(slot, 44.dp) {
                        if (topInput >= 100) {
                            if (state.ungroupedTens) StrikeThroughText(t.hundreds.toString(), BigDigit, onBg)
                            else Text(t.hundreds.toString(), style = BigDigit, color = onBg)
                        }
                    }
                    Slot(slot, 44.dp) {
                        if (topInput >= 10) {
                            if (state.ungroupedOnes || (state.acrossZero && state.ungroupedTens)) {
                                StrikeThroughText(t.tens.toString(), BigDigit, onBg)
                            } else {
                                Text(t.tens.toString(), style = BigDigit, color = onBg)
                            }
                        }
                    }
                    Slot(slot, 44.dp) {
                        if (state.ungroupedOnes) StrikeThroughText(t.ones.toString(), BigDigit, onBg)
                        else Text(t.ones.toString(), style = BigDigit, color = onBg)
                    }
                }
                Row(horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(Res.string.separator_subtract), style = MathOperator, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(end = 6.dp))
                    Slot(slot, 44.dp) { if (bottomInput >= 100) Text(b.hundreds.toString(), style = BigDigit, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    Slot(slot, 44.dp) { if (bottomInput >= 10) Text(b.tens.toString(), style = BigDigit, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    Slot(slot, 44.dp) { Text(b.ones.toString(), style = BigDigit, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                Box(
                    modifier = Modifier
                        .padding(start = 22.dp)
                        .width(slot * 3)
                        .height(4.dp)
                        .background(onBg, CircleShape),
                )
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.padding(top = 4.dp, start = 22.dp)) {
                    val result = topInput - bottomInput
                    Slot(slot, 44.dp) {
                        when {
                            result < 100 -> {}
                            state.showResult -> Text(state.finalHundreds.toString(), style = BigDigit, color = placeAccent.hundreds)
                            else -> EmptyDigitSlot()
                        }
                    }
                    Slot(slot, 44.dp) {
                        when {
                            result < 10 -> {}
                            state.showResult -> Text(state.finalTens.toString(), style = BigDigit, color = placeAccent.tens)
                            else -> EmptyDigitSlot()
                        }
                    }
                    Slot(slot, 44.dp) {
                        when {
                            maskOnesResult && onesSubtracted -> QuizQuestionDigitSlot()
                            onesSubtracted -> Text(state.finalOnes.toString(), style = BigDigit, color = placeAccent.ones)
                            else -> EmptyDigitSlot()
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun Slot(width: Dp, height: Dp = 20.dp, content: @Composable () -> Unit) {
    Box(modifier = Modifier.width(width).heightIn(min = height), contentAlignment = Alignment.Center) { content() }
}

@Composable
internal fun numericalSlotWidth(): Dp {
    val measurer = rememberTextMeasurer()
    // Both styles are monospace. Regrouped values and "Th" take two characters.
    val digit = measurer.measure("0", BigDigit).size.width
    val regroup = measurer.measure("00", SmallLabel).size.width
    return with(LocalDensity.current) { maxOf(44.dp.roundToPx(), digit, regroup).toDp() }
}

@Composable
internal fun numericalDescription(summary: NumericalSummary): String {
    val subtraction = summary.operation == MathOperation.Subtraction
    val problem = if (subtraction) Res.string.a11y_numerical_subtraction else Res.string.a11y_numerical_addition

    return buildList {
        add(stringResource(problem, summary.top, summary.bottom))
        for (change in summary.changes) {
            val place = mathPlaceTitle(change.place)
            add(
                if (change.crossedOut == null) {
                    stringResource(Res.string.a11y_digit_written, place, change.replacement)
                } else {
                    stringResource(Res.string.a11y_digit_replaced, place, change.crossedOut, change.replacement)
                },
            )
        }
        for (column in summary.columns) {
            val place = mathPlaceTitle(column.place)
            add(
                when {
                    subtraction -> stringResource(
                        Res.string.a11y_column_subtraction, place, column.left, column.right, column.result,
                    )
                    column.carryIn > 0 -> stringResource(
                        Res.string.a11y_column_addition_with_carry,
                        place, column.left, column.right, column.carryIn, column.result,
                    )
                    else -> stringResource(
                        Res.string.a11y_column_addition, place, column.left, column.right, column.result,
                    )
                },
            )
            if (column.carryOut > 0) {
                val target = mathPlaceTitle(MathPlace.entries[column.place.ordinal + 1])
                add(stringResource(Res.string.a11y_carry_out, column.result % 10, place, column.carryOut, target))
            }
        }
        summary.result?.let { add(stringResource(Res.string.a11y_answer, it)) }
    }.joinToString(" ")
}

@Composable
private fun mathPlaceTitle(place: MathPlace): String = stringResource(
    when (place) {
        MathPlace.Ones -> Res.string.a11y_place_ones
        MathPlace.Tens -> Res.string.a11y_place_tens
        MathPlace.Hundreds -> Res.string.a11y_place_hundreds
        MathPlace.Thousands -> Res.string.a11y_place_thousands
    },
)

@Preview
@Preview
@Preview
@Composable
private fun NumericalViewPreview() {
    MathXRayTheme(dynamicColor = false) {
        val state = subtractionDisplayState(423, 156, Stage.Finish)
        NumericalView(state, Stage.Finish, 423, 156, modifier = Modifier.padding(16.dp))
    }
}
