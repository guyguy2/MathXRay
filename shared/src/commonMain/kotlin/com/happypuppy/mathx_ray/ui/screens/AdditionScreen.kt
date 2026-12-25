package com.happypuppy.mathx_ray.ui.screens

import com.happypuppy.mathx_ray.resources.Res
import com.happypuppy.mathx_ray.resources.separator_add

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.unit.dp
import com.happypuppy.mathx_ray.audio.LocalSoundPlayer
import com.happypuppy.mathx_ray.domain.AdditionStage
import com.happypuppy.mathx_ray.domain.DigitRange
import com.happypuppy.mathx_ray.domain.MathSticker
import com.happypuppy.mathx_ray.domain.StepKind
import com.happypuppy.mathx_ray.domain.additionDisplayState
import com.happypuppy.mathx_ray.domain.generateAdditionSteps
import com.happypuppy.mathx_ray.domain.quizPromptFor
import com.happypuppy.mathx_ray.ui.components.DrawingViewAdd
import com.happypuppy.mathx_ray.ui.components.InputCard
import com.happypuppy.mathx_ray.ui.components.LessonPanelWithQuiz
import com.happypuppy.mathx_ray.ui.components.LessonScaffold
import com.happypuppy.mathx_ray.ui.components.NumericalViewAdd

@Composable
fun AdditionScreen(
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
    onSolveCompleted: ((hadRegroup: Boolean, reachedThousand: Boolean, wasQuiz: Boolean) -> Unit)? = null,
) {
    val steps = remember(topInput, bottomInput, digitRange) { generateAdditionSteps(topInput, bottomInput, digitRange) }
    val safeStep = step.coerceIn(0, steps.lastIndex)
    val currentStep = steps[safeStep]
    val displayState = remember(topInput, bottomInput, currentStep.stage) {
        additionDisplayState(topInput, bottomInput, currentStep.stage)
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

    val quizPrompt = remember(currentStep, quizMode) {
        if (quizMode) quizPromptFor(currentStep) else null
    }
    val quizSolvedForStep = safeStep in solvedSteps
    val quizActive = quizPrompt != null && !quizSolvedForStep

    LaunchedEffect(safeStep, topInput, bottomInput, digitRange) {
        if (currentStep.kind == StepKind.Finish && !recordedSolve) {
            recordedSolve = true
            onSolveCompleted?.invoke(
                displayState.carryOnes > 0 || displayState.carryTens > 0 || displayState.carryHundreds > 0,
                displayState.sum >= 1000,
                quizMode,
            )
        }
    }

    val navigateToStep = remember(steps, onStepChange, soundPlayer) {
        { target: Int ->
            val clamped = target.coerceIn(0, steps.lastIndex)
            when (steps[clamped].kind) {
                StepKind.Finish -> soundPlayer.playFinishFanfare()
                StepKind.Regroup -> soundPlayer.playCarrySnap()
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

    val drawingStage = if (quizActive) {
        when (currentStep.stage) {
            AdditionStage.AddOnes -> AdditionStage.Start
            AdditionStage.AddTens -> AdditionStage.AddOnes
            AdditionStage.AddHundreds -> AdditionStage.AddTens
            else -> currentStep.stage
        }
    } else {
        currentStep.stage
    }

    val drawingDisplayState = remember(topInput, bottomInput, drawingStage) {
        additionDisplayState(topInput, bottomInput, drawingStage)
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
                separator = stringResource(Res.string.separator_add),
                topMin = digitRange.min,
                topMax = digitRange.max,
                bottomMin = 0,
                bottomMax = digitRange.max,
            )
        },
        numericalView = { mod ->
            NumericalViewAdd(
                state = displayState,
                topInput = topInput,
                bottomInput = bottomInput,
                modifier = mod,
                stage = currentStep.stage,
                maskStageResult = if (quizActive) currentStep.stage else null,
            )
        },
        drawingView = { mod ->
            DrawingViewAdd(
                state = drawingDisplayState,
                digitRange = digitRange,
                modifier = mod,
                stage = currentStep.stage,
            )
        },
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
                        soundPlayer.playCarrySnap()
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
