package com.happypuppy.mathx_ray.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.happypuppy.mathx_ray.R
import com.happypuppy.mathx_ray.audio.LocalSoundPlayer
import com.happypuppy.mathx_ray.domain.DigitRange
import com.happypuppy.mathx_ray.domain.StepKind
import com.happypuppy.mathx_ray.domain.additionDisplayState
import com.happypuppy.mathx_ray.domain.generateAdditionSteps
import com.happypuppy.mathx_ray.ui.components.DrawingViewAdd
import com.happypuppy.mathx_ray.ui.components.InputCard
import com.happypuppy.mathx_ray.ui.components.LessonPanel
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
) {
    val steps = remember(topInput, bottomInput, digitRange) { generateAdditionSteps(topInput, bottomInput, digitRange) }
    val safeStep = step.coerceIn(0, steps.lastIndex)
    val currentStep = steps[safeStep]
    val displayState = remember(topInput, bottomInput, currentStep.stage) {
        additionDisplayState(topInput, bottomInput, currentStep.stage)
    }
    val soundPlayer = LocalSoundPlayer.current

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
        inputCard = {
            InputCard(
                top = topInput,
                bottom = bottomInput,
                onTopChange = onTopChange,
                onBottomChange = onBottomChange,
                separator = stringResource(R.string.separator_add),
                topMin = digitRange.min,
                topMax = digitRange.max,
                bottomMin = 0,
                bottomMax = digitRange.max,
            )
        },
        numericalView = { mod ->
            NumericalViewAdd(displayState, topInput, bottomInput, modifier = mod, stage = currentStep.stage)
        },
        drawingView = { mod ->
            DrawingViewAdd(displayState, digitRange, modifier = mod, stage = currentStep.stage)
        },
        bottomBar = {
            LessonPanel(
                step = currentStep,
                stepIndex = safeStep,
                totalSteps = steps.size,
                onAdvance = onAdvance,
                onBack = onBack,
                onSelectStep = navigateToStep,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
        },
    )
}
