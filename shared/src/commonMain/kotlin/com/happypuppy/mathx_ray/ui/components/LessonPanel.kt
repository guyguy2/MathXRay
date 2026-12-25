package com.happypuppy.mathx_ray.ui.components

import com.happypuppy.mathx_ray.resources.Res
import com.happypuppy.mathx_ray.resources.a11y_place_hundreds
import com.happypuppy.mathx_ray.resources.a11y_place_ones
import com.happypuppy.mathx_ray.resources.a11y_place_tens
import com.happypuppy.mathx_ray.resources.a11y_place_thousands
import com.happypuppy.mathx_ray.resources.lesson_go_to_step
import com.happypuppy.mathx_ray.resources.lesson_numbered_title
import com.happypuppy.mathx_ray.resources.lesson_previous_step
import com.happypuppy.mathx_ray.resources.lesson_quoted_explanation
import com.happypuppy.mathx_ray.resources.lesson_read_aloud
import com.happypuppy.mathx_ray.resources.lesson_start_over
import com.happypuppy.mathx_ray.resources.lesson_step_complete
import com.happypuppy.mathx_ray.resources.lesson_step_count
import com.happypuppy.mathx_ray.resources.lesson_step_in_progress
import com.happypuppy.mathx_ray.resources.lesson_step_progress
import com.happypuppy.mathx_ray.resources.lesson_warn_more_on_floor
import com.happypuppy.mathx_ray.resources.quiz_choice_go_next_door
import com.happypuppy.mathx_ray.resources.quiz_choice_plenty_here
import com.happypuppy.mathx_ray.resources.quiz_hint_try_again
import com.happypuppy.mathx_ray.resources.quiz_prompt_add_digit
import com.happypuppy.mathx_ray.resources.quiz_prompt_add_digit_carry
import com.happypuppy.mathx_ray.resources.quiz_prompt_regroup
import com.happypuppy.mathx_ray.resources.quiz_prompt_subtract_digit
import com.happypuppy.mathx_ray.resources.quiz_reveal_xray
import com.happypuppy.mathx_ray.resources.stickers_unlocked_toast

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import org.jetbrains.compose.resources.stringResource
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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.happypuppy.mathx_ray.audio.LocalSoundPlayer
import com.happypuppy.mathx_ray.audio.LocalTtsSpeaker
import com.happypuppy.mathx_ray.domain.AdditionStep
import com.happypuppy.mathx_ray.domain.LessonAction
import com.happypuppy.mathx_ray.domain.MathPlace
import com.happypuppy.mathx_ray.domain.MathSticker
import com.happypuppy.mathx_ray.domain.QuizOption
import com.happypuppy.mathx_ray.domain.QuizOptionLabel
import com.happypuppy.mathx_ray.domain.QuizPrompt
import com.happypuppy.mathx_ray.domain.QuizQuestion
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
        warningText = stringResource(Res.string.lesson_warn_more_on_floor),
        stepIndex = stepIndex,
        totalSteps = totalSteps,
        onAdvance = onAdvance,
        onBack = onBack,
        onSelectStep = onSelectStep,
        quizPrompt = null,
        quizSolvedForStep = false,
        onQuizSolved = null,
        onQuizReveal = null,
        newlyUnlockedSticker = null,
        modifier = modifier,
    )
}

@Composable
internal fun LessonPanelWithQuiz(
    step: SubtractionStep,
    stepIndex: Int,
    totalSteps: Int,
    onAdvance: () -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onSelectStep: ((Int) -> Unit)? = null,
    quizPrompt: QuizPrompt? = null,
    quizSolvedForStep: Boolean = false,
    onQuizSolved: (() -> Unit)? = null,
    onQuizReveal: (() -> Unit)? = null,
    newlyUnlockedSticker: MathSticker? = null,
) {
    LessonPanelImpl(
        copy = step.instruction.localizedCopy(),
        action = step.action,
        kind = step.kind,
        showWarning = step.stage == Stage.UngroupOnes,
        warningText = stringResource(Res.string.lesson_warn_more_on_floor),
        stepIndex = stepIndex,
        totalSteps = totalSteps,
        onAdvance = onAdvance,
        onBack = onBack,
        onSelectStep = onSelectStep,
        quizPrompt = quizPrompt,
        quizSolvedForStep = quizSolvedForStep,
        onQuizSolved = onQuizSolved,
        onQuizReveal = onQuizReveal,
        newlyUnlockedSticker = newlyUnlockedSticker,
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
        quizPrompt = null,
        quizSolvedForStep = false,
        onQuizSolved = null,
        onQuizReveal = null,
        newlyUnlockedSticker = null,
        modifier = modifier,
    )
}

@Composable
internal fun LessonPanelWithQuiz(
    step: AdditionStep,
    stepIndex: Int,
    totalSteps: Int,
    onAdvance: () -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    onSelectStep: ((Int) -> Unit)? = null,
    quizPrompt: QuizPrompt? = null,
    quizSolvedForStep: Boolean = false,
    onQuizSolved: (() -> Unit)? = null,
    onQuizReveal: (() -> Unit)? = null,
    newlyUnlockedSticker: MathSticker? = null,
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
        quizPrompt = quizPrompt,
        quizSolvedForStep = quizSolvedForStep,
        onQuizSolved = onQuizSolved,
        onQuizReveal = onQuizReveal,
        newlyUnlockedSticker = newlyUnlockedSticker,
        modifier = modifier,
    )
}

@Composable
private fun QuizQuestion.localizedPrompt(): String = when (this) {
    is QuizQuestion.RegroupChoice -> stringResource(
        Res.string.quiz_prompt_regroup,
        localizedPlaceLabel(place),
    )
    is QuizQuestion.ColumnResult -> when {
        operation == com.happypuppy.mathx_ray.domain.MathOperation.Subtraction ->
            stringResource(Res.string.quiz_prompt_subtract_digit, available, operand)
        carryIn > 0 ->
            stringResource(Res.string.quiz_prompt_add_digit_carry, localizedPlaceLabel(place), available, operand, carryIn)
        else ->
            stringResource(Res.string.quiz_prompt_add_digit, localizedPlaceLabel(place), available, operand)
    }
}

@Composable
private fun localizedPlaceLabel(place: MathPlace): String = stringResource(
    when (place) {
        MathPlace.Ones -> Res.string.a11y_place_ones
        MathPlace.Tens -> Res.string.a11y_place_tens
        MathPlace.Hundreds -> Res.string.a11y_place_hundreds
        MathPlace.Thousands -> Res.string.a11y_place_thousands
    },
)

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
    quizPrompt: QuizPrompt?,
    quizSolvedForStep: Boolean,
    onQuizSolved: (() -> Unit)?,
    onQuizReveal: (() -> Unit)?,
    newlyUnlockedSticker: MathSticker?,
    modifier: Modifier,
) {
    val isFinish = kind == StepKind.Finish
    val colors = MaterialTheme.colorScheme
    val reducedMotion = LocalReducedMotion.current
    val isLast = stepIndex == totalSteps - 1
    val haptics = LocalHapticFeedback.current
    val soundPlayer = LocalSoundPlayer.current
    val ttsSpeaker = LocalTtsSpeaker.current

    val quizActive = quizPrompt != null && !quizSolvedForStep
    var wrongIds by remember(stepIndex, copy.title, quizPrompt) { mutableStateOf(emptySet<Int>()) }
    var wrongShakePulse by remember(stepIndex, copy.title, quizPrompt) { mutableIntStateOf(0) }
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(wrongShakePulse, reducedMotion) {
        if (wrongShakePulse == 0 || reducedMotion) {
            shakeOffset.snapTo(0f)
            return@LaunchedEffect
        }
        listOf(7f, -7f, 5f, -5f).forEach { target ->
            shakeOffset.animateTo(target, animationSpec = tween(durationMillis = 40))
        }
        shakeOffset.animateTo(0f, animationSpec = spring(dampingRatio = 0.5f, stiffness = 900f))
    }

    val quizPromptText = quizPrompt?.question?.localizedPrompt()
    val spokenText = if (quizActive && quizPromptText != null) {
        quizPromptText
    } else {
        "${copy.title}. ${copy.explanation}"
    }

    DisposableEffect(stepIndex, copy.title) {
        onDispose { ttsSpeaker.stop() }
    }

    val progressDescription = stringResource(Res.string.lesson_step_progress, stepIndex + 1, totalSteps)
    val onAdvanceWithHaptic = {
        haptics.performHapticFeedback(
            if (isLast) HapticFeedbackType.Confirm else HapticFeedbackType.SegmentTick,
        )
        onAdvance()
    }
    val buttonContainer: Color = when (kind) {
        StepKind.Regroup -> colors.tertiary
        else -> colors.primary
    }
    val buttonContent: Color = when (kind) {
        StepKind.Regroup -> colors.onTertiary
        else -> colors.onPrimary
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
        Column(modifier = Modifier.fillMaxWidth().clip(cardShape)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.primary)
                    .padding(start = 10.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BuddyBadge(
                        mood = buddyMoodFor(kind, showWarning, isHint = wrongIds.isNotEmpty()),
                        size = 34.dp,
                    )
                    Icon(
                        if (isFinish) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = stringResource(if (isFinish) Res.string.lesson_step_complete else Res.string.lesson_step_in_progress),
                        tint = if (isFinish) finishHeaderIconTint(colors) else colors.onPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        stringResource(Res.string.lesson_numbered_title, stepIndex + 1, copy.title),
                        modifier = Modifier.semantics { heading() },
                        style = LessonTitle,
                        color = colors.onPrimary,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    IconButton(
                        onClick = { ttsSpeaker.speak(spokenText) },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = stringResource(Res.string.lesson_read_aloud),
                            tint = colors.onPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    val (pillTextColor, pillContainerColor) = stepCountPillColors(colors)
                    Box(
                        modifier = Modifier
                            .background(pillContainerColor, CircleShape)
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                            .semantics { hideFromAccessibility() },
                    ) {
                        Text(
                            stringResource(Res.string.lesson_step_count, stepIndex + 1, totalSteps),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = pillTextColor,
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (quizActive && quizPromptText != null) {
                    Text(
                        text = quizPromptText,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        style = LessonInstruction.copy(fontWeight = FontWeight.Bold),
                        color = colors.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    if (wrongIds.isNotEmpty()) {
                        Text(
                            text = stringResource(Res.string.quiz_hint_try_again),
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                            style = LessonWarning,
                            color = colors.tertiary,
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    AnimatedVisibility(
                        visible = showWarning,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        val bounceYState = if (reducedMotion) {
                            null
                        } else {
                            val t = rememberInfiniteTransition(label = "bounce")
                            t.animateFloat(
                                initialValue = 0f,
                                targetValue = -4f,
                                animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse),
                                label = "bounceY",
                            )
                        }
                        Row(
                            modifier = Modifier
                                .padding(bottom = 2.dp)
                                .graphicsLayer { translationY = bounceYState?.value ?: 0f }
                                .semantics { liveRegion = LiveRegionMode.Polite },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(Icons.Rounded.Warning, null, tint = colors.error, modifier = Modifier.size(16.dp))
                            Text(
                                warningText,
                                color = colors.error,
                                style = LessonWarning,
                            )
                        }
                    }
                    Text(
                        stringResource(Res.string.lesson_quoted_explanation, copy.explanation),
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        style = LessonInstruction,
                        color = colors.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    if (isFinish && newlyUnlockedSticker != null) {
                        Surface(
                            shape = CircleShape,
                            color = colors.secondaryContainer,
                            modifier = Modifier.padding(top = 2.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = colors.onSecondaryContainer,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = stringResource(
                                        Res.string.stickers_unlocked_toast,
                                        newlyUnlockedSticker.localizedTitle(),
                                    ),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.onSecondaryContainer,
                                )
                            }
                        }
                    }
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceContainerHigh)
                    .padding(horizontal = 12.dp, vertical = if (onSelectStep != null) 4.dp else 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val activeQuiz = quizPrompt?.takeIf { !quizSolvedForStep }
                if (activeQuiz != null) {
                    val largeFont = LocalDensity.current.fontScale >= 1.5f
                    val hasTextChoices = activeQuiz.options.any { it.numericValue == null }
                    val quizContainerModifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(shakeOffset.value.dp.roundToPx(), 0) }
                        .padding(vertical = 4.dp)
                    val quizOptionButton: @Composable (QuizOption, Modifier) -> Unit = { option, buttonModifier ->
                        val triedWrong = option.id in wrongIds
                        val labelText = when {
                            option.numericValue != null -> option.numericValue.toString()
                            option.choiceLabel == QuizOptionLabel.GoNextDoor ->
                                stringResource(Res.string.quiz_choice_go_next_door)
                            else -> stringResource(Res.string.quiz_choice_plenty_here)
                        }
                        FilledTonalButton(
                            onClick = {
                                if (option.isCorrect) {
                                    haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                                    soundPlayer.playQuizCorrect()
                                    onQuizSolved?.invoke()
                                } else {
                                    haptics.performHapticFeedback(HapticFeedbackType.Reject)
                                    soundPlayer.playQuizHint()
                                    wrongIds = wrongIds + option.id
                                    wrongShakePulse++
                                }
                            },
                            enabled = !triedWrong,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = buttonModifier.heightIn(min = 48.dp),
                        ) {
                            Text(
                                text = labelText,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                ),
                            )
                        }
                    }
                    when {
                        largeFont && hasTextChoices -> {
                            Column(
                                modifier = quizContainerModifier,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                for (option in activeQuiz.options) {
                                    quizOptionButton(option, Modifier.fillMaxWidth())
                                }
                            }
                        }
                        largeFont && activeQuiz.options.size > 2 -> {
                            Column(
                                modifier = quizContainerModifier,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                for (pair in activeQuiz.options.chunked(2)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                    ) {
                                        for (option in pair) {
                                            quizOptionButton(option, Modifier.weight(1f))
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                        else -> {
                            Row(
                                modifier = quizContainerModifier,
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            ) {
                                for (option in activeQuiz.options) {
                                    quizOptionButton(option, Modifier.weight(1f))
                                }
                            }
                        }
                    }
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
                                    contentDescription = stringResource(Res.string.lesson_previous_step),
                                )
                            }
                        }
                        TextButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                onQuizReveal?.invoke()
                            },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Icon(
                                Icons.Rounded.Visibility,
                                contentDescription = null,
                                modifier = Modifier.padding(end = 6.dp).size(18.dp),
                            )
                            Text(stringResource(Res.string.quiz_reveal_xray))
                        }
                    }
                } else {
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
                                    contentDescription = stringResource(Res.string.lesson_previous_step),
                                )
                            }
                        }
                        Button(
                            onClick = onAdvanceWithHaptic,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .semantics { stateDescription = progressDescription },
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = buttonContainer,
                                contentColor = buttonContent,
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        ) {
                            Text(
                                if (isLast) stringResource(Res.string.lesson_start_over) else action.localizedLabel(),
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
            val dotLabel = stringResource(Res.string.lesson_go_to_step, i + 1, totalSteps)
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

internal fun stepCountPillColors(colors: ColorScheme): Pair<Color, Color> =
    colors.onPrimaryContainer to colors.primaryContainer

private fun finishHeaderIconTint(colors: ColorScheme): Color {
    val green = Emerald300.luminance()
    val header = colors.primary.luminance()
    val contrast = (maxOf(green, header) + 0.05f) / (minOf(green, header) + 0.05f)
    return if (contrast >= 3f) Emerald300 else colors.onPrimary
}

@Preview
@Preview
@Preview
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
