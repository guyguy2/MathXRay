package com.happypuppy.mathx_ray.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.happypuppy.mathx_ray.domain.generateAdditionSteps
import com.happypuppy.mathx_ray.ui.components.DrawingViewAdd
import com.happypuppy.mathx_ray.ui.components.InputCard
import com.happypuppy.mathx_ray.ui.components.LessonPanel
import com.happypuppy.mathx_ray.ui.components.NumericalViewAdd

@Composable
fun AdditionScreen(
    windowSizeClass: WindowSizeClass,
    topInput: Int,
    bottomInput: Int,
    onTopChange: (Int) -> Unit,
    onBottomChange: (Int) -> Unit,
) {
    var step by rememberSaveable { mutableIntStateOf(0) }

    val steps = remember(topInput, bottomInput) { generateAdditionSteps(topInput, bottomInput) }

    LaunchedEffect(topInput, bottomInput) { step = 0 }

    val onAdvance = { step = if (step < steps.size - 1) step + 1 else 0 }

    val currentStep = steps.getOrNull(step) ?: steps.first()
    val wide = windowSizeClass.widthSizeClass >= WindowWidthSizeClass.Medium

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            LessonPanel(
                step = currentStep,
                stepIndex = step,
                totalSteps = steps.size,
                onAdvance = onAdvance,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
        },
    ) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(horizontal = 12.dp, vertical = 4.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            InputCard(
                top = topInput,
                bottom = bottomInput,
                onTopChange = onTopChange,
                onBottomChange = onBottomChange,
                separator = "+",
                bottomMax = 999,
            )
            if (wide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    NumericalViewAdd(topInput, bottomInput, currentStep.stage, modifier = Modifier.weight(1f))
                    DrawingViewAdd(topInput, bottomInput, currentStep.stage, modifier = Modifier.weight(1f))
                }
            } else {
                NumericalViewAdd(topInput, bottomInput, currentStep.stage, modifier = Modifier.fillMaxWidth())
                DrawingViewAdd(topInput, bottomInput, currentStep.stage, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
