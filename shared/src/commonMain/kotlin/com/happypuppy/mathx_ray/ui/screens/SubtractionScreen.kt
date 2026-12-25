package com.happypuppy.mathx_ray.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.happypuppy.mathx_ray.audio.LocalSoundPlayer
import com.happypuppy.mathx_ray.domain.DigitRange
import com.happypuppy.mathx_ray.domain.MathSticker
import com.happypuppy.mathx_ray.domain.Stage
import com.happypuppy.mathx_ray.domain.StepKind
import com.happypuppy.mathx_ray.domain.generateSteps
import com.happypuppy.mathx_ray.domain.quizPromptFor
import com.happypuppy.mathx_ray.domain.subtractionDisplayState
import com.happypuppy.mathx_ray.ui.components.DrawingView
import com.happypuppy.mathx_ray.ui.components.InputCard
import com.happypuppy.mathx_ray.ui.components.LessonPanelWithQuiz
import com.happypuppy.mathx_ray.ui.components.LessonScaffold
import com.happypuppy.mathx_ray.ui.components.NumericalView

internal val IntSetSaver = listSaver<Set<Int>, Int>(
    save = { it.toList() },
    restore = { it.toSet() },
)

@Composable
fun SubtractionScreen(
    wide: Boolean,
    topInput: Int,
    bottomInput: Int,
    digitRange: DigitRange,
    step: Int,
    onStepChange: (Int) -> Unit,
    onTopChange: (Int) -> Unit,
    onBottomChange: (Int) -> Unit,
    quizMode: Boolean = false,
    newlyUnlockedSticker: MathSticker? = null,
    onSolveCompleted: ((hadRegroup: Boolean, hadAcrossZero: Boolean, wasQuiz: Boolean) -> Unit)? = null,
) {
    val steps = remember(topInput, bottomInput, digitRange) { generateSteps(topInput, bottomInput, digitRange) }
    val safeStep = step.coerceIn(0, steps.lastIndex)
    val currentStep = steps[safeStep]
    val displayState = remember(topInput, bottomInput, currentStep.stage) {
        subtractionDisplayState(topInput, bottomInput, currentStep.stage)
    }
    val soundPlayer = LocalSoundPlayer.current

    var solvedSteps by rememberSaveable(
        topInput,
        bottomInput,
        digitRange,
        quizMode,
        stateSaver = IntSetSaver,
    ) {
        mutableStateOf(emptySet<Int>())
    }
    var recordedSolve by rememberSaveable(topInput, bottomInput, digitRange) {
        mutableStateOf(false)
    }

    val quizPrompt = remember(currentStep, displayState, quizMode) {
        if (quizMode) quizPromptFor(currentStep, displayState) else null
    }
    val quizSolvedForStep = safeStep in solvedSteps
    val quizActive = quizPrompt != null && !quizSolvedForStep

    LaunchedEffect(safeStep, topInput, bottomInput, digitRange) {
        if (currentStep.kind == StepKind.Finish && !recordedSolve) {
            recordedSolve = true
            onSolveCompleted?.invoke(
                displayState.needsUngroupOnes || displayState.needsUngroupTens,
                displayState.acrossZero,
                quizMode,
            )
        }
    }

    val navigateToStep = remember(steps, onStepChange, soundPlayer) {
        { target: Int ->
            val clamped = target.coerceIn(0, steps.lastIndex)
            when (steps[clamped].kind) {
                StepKind.Finish -> soundPlayer.playFinishFanfare()
                StepKind.Regroup -> soundPlayer.playRegroupSparkle()
                else -> soundPlayer.playStepPop(clamped)
            }
            onStepChange(clamped)
        }
    }

    val onAdvance = remember(steps.size, safeStep, navigateToStep) {
        { navigateToStep(if (safeStep < steps.size - 1) safeStep + 1 else 0) }
    }
    val onBack = remember(safeStep, navigateToStep) {
        { if (safeStep > 0) navigateToStep(safeStep - 1) }
    }

    LessonScaffold(
        wide = wide,
        celebrateFinish = currentStep.kind == StepKind.Finish,
        celebrateKey = Triple(topInput, bottomInput, safeStep),
        inputCard = {
            InputCard(
                top = topInput,
                bottom = bottomInput,
                onTopChange = onTopChange,
                onBottomChange = onBottomChange,
                topMin = digitRange.min,
                topMax = digitRange.max,
                bottomMin = 0,
                bottomMax = topInput,
            )
        },
        numericalView = { mod ->
            NumericalView(
                state = displayState,
                stage = currentStep.stage,
                topInput = topInput,
                bottomInput = bottomInput,
                modifier = mod,
                maskOnesResult = quizActive && currentStep.stage == Stage.SubtractOnes,
            )
        },
        drawingView = { mod -> DrawingView(displayState, currentStep.stage, digitRange, modifier = mod) },
        bottomBar = {
            LessonPanelWithQuiz(
                step = currentStep,
                stepIndex = safeStep,
                totalSteps = steps.size,
                onAdvance = onAdvance,
                onBack = onBack,
                onSelectStep = navigateToStep,
                quizPrompt = quizPrompt,
                quizSolvedForStep = quizSolvedForStep,
                onQuizSolved = {
                    solvedSteps = solvedSteps + safeStep
                    if (currentStep.kind == StepKind.Regroup) {
                        onAdvance()
                    }
                },
                onQuizReveal = {
                    solvedSteps = solvedSteps + safeStep
                },
                newlyUnlockedSticker = newlyUnlockedSticker,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
        },
    )
}
