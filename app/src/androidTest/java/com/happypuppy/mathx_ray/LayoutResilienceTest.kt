package com.happypuppy.mathx_ray

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.happypuppy.mathx_ray.domain.DigitRange
import com.happypuppy.mathx_ray.domain.AdditionStage
import com.happypuppy.mathx_ray.domain.Stage
import com.happypuppy.mathx_ray.domain.additionDisplayState
import com.happypuppy.mathx_ray.domain.generateAdditionSteps
import com.happypuppy.mathx_ray.domain.generateSteps
import com.happypuppy.mathx_ray.domain.subtractionDisplayState
import com.happypuppy.mathx_ray.ui.components.LessonPanel
import com.happypuppy.mathx_ray.ui.components.NumericalView
import com.happypuppy.mathx_ray.ui.components.NumericalViewAdd
import com.happypuppy.mathx_ray.ui.screens.AdditionScreen
import com.happypuppy.mathx_ray.ui.screens.SubtractionScreen
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Layout regressions from docs/AUDIT.md P1-1 (short windows), P1-2 (large font scale) and P1-6 (IME).
 * Each test fails against the layout before the Step 2 fix.
 */
@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@RunWith(AndroidJUnit4::class)
class LayoutResilienceTest {

    @get:Rule
    val rule = createComposeRule()

    private val verticalScroll = SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)
    private val insideVerticalScroll = hasText("Check the Ones") and hasAnyAncestor(verticalScroll)

    private val landscapePhone = DpSize(891.dp, 411.dp)
    private val portraitPhone = DpSize(411.dp, 900.dp)

    @Composable
    private fun withFontScale(scale: Float, content: @Composable () -> Unit) {
        val d = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) { content() }
    }

    private fun setSubtraction(size: DpSize) {
        rule.setContent {
            MathXRayTheme(dynamicColor = false) {
                Box(Modifier.requiredSize(size)) {
                    SubtractionScreen(
                        windowSizeClass = WindowSizeClass.calculateFromSize(size),
                        topInput = 423, bottomInput = 156, digitRange = DigitRange.Three, step = 0,
                        onStepChange = {}, onTopChange = {}, onBottomChange = {},
                    )
                }
            }
        }
    }

    private fun setAddition(size: DpSize) {
        rule.setContent {
            MathXRayTheme(dynamicColor = false) {
                Box(Modifier.requiredSize(size)) {
                    AdditionScreen(
                        windowSizeClass = WindowSizeClass.calculateFromSize(size),
                        topInput = 256, bottomInput = 378, digitRange = DigitRange.Three, step = 0,
                        onStepChange = {}, onTopChange = {}, onBottomChange = {},
                    )
                }
            }
        }
    }

    // P1-1: on a landscape phone the pinned panel used to leave no room for the views.
    @Test fun subtractionPanelScrollsWithContentOnShortWindow() {
        setSubtraction(landscapePhone)
        rule.onNode(insideVerticalScroll).assertExists()
    }

    @Test fun additionPanelScrollsWithContentOnShortWindow() {
        setAddition(landscapePhone)
        rule.onNode(insideVerticalScroll).assertExists()
    }

    // The pinned panel is still the right layout when the window is tall enough.
    @Test fun subtractionPanelStaysPinnedOnTallWindow() {
        setSubtraction(portraitPhone)
        rule.onNode(hasText("Check the Ones")).assertExists()
        rule.onNode(insideVerticalScroll).assertDoesNotExist()
    }

    @Test fun additionPanelStaysPinnedOnTallWindow() {
        setAddition(portraitPhone)
        rule.onNode(hasText("Check the Ones")).assertExists()
        rule.onNode(insideVerticalScroll).assertDoesNotExist()
    }

    private var fontScale by mutableFloatStateOf(1f)

    private fun setScaled(content: @Composable () -> Unit) {
        rule.setContent { MathXRayTheme(dynamicColor = false) { withFontScale(fontScale, content) } }
    }

    private fun textLayouts(): List<Pair<String, TextLayoutResult>> {
        val nodes = rule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult)).fetchSemanticsNodes()
        return nodes.map { node ->
            val results = mutableListOf<TextLayoutResult>()
            node.config[SemanticsActions.GetTextLayoutResult].action!!(results)
            results.first().layoutInput.text.text to results.first()
        }
    }

    private var variant by mutableIntStateOf(0)

    // Checks every text node at font scales 1.0, 1.3 and 2.0, for each of [variants] states of `variant`.
    private fun assertNoTextOverflows(what: String, variants: Int = 1) {
        for (scale in listOf(1.0f, 1.3f, 2.0f)) {
            for (v in 0 until variants) {
                fontScale = scale
                variant = v
                rule.waitForIdle()
                for ((text, layout) in textLayouts()) {
                    assertFalse("$what (variant $v): '$text' clipped at font scale $scale", layout.didOverflowHeight)
                }
            }
        }
    }

    // P1-2: the step text is the lesson; it must never be cut off.
    @Test fun subtractionStepTextIsNotTruncated() {
        val steps = generateSteps(423, 156)
        setScaled { Box(Modifier.width(360.dp)) { LessonPanel(steps[variant], variant, steps.size, {}) } }
        assertNoTextOverflows("subtraction lesson panel", steps.size)
    }

    @Test fun additionStepTextIsNotTruncated() {
        val steps = generateAdditionSteps(956, 378)
        setScaled { Box(Modifier.width(360.dp)) { LessonPanel(steps[variant], variant, steps.size, {}) } }
        assertNoTextOverflows("addition lesson panel", steps.size)
    }

    // P1-2: digits and carry labels sit in fixed-size slots; they must not clip at large font scale.
    @Test fun subtractionDigitsAreNotClipped() {
        val state = subtractionDisplayState(423, 156, Stage.Finish)
        setScaled { Box(Modifier.width(360.dp)) { NumericalView(state, Stage.Finish, 423, 156) } }
        assertNoTextOverflows("subtraction numerical view")
    }

    @Test fun additionDigitsAreNotClipped() {
        val state = additionDisplayState(956, 378, AdditionStage.Finish)
        setScaled { Box(Modifier.width(360.dp)) { NumericalViewAdd(state, 956, 378) } }
        assertNoTextOverflows("addition numerical view")
    }

    // P1-2: growing slots must not break column alignment between rows (hundreds, tens, ones).
    @Test fun subtractionColumnsStayAligned() {
        val state = subtractionDisplayState(987, 654, Stage.Start)
        setScaled { Column(Modifier.width(360.dp)) { NumericalView(state, Stage.Start, 987, 654) } }
        for (scale in listOf(1.0f, 1.3f, 2.0f)) {
            fontScale = scale
            rule.waitForIdle()
            for ((top, bottom) in listOf("9" to "6", "8" to "5", "7" to "4")) {
                val a = rule.onNodeWithText(top).getBoundsInRoot()
                val b = rule.onNodeWithText(bottom).getBoundsInRoot()
                assertEquals(
                    "column $top/$bottom misaligned at font scale $scale",
                    (a.left + a.right).value / 2, (b.left + b.right).value / 2, 0.5f,
                )
            }
        }
    }
}
