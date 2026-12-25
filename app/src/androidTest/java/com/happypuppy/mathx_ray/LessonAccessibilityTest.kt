package com.happypuppy.mathx_ray

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.happypuppy.mathx_ray.domain.AdditionStage
import com.happypuppy.mathx_ray.domain.DigitRange
import com.happypuppy.mathx_ray.domain.Stage
import com.happypuppy.mathx_ray.domain.ThemeMode
import com.happypuppy.mathx_ray.domain.additionDisplayState
import com.happypuppy.mathx_ray.domain.generateSteps
import com.happypuppy.mathx_ray.domain.subtractionDisplayState
import com.happypuppy.mathx_ray.ui.components.DrawingView
import com.happypuppy.mathx_ray.ui.components.DrawingViewAdd
import com.happypuppy.mathx_ray.ui.components.LessonPanel
import com.happypuppy.mathx_ray.ui.components.NumericalView
import com.happypuppy.mathx_ray.ui.components.NumericalViewAdd
import com.happypuppy.mathx_ray.ui.components.StrikeThroughText
import com.happypuppy.mathx_ray.ui.screens.AdditionScreen
import com.happypuppy.mathx_ray.ui.screens.SettingsScreen
import com.happypuppy.mathx_ray.ui.screens.SubtractionScreen
import com.happypuppy.mathx_ray.ui.theme.DarkColorScheme
import com.happypuppy.mathx_ray.ui.theme.Emerald300
import com.happypuppy.mathx_ray.ui.theme.LightColorScheme
import com.happypuppy.mathx_ray.ui.theme.LightExtendedColors
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.roundToInt

@RunWith(AndroidJUnit4::class)
class LessonAccessibilityTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun subtractionDescriptionsFollowVisibleRegrouping() {
        var step by mutableIntStateOf(0)
        val steps = generateSteps(423, 156)
        rule.setContent {
            MathXRayTheme(dynamicColor = false) {
                val stage = steps[step].stage
                val state = subtractionDisplayState(423, 156, stage)
                Column {
                    NumericalView(state, stage, 423, 156)
                    DrawingView(state, stage, DigitRange.Three)
                    LessonPanel(steps[step], step, steps.size, { step++ })
                }
            }
        }

        rule.onNodeWithContentDescription("Numerical view. 423 minus 156.").assertExists()
        rule.onNodeWithContentDescription("X-ray proof drawing. 4 hundreds, 2 tens, 3 ones.").assertExists()
        rule.onNodeWithText("Check the Ones").performClick()
        rule.onNodeWithText("Ungroup Tens")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Step 2 of 5"))
            .performClick()

        rule.onNodeWithContentDescription("Numerical view. 423 minus 156.").assertDoesNotExist()
        rule.onNodeWithContentDescription("Ones: 13 minus 6 equals 7.", substring = true).assertExists()
        rule.onNodeWithContentDescription("6 ones crossed out.", substring = true).assertExists()
        rule.onNodeWithText("3. Trade Tens for Ones")
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        rule.onNodeWithText("Cross out 1 Ten", substring = true)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
        rule.onNodeWithText("Check the Tens").performClick()
        rule.onNodeWithText("Ungroup Hundreds").performClick()
        rule.onNodeWithText("Start over")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Step 5 of 5"))
    }

    @Test
    fun subtractionAcrossZeroShowsTenThenNineAndSupportsBackAndDots() {
        var step by mutableIntStateOf(0)
        val steps = generateSteps(403, 156)
        rule.setContent {
            MathXRayTheme(dynamicColor = false) {
                val stage = steps[step].stage
                val state = subtractionDisplayState(403, 156, stage)
                Column {
                    NumericalView(state, stage, 403, 156)
                    DrawingView(state, stage, DigitRange.Three)
                    LessonPanel(
                        step = steps[step],
                        stepIndex = step,
                        totalSteps = steps.size,
                        onAdvance = { if (step < steps.lastIndex) step++ else step = 0 },
                        onBack = { if (step > 0) step-- },
                        onSelectStep = { step = it },
                    )
                }
            }
        }

        rule.onNodeWithText("Check the Ones").performClick()
        rule.onNodeWithText("2. Ones: Zero Next Door!").assertExists()
        rule.onNodeWithText("Ungroup Hundreds").performClick()
        rule.onNodeWithContentDescription("Tens: 0 crossed out, 10 written.", substring = true).assertExists()
        rule.onNodeWithText("-1", useUnmergedTree = true).assertDoesNotExist()

        rule.onNodeWithText("Ungroup Tens").performClick()
        rule.onNodeWithContentDescription("Tens: 10 crossed out, 9 written.", substring = true).assertExists()
        rule.onNodeWithText("-1", useUnmergedTree = true).assertDoesNotExist()

        rule.onNodeWithContentDescription("Previous step").performClick()
        rule.onNodeWithText("3. Trade Hundreds for Tens").assertExists()

        rule.onNodeWithContentDescription("Go to step 5 of 5").performClick()
        rule.onNodeWithContentDescription("Answer: 247.", substring = true).assertExists()
        rule.onNodeWithContentDescription("1 ten traded away.", substring = true).assertExists()
        rule.onNodeWithContentDescription("5 tens crossed out.", substring = true).assertExists()
    }

    @Test
    fun additionDescriptionsAnnounceCompletedOnesAndCarry() {
        var step by mutableIntStateOf(0)
        rule.setContent {
            MathXRayTheme(dynamicColor = false) {
                val stage = if (step == 0) AdditionStage.Start else AdditionStage.AddOnes
                val state = additionDisplayState(8, 6, stage)
                Column {
                    NumericalViewAdd(state, 8, 6)
                    DrawingViewAdd(state, DigitRange.One)
                }
            }
        }

        rule.onNodeWithContentDescription("Numerical view. 8 plus 6.").assertExists()
        rule.onNodeWithContentDescription("X-ray proof drawing. 14 ones.").assertExists()
        rule.runOnIdle { step++ }
        rule.onNodeWithContentDescription("Ones: 8 plus 6 equals 14.", substring = true).assertExists()
        rule.onNodeWithContentDescription("1 ten carried in.", substring = true).assertExists()
        rule.onNodeWithText("8").assertDoesNotExist()
    }

    @Test
    fun standaloneStrikeThroughReadsAsCrossedOut() {
        rule.setContent {
            MathXRayTheme(dynamicColor = false) {
                StrikeThroughText("5", MaterialTheme.typography.bodyMedium, Color.Black)
            }
        }
        rule.onNodeWithContentDescription("5, crossed out").assertExists()
        rule.onNodeWithText("5").assertDoesNotExist()
    }

    @Test
    fun settingsRowsExposeToggleGroupAndHeadingSemantics() {
        var dynamicColor by mutableStateOf(true)
        var soundEffects by mutableStateOf(true)
        rule.setContent {
            MathXRayTheme(dynamicColor = false) {
                SettingsScreen(
                    themeMode = ThemeMode.System,
                    onThemeModeChange = {},
                    dynamicColor = dynamicColor,
                    onDynamicColorChange = { dynamicColor = it },
                    digitRange = DigitRange.Three,
                    onDigitRangeChange = {},
                    soundEffects = soundEffects,
                    onSoundEffectsChange = { soundEffects = it },
                )
            }
        }

        rule.onNodeWithText("Appearance").assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        rule.onNodeWithText("Dynamic color (Material You)").assertIsOn().performClick().assertIsOff()
        rule.onNodeWithText("Sound effects").assertIsOn().performClick().assertIsOff()
        rule.onNodeWithContentDescription("Theme")
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup))
        rule.onNodeWithContentDescription("Number range")
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup))
    }

    @Test
    fun bothNumericalViewsUseReadableCarryColorsInLightAndDark() {
        val modes = listOf(false to false, true to false, false to true, true to true)
        var mode by mutableIntStateOf(0)
        var surface = Color.Unspecified
        rule.setContent {
            val (dark, dynamic) = modes[mode]
            MathXRayTheme(darkTheme = dark, dynamicColor = dynamic) {
                val color = MaterialTheme.colorScheme.surface
                SideEffect { surface = color }
                Column {
                    Box(Modifier.testTag("subtraction")) {
                        NumericalView(subtractionDisplayState(423, 156, Stage.SubtractOnes), Stage.SubtractOnes, 423, 156)
                    }
                    Box(Modifier.testTag("addition")) {
                        NumericalViewAdd(additionDisplayState(8, 6, AdditionStage.AddOnes), 8, 6)
                    }
                }
            }
        }

        for (index in modes.indices) {
            rule.runOnIdle { mode = index }
            rule.waitForIdle()
            assertCarryContrast("13", "subtraction", surface)
            assertCarryContrast("1", "addition", surface)
        }
    }

    @Test
    fun finishHeaderIconContrastsWithStaticAndWallpaperPalettes() {
        val wallpaper = DarkColorScheme.copy(
            primary = Color(0xFFB8C6EE),
            onPrimary = Color(0xFF323F60),
        )
        val schemes = listOf(LightColorScheme, DarkColorScheme, wallpaper)
        var index by mutableIntStateOf(0)
        val steps = generateSteps(423, 156)
        rule.setContent {
            MaterialTheme(colorScheme = schemes[index]) {
                LessonPanel(steps.last(), steps.lastIndex, steps.size, {})
            }
        }

        for ((schemeIndex, scheme) in schemes.withIndex()) {
            rule.runOnIdle { index = schemeIndex }
            val pixels = rule.onNodeWithContentDescription("Step complete").captureToImage().toPixelMap()
            val iconColor = (0 until pixels.height).flatMap { y ->
                (0 until pixels.width).map { x -> pixels[x, y] }
            }.filter { it != scheme.primary }.groupingBy { it }.eachCount()
                .maxBy { it.value }.key
            val iconLuminance = iconColor.luminance()
            val headerLuminance = scheme.primary.luminance()
            val ratio = (maxOf(iconLuminance, headerLuminance) + 0.05f) /
                (minOf(iconLuminance, headerLuminance) + 0.05f)
            assertTrue("Finish header icon on ${scheme.primary} has contrast $ratio:1", ratio >= 3f)
            if (schemeIndex < 2) assertEquals(Emerald300, iconColor)
        }
    }

    @Test
    fun subtractionUnderlineMatchesSlotsAtLargeFontScales() {
        checkUnderline("6", "5", 0.5f) {
            NumericalView(subtractionDisplayState(987, 654, Stage.Start), Stage.Start, 987, 654)
        }
    }

    @Test
    fun additionUnderlineMatchesSlotsAtLargeFontScales() {
        checkUnderline("6", "5", 1.5f) {
            NumericalViewAdd(additionDisplayState(987, 654, AdditionStage.Start), 987, 654)
        }
    }

    @Test
    fun subtractionAndAdditionDoNotDoubleCountSolveOrLoseQuizProgressOnStateRestore() {
        var subSolves = 0
        var addSolves = 0
        var activeTab by mutableIntStateOf(0)
        var subStep by mutableIntStateOf(4)
        var addStep by mutableIntStateOf(1)

        rule.setContent {
            MathXRayTheme(dynamicColor = false) {
                val holder = rememberSaveableStateHolder()
                holder.SaveableStateProvider(key = activeTab) {
                    when (activeTab) {
                        0 -> SubtractionScreen(
                            wide = false,
                            topInput = 423,
                            bottomInput = 156,
                            digitRange = DigitRange.Three,
                            step = subStep,
                            onStepChange = { subStep = it },
                            onTopChange = {},
                            onBottomChange = {},
                            onSolveCompleted = { _, _, _ -> subSolves++ },
                        )
                        1 -> AdditionScreen(
                            wide = false,
                            topInput = 256,
                            bottomInput = 378,
                            digitRange = DigitRange.Three,
                            step = addStep,
                            onStepChange = { addStep = it },
                            onTopChange = {},
                            onBottomChange = {},
                            quizMode = true,
                            onSolveCompleted = { _, _, _ -> addSolves++ },
                        )
                        else -> Box(Modifier.testTag("otherTab"))
                    }
                }
            }
        }

        rule.waitForIdle()
        assertEquals(1, subSolves)

        // Dispose tab 0 and return to it via SaveableStateProvider: must not double-count solve
        rule.runOnIdle { activeTab = 2 }
        rule.waitForIdle()
        rule.runOnIdle { activeTab = 0 }
        rule.waitForIdle()
        assertEquals("Subtraction solve must not double-count on tab switch", 1, subSolves)

        // Switch to Addition Quiz Mode at step 1, answer quiz, switch away and back: quiz stays solved
        rule.runOnIdle { activeTab = 1 }
        rule.waitForIdle()
        rule.onNodeWithText("Show X-Ray").assertExists()
        rule.onNodeWithText("4").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Show X-Ray").assertDoesNotExist()

        rule.runOnIdle { activeTab = 2 }
        rule.waitForIdle()
        rule.runOnIdle { activeTab = 1 }
        rule.waitForIdle()
        rule.onNodeWithText("Show X-Ray").assertDoesNotExist()

        // Advance Addition to Finish and confirm solve counts once across tab switch
        rule.runOnIdle { addStep = 4 }
        rule.waitForIdle()
        assertEquals(1, addSolves)
        rule.runOnIdle { activeTab = 2 }
        rule.waitForIdle()
        rule.runOnIdle { activeTab = 1 }
        rule.waitForIdle()
        assertEquals("Addition solve must not double-count on tab switch", 1, addSolves)
    }

    @Test
    fun additionQuizModeMasksCarryInProofDrawingUntilAnswered() {
        rule.setContent {
            MathXRayTheme(dynamicColor = false) {
                AdditionScreen(
                    wide = false,
                    topInput = 256,
                    bottomInput = 378,
                    digitRange = DigitRange.Three,
                    step = 1,
                    onStepChange = {},
                    onTopChange = {},
                    onBottomChange = {},
                    quizMode = true,
                )
            }
        }

        rule.waitForIdle()
        rule.onNodeWithContentDescription("carried in", substring = true).assertDoesNotExist()

        // Answer 6 + 8 = 14 -> ones digit is 4
        rule.onNodeWithText("4").performClick()
        rule.waitForIdle()

        rule.onNodeWithContentDescription("1 ten carried in.", substring = true).assertExists()
    }

    @Test
    fun lessonPanelWarningBounceDoesNotRecomposeDuringAnimationTicks() {
        val steps = generateSteps(423, 156)
        var compositions = 0
        rule.mainClock.autoAdvance = false
        rule.setContent {
            MathXRayTheme(dynamicColor = false) {
                SideEffect { compositions++ }
                LessonPanel(
                    step = steps[1], // Stage.UngroupOnes -> showWarning == true
                    stepIndex = 1,
                    totalSteps = steps.size,
                    onAdvance = {},
                )
            }
        }
        rule.mainClock.advanceTimeByFrame()
        val baseline = compositions

        repeat(20) {
            rule.mainClock.advanceTimeBy(16L)
        }
        assertEquals(
            "Warning bounce animation must not trigger composition on animation ticks",
            baseline,
            compositions,
        )
    }

    @Test
    fun proofDrawingCrossDoesNotOverflowAtDoubleFontScale() {
        rule.setContent {
            DeviceConfigurationOverride(DeviceConfigurationOverride.FontScale(2f)) {
                MathXRayTheme(darkTheme = false, dynamicColor = false) {
                    DrawingView(
                        subtractionDisplayState(423, 156, Stage.Finish),
                        Stage.Finish,
                        DigitRange.Three,
                        modifier = Modifier.testTag("proof drawing"),
                    )
                }
            }
        }
        for (node in rule.onAllNodesWithText("X", useUnmergedTree = true).fetchSemanticsNodes()) {
            val layouts = mutableListOf<TextLayoutResult>()
            node.config[SemanticsActions.GetTextLayoutResult].action!!(layouts)
            assertFalse("Cross overflows its hundred block", layouts.single().hasVisualOverflow)
        }

        val pixels = rule.onNodeWithTag("proof drawing").captureToImage().toPixelMap()
        val block = LightExtendedColors.hundreds.fill
        val cross = LightExtendedColors.pieceStrike
        val blockSize = with(rule.density) { 22.dp.roundToPx() }
        val blockTop = (0 until pixels.height).first { y ->
            (0 until pixels.width).any { x -> pixels[x, y] == block }
        }
        val blockRows = blockTop until blockTop + blockSize
        val blockLeft = (0 until pixels.width).first { x -> blockRows.any { y -> pixels[x, y] == block } }
        val redPixels = blockRows.sumOf { y ->
            (blockLeft until blockLeft + blockSize).count { x -> pixels[x, y] == cross }
        }
        assertTrue("A red cross must be rendered inside the first hundred block", redPixels > 0)
    }

    private fun assertCarryContrast(text: String, tag: String, surface: Color) {
        val parent = hasAnyAncestor(hasTestTag(tag))
        val node = rule.onNode(hasText(text) and parent, useUnmergedTree = true)
            .fetchSemanticsNode()
        val layouts = mutableListOf<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action!!(layouts)
        val carry = layouts.single().layoutInput.style.color
        val ratio = (maxOf(carry.luminance(), surface.luminance()) + 0.05f) /
            (minOf(carry.luminance(), surface.luminance()) + 0.05f)
        assertTrue("$tag carry contrast is $ratio:1", ratio >= 4.5f)
    }

    private fun checkUnderline(first: String, second: String, leadingSlots: Float, content: @Composable () -> Unit) {
        var scaleIndex by mutableIntStateOf(0)
        val scales = listOf(2f, 3.5f)
        rule.setContent {
            DeviceConfigurationOverride(DeviceConfigurationOverride.ForcedSize(DpSize(411.dp, 740.dp))) {
                DeviceConfigurationOverride(DeviceConfigurationOverride.FontScale(scales[scaleIndex])) {
                    MathXRayTheme(dynamicColor = false) {
                        // The synthetic scale widens the glyphs. Give the operator and every slot room.
                        val width = if (scaleIndex == 0) 360.dp else 411.dp
                        Box(Modifier.width(width).testTag("numeric card")) { content() }
                    }
                }
            }
        }

        for ((index, scale) in scales.withIndex()) {
            rule.runOnIdle { scaleIndex = index }
            val start = rule.onNodeWithText(first, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            val next = rule.onNodeWithText(second, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            val card = rule.onNodeWithTag("numeric card")
            val bounds = card.fetchSemanticsNode().boundsInRoot
            val pixels = card.captureToImage().toPixelMap()
            val firstUnderlineRow = (start.bottom - bounds.top).roundToInt()
            val onSurface = Color(0xFF1E293B)
            val underline = (firstUnderlineRow until pixels.height)
                .map { y -> (0 until pixels.width).filter { x -> pixels[x, y] == onSurface } }
                .maxBy { it.size }
            val columnWidth = next.center.x - start.center.x
            val expectedStart = start.center.x - leadingSlots * columnWidth - bounds.left
            assertTrue("Underline should be visible at font scale $scale", underline.size > 100)
            assertEquals("Underline start at font scale $scale", expectedStart, underline.first().toFloat(), 2f)
        }
    }
}
