package com.happypuppy.mathx_ray.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.happypuppy.mathx_ray.R
import com.happypuppy.mathx_ray.domain.AdditionStage
import com.happypuppy.mathx_ray.domain.AdditionStep
import com.happypuppy.mathx_ray.domain.Stage
import com.happypuppy.mathx_ray.domain.StepKind
import com.happypuppy.mathx_ray.domain.SubtractionStep
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.rounded.Done
import com.happypuppy.mathx_ray.ui.theme.Emerald300
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme

@Composable
fun LessonPanel(
    step: SubtractionStep,
    stepIndex: Int,
    totalSteps: Int,
    onAdvance: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LessonPanelImpl(
        title = step.title,
        text = step.text,
        action = step.action,
        kind = step.kind,
        showWarning = step.stage == Stage.UngroupOnes,
        warningText = stringResource(R.string.lesson_warn_more_on_floor),
        stepIndex = stepIndex,
        totalSteps = totalSteps,
        onAdvance = onAdvance,
        modifier = modifier,
    )
}

@Composable
fun LessonPanel(
    step: AdditionStep,
    stepIndex: Int,
    totalSteps: Int,
    onAdvance: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LessonPanelImpl(
        title = step.title,
        text = step.text,
        action = step.action,
        kind = step.kind,
        showWarning = false,
        warningText = "",
        stepIndex = stepIndex,
        totalSteps = totalSteps,
        onAdvance = onAdvance,
        modifier = modifier,
    )
}

@Composable
private fun LessonPanelImpl(
    title: String,
    text: String,
    action: String,
    kind: StepKind,
    showWarning: Boolean,
    warningText: String,
    stepIndex: Int,
    totalSteps: Int,
    onAdvance: () -> Unit,
    modifier: Modifier,
) {
    val isFinish = kind == StepKind.Finish
    val colors = MaterialTheme.colorScheme
    val isLast = stepIndex == totalSteps - 1
    val haptics = LocalHapticFeedback.current
    val progressDescription = stringResource(R.string.lesson_step_progress, stepIndex + 1, totalSteps)
    val onAdvanceWithHaptic = {
        haptics.performHapticFeedback(
            if (isLast) HapticFeedbackType.Confirm else HapticFeedbackType.SegmentTick
        )
        onAdvance()
    }
    val buttonContainer: Color = when (kind) {
        StepKind.Regroup -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }
    val buttonContent: Color = when (kind) {
        StepKind.Regroup -> MaterialTheme.colorScheme.onTertiary
        else -> MaterialTheme.colorScheme.onPrimary
    }
    val advanceIcon: ImageVector = when (kind) {
        StepKind.Regroup -> Icons.Rounded.SwapHoriz
        StepKind.Finish -> if (isLast) Icons.Rounded.Refresh else Icons.Rounded.Done
        else -> if (isLast) Icons.Rounded.Refresh else Icons.AutoMirrored.Rounded.ArrowForward
    }
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.primary)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        if (isFinish) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = stringResource(if (isFinish) R.string.lesson_step_complete else R.string.lesson_step_in_progress),
                        tint = if (isFinish) finishHeaderIconTint(colors) else colors.onPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        title,
                        modifier = Modifier.semantics { heading() },
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.22f), RoundedCornerShape(999.dp))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                        .semantics { hideFromAccessibility() },
                ) {
                    Text(
                        "${stepIndex + 1}/$totalSteps",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AnimatedVisibility(
                    visible = showWarning,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    val t = rememberInfiniteTransition(label = "bounce")
                    val y by t.animateFloat(
                        initialValue = 0f,
                        targetValue = -4f,
                        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse),
                        label = "bounceY",
                    )
                    Row(
                        modifier = Modifier
                            .padding(bottom = 4.dp)
                            .graphicsLayer { translationY = y }
                            .semantics { liveRegion = LiveRegionMode.Polite },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.Warning, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                        Text(
                            warningText,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.Black),
                        )
                    }
                }
                Text(
                    "\"$text\"",
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, fontStyle = FontStyle.Italic),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
            }
            Box(
                modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceVariant).padding(horizontal = 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Button(
                    onClick = onAdvanceWithHaptic,
                    modifier = Modifier.semantics { stateDescription = progressDescription },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = buttonContainer,
                        contentColor = buttonContent,
                    ),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text(
                        if (isLast) stringResource(R.string.lesson_start_over) else action,
                        style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                        color = buttonContent,
                    )
                    Icon(
                        advanceIcon,
                        contentDescription = null,
                        modifier = Modifier.padding(start = 6.dp).size(16.dp),
                        tint = buttonContent,
                    )
                }
            }
        }
    }
}

private fun finishHeaderIconTint(colors: ColorScheme): Color {
    val green = Emerald300.luminance()
    val header = colors.primary.luminance()
    val contrast = (maxOf(green, header) + 0.05f) / (minOf(green, header) + 0.05f)
    return if (contrast >= 3f) Emerald300 else colors.onPrimary
}

@Preview(showBackground = true, widthDp = 600)
@Preview(name = "font scale 2.0", showBackground = true, fontScale = 2f, widthDp = 600)
@Preview(name = "landscape phone", showBackground = true, device = "spec:width=891dp,height=411dp")
@Composable
private fun LessonPanelPreview() {
    MathXRayTheme(dynamicColor = false) {
        LessonPanel(
            step = SubtractionStep(
                title = "2. Ones: More on the Floor!",
                text = "3 is smaller than 6. We need to go 'next door' to the Tens and ungroup one stick.",
                action = "Ungroup Tens",
                stage = Stage.UngroupOnes,
                kind = StepKind.Regroup,
            ),
            stepIndex = 1,
            totalSteps = 5,
            onAdvance = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
