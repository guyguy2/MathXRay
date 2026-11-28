package com.happypuppy.mathx_ray.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.happypuppy.mathx_ray.R
import com.happypuppy.mathx_ray.domain.AdditionStep
import com.happypuppy.mathx_ray.domain.LessonAction
import com.happypuppy.mathx_ray.domain.Stage
import com.happypuppy.mathx_ray.domain.StepKind
import com.happypuppy.mathx_ray.domain.SubtractionStep
import com.happypuppy.mathx_ray.domain.generateSteps
import com.happypuppy.mathx_ray.ui.theme.Emerald300
import com.happypuppy.mathx_ray.ui.theme.LessonAdvance
import com.happypuppy.mathx_ray.ui.theme.LessonInstruction
import com.happypuppy.mathx_ray.ui.theme.LessonTitle
import com.happypuppy.mathx_ray.ui.theme.LessonWarning
import com.happypuppy.mathx_ray.ui.theme.LocalReducedMotion
import com.happypuppy.mathx_ray.ui.theme.MathCardElevation
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme

@Composable
fun LessonPanel(
    step: SubtractionStep,
    stepIndex: Int,
    totalSteps: Int,
    onAdvance: () -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onSelectStep: ((Int) -> Unit)? = null,
) {
    LessonPanelImpl(
        copy = step.instruction.localizedCopy(),
        action = step.action,
        kind = step.kind,
        showWarning = step.stage == Stage.UngroupOnes,
        warningText = stringResource(R.string.lesson_warn_more_on_floor),
        stepIndex = stepIndex,
        totalSteps = totalSteps,
        onAdvance = onAdvance,
        onBack = onBack,
        onSelectStep = onSelectStep,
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
    onBack: (() -> Unit)? = null,
    onSelectStep: ((Int) -> Unit)? = null,
) {
    LessonPanelImpl(
        copy = step.instruction.localizedCopy(),
        action = step.action,
        kind = step.kind,
        showWarning = false,
        warningText = "",
        stepIndex = stepIndex,
        totalSteps = totalSteps,
        onAdvance = onAdvance,
        onBack = onBack,
        onSelectStep = onSelectStep,
        modifier = modifier,
    )
}

@Composable
private fun LessonPanelImpl(
    copy: LessonCopy,
    action: LessonAction,
    kind: StepKind,
    showWarning: Boolean,
    warningText: String,
    stepIndex: Int,
    totalSteps: Int,
    onAdvance: () -> Unit,
    onBack: (() -> Unit)?,
    onSelectStep: ((Int) -> Unit)?,
    modifier: Modifier,
) {
    val isFinish = kind == StepKind.Finish
    val colors = MaterialTheme.colorScheme
    val reducedMotion = LocalReducedMotion.current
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
    val cardShape = MaterialTheme.shapes.large
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = cardShape,
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = MathCardElevation.Lesson),
        border = BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Box(modifier = Modifier.fillMaxWidth().clip(cardShape)) {
            Column(modifier = Modifier.fillMaxWidth()) {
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
                        BuddyBadge(mood = buddyMoodFor(kind, showWarning))
                        Icon(
                            if (isFinish) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = stringResource(if (isFinish) R.string.lesson_step_complete else R.string.lesson_step_in_progress),
                            tint = if (isFinish) finishHeaderIconTint(colors) else colors.onPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            stringResource(R.string.lesson_numbered_title, stepIndex + 1, copy.title),
                            modifier = Modifier.semantics { heading() },
                            style = LessonTitle,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.22f), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                            .semantics { hideFromAccessibility() },
                    ) {
                        Text(
                            stringResource(R.string.lesson_step_count, stepIndex + 1, totalSteps),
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
                        val bounceY = if (reducedMotion) {
                            0f
                        } else {
                            val t = rememberInfiniteTransition(label = "bounce")
                            val y by t.animateFloat(
                                initialValue = 0f,
                                targetValue = -4f,
                                animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse),
                                label = "bounceY",
                            )
                            y
                        }
                        Row(
                            modifier = Modifier
                                .padding(bottom = 4.dp)
                                .graphicsLayer { translationY = bounceY }
                                .semantics { liveRegion = LiveRegionMode.Polite },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Rounded.Warning, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                            Text(
                                warningText,
                                color = MaterialTheme.colorScheme.error,
                                style = LessonWarning,
                            )
                        }
                    }
                    Text(
                        stringResource(R.string.lesson_quoted_explanation, copy.explanation),
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        style = LessonInstruction,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.surfaceContainerHigh)
                        .padding(horizontal = 12.dp, vertical = if (onSelectStep != null) 4.dp else 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (onBack != null) {
                            FilledTonalIconButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                    onBack()
                                },
                                enabled = stepIndex > 0,
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.lesson_previous_step),
                                )
                            }
                        }
                        Button(
                            onClick = onAdvanceWithHaptic,
                            modifier = Modifier.semantics { stateDescription = progressDescription },
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = buttonContainer,
                                contentColor = buttonContent,
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        ) {
                            Text(
                                if (isLast) stringResource(R.string.lesson_start_over) else action.localizedLabel(),
                                style = LessonAdvance,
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
                    if (onSelectStep != null && totalSteps > 1) {
                        StepProgressDots(
                            currentStep = stepIndex,
                            totalSteps = totalSteps,
                            onSelectStep = { target ->
                                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                onSelectStep(target)
                            },
                        )
                    }
                }
            }
            FinishConfetti(
                active = isFinish,
                burstKey = stepIndex,
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}

@Composable
private fun StepProgressDots(
    currentStep: Int,
    totalSteps: Int,
    onSelectStep: (Int) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (i in 0 until totalSteps) {
            val isCurrent = i == currentStep
            val isVisited = i < currentStep
            val dotLabel = stringResource(R.string.lesson_go_to_step, i + 1, totalSteps)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Tab) { onSelectStep(i) }
                    .semantics {
                        contentDescription = dotLabel
                        selected = isCurrent
                    },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(width = if (isCurrent) 20.dp else 8.dp, height = 8.dp)
                        .background(
                            color = when {
                                isCurrent -> colors.primary
                                isVisited -> colors.primary.copy(alpha = 0.55f)
                                else -> colors.onSurfaceVariant.copy(alpha = 0.35f)
                            },
                            shape = CircleShape,
                        ),
                )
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
            step = generateSteps(423, 156)[1],
            stepIndex = 1,
            totalSteps = 5,
            onAdvance = {},
            onBack = {},
            onSelectStep = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}
