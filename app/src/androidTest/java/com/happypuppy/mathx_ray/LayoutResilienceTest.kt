package com.happypuppy.mathx_ray

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.happypuppy.mathx_ray.domain.DigitRange
import com.happypuppy.mathx_ray.domain.AdditionStage
import com.happypuppy.mathx_ray.domain.MathSticker
import com.happypuppy.mathx_ray.domain.ParentGateChallenge
import com.happypuppy.mathx_ray.domain.Stage
import com.happypuppy.mathx_ray.domain.additionDisplayState
import com.happypuppy.mathx_ray.domain.generateAdditionSteps
import com.happypuppy.mathx_ray.domain.generateSteps
import com.happypuppy.mathx_ray.domain.subtractionDisplayState
import com.happypuppy.mathx_ray.ui.components.LessonPanel
import com.happypuppy.mathx_ray.ui.components.NumericalView
import com.happypuppy.mathx_ray.ui.components.NumericalViewAdd
import com.happypuppy.mathx_ray.ui.components.StickerTrayDialog
import com.happypuppy.mathx_ray.ui.screens.AboutScreen
import com.happypuppy.mathx_ray.ui.screens.AdditionScreen
import com.happypuppy.mathx_ray.ui.screens.ParentGateDestination
import com.happypuppy.mathx_ray.ui.screens.ParentGateDialog
import com.happypuppy.mathx_ray.ui.screens.SubtractionScreen
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Layout regressions from docs/AUDIT.md P1-1 (short windows) and P1-2 (large font scale).
 * Failing before the Step 2 fix: the two `PanelScrollsWithContentOnShortWindow` tests, the two
 * `StepTextIsNotTruncated` tests and the two `DigitsAreNotClipped` tests.
 * Passing before and after, as regression guards: the two `PanelStaysPinnedOnTallWindow` tests and
 * the column alignment tests.
 * Not covered: the keyboard (P1-6), which needs a real IME; it was checked with emulator screenshots.
 */
@RunWith(AndroidJUnit4::class)
class LayoutResilienceTest {

    @get:Rule
    val rule = createComposeRule()

    private val verticalScroll = SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)
    private val insideVerticalScroll = hasText("Check the Ones") and hasAnyAncestor(verticalScroll)

    private val landscapePhone = DpSize(891.dp, 411.dp)
    private val portraitPhone = DpSize(411.dp, 900.dp)

    @Composable
    private fun WithFontScale(scale: Float, content: @Composable () -> Unit) {
        val d = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) { content() }
    }

    @Composable
    private fun WithWindowSize(size: DpSize, content: @Composable () -> Unit) {
        val configuration = Configuration(LocalConfiguration.current).apply {
            screenWidthDp = size.width.value.toInt()
            screenHeightDp = size.height.value.toInt()
        }
        CompositionLocalProvider(LocalConfiguration provides configuration) {
            Box(Modifier.requiredSize(size)) { content() }
        }
    }

    private fun setSubtraction(size: DpSize, step: Int = 0) {
        rule.setContent {
            MathXRayTheme(dynamicColor = false) {
                WithFontScale(fontScale) {
                    WithWindowSize(size) {
                        SubtractionScreen(
                            wide = size.width >= 600.dp,
                            topInput = 423, bottomInput = 156, digitRange = DigitRange.Three, step = step,
                            onStepChange = {}, onTopChange = {}, onBottomChange = {},
                        )
                    }
                }
            }
        }
    }

    private fun setAddition(size: DpSize) {
        rule.setContent {
            MathXRayTheme(dynamicColor = false) {
                WithWindowSize(size) {
                    AdditionScreen(
                        wide = size.width >= 600.dp,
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
        rule.waitForIdle()
        rule.onNode(insideVerticalScroll).assertExists()
    }

    @Test fun additionPanelScrollsWithContentOnShortWindow() {
        setAddition(landscapePhone)
        rule.waitForIdle()
        rule.onNode(insideVerticalScroll).assertExists()
    }

    // The pinned panel is still the right layout when the window is tall enough.
    @Test fun subtractionPanelStaysPinnedOnTallWindow() {
        setSubtraction(portraitPhone)
        rule.waitForIdle()
        rule.onNode(hasText("Check the Ones")).assertExists()
        rule.onNode(insideVerticalScroll).assertDoesNotExist()
    }

    @Test fun additionPanelStaysPinnedOnTallWindow() {
        setAddition(portraitPhone)
        rule.waitForIdle()
        rule.onNode(hasText("Check the Ones")).assertExists()
        rule.onNode(insideVerticalScroll).assertDoesNotExist()
    }

    @Test fun subtractionPanelScrollsAtLargeFontScaleOnTallWindow() {
        setSubtraction(DpSize(360.dp, 740.dp), step = 1)
        val advance = hasText("Ungroup Tens")
        val insideScroll = advance and hasAnyAncestor(verticalScroll)

        show(1.3f)
        rule.onNode(advance).assertExists()
        rule.onNode(insideScroll).assertDoesNotExist()

        show(2f)
        rule.onNode(insideScroll).assertExists()
    }

    private var fontScale by mutableFloatStateOf(1f)
    private var variant by mutableIntStateOf(0)

    private fun setScaled(content: @Composable () -> Unit) {
        rule.setContent { MathXRayTheme(dynamicColor = false) { WithFontScale(fontScale, content) } }
    }

    private fun show(scale: Float, v: Int = 0) {
        rule.runOnIdle {
            fontScale = scale
            variant = v
        }
        rule.waitForIdle()
    }

    private fun textNodes(): List<Pair<SemanticsNode, TextLayoutResult>> =
        rule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult), useUnmergedTree = true)
            .fetchSemanticsNodes()
            .map { node ->
                val results = mutableListOf<TextLayoutResult>()
                node.config[SemanticsActions.GetTextLayoutResult].action!!(results)
                node to results.first()
            }

    // Checks every text node at font scales 1.0, 1.3 and 2.0, for each of [variants] states of `variant`:
    // not clipped in either direction, as many lines as it would need if it could grow freely, and
    // (when [containerTag] is given) inside that container.
    private fun assertNoTextOverflows(what: String, variants: Int = 1, containerTag: String? = null) {
        for (scale in listOf(1.0f, 1.3f, 2.0f)) {
            for (v in 0 until variants) {
                show(scale, v)
                val container = containerTag?.let { rule.onNodeWithTag(it).fetchSemanticsNode().boundsInRoot }
                val layouts = textNodes()
                assertTrue("$what must have text layouts to check", layouts.isNotEmpty())
                for ((node, layout) in layouts) {
                    val input = layout.layoutInput
                    val where = "$what (variant $v): '${input.text.text}' at font scale $scale"
                    assertFalse("$where is clipped vertically", layout.didOverflowHeight)
                    // The longest word must fit on a line; otherwise it is broken or clipped horizontally.
                    assertTrue(
                        "$where is too wide for its box: ${layout.multiParagraph.minIntrinsicWidth} > ${layout.size.width}",
                        layout.multiParagraph.minIntrinsicWidth <= layout.size.width + 1f,
                    )
                    val free = TextMeasurer(input.fontFamilyResolver, input.density, input.layoutDirection).measure(
                        text = input.text,
                        style = input.style,
                        softWrap = input.softWrap,
                        constraints = Constraints(maxWidth = input.constraints.maxWidth),
                    )
                    assertEquals("$where shows ${layout.lineCount} lines but needs ${free.lineCount}", free.lineCount, layout.lineCount)
                    if (container != null) {
                        val b = node.boundsInRoot
                        assertTrue(
                            "$where is outside its container: $b vs $container",
                            b.left >= container.left - 1f && b.right <= container.right + 1f &&
                                b.top >= container.top - 1f && b.bottom <= container.bottom + 1f,
                        )
                    }
                }
            }
        }
    }

    // P1-2: the step text is the lesson; it must never be cut off.
    @Test fun subtractionStepTextIsNotTruncated() {
        val steps = generateSteps(423, 156)
        setScaled { Box(Modifier.width(360.dp).testTag("panel")) { LessonPanel(steps[variant], variant, steps.size, {}) } }
        assertNoTextOverflows("subtraction lesson panel", steps.size, containerTag = "panel")
    }

    @Test fun additionStepTextIsNotTruncated() {
        val steps = generateAdditionSteps(956, 378)
        setScaled { Box(Modifier.width(360.dp).testTag("panel")) { LessonPanel(steps[variant], variant, steps.size, {}) } }
        assertNoTextOverflows("addition lesson panel", steps.size, containerTag = "panel")
    }

    @Test fun fourPlaceAdditionProofFitsBesideTheRailAtDoubleFontScale() {
        // At the 600dp breakpoint the rail used 134dp on the Pixel 10.
        assertFourPlaceAdditionProofFits(DpSize(600.dp, 360.dp), contentWidth = 466.dp, wide = true)
    }

    @Test fun fourPlaceAdditionProofFitsNarrowPortraitAtDoubleFontScale() {
        assertFourPlaceAdditionProofFits(DpSize(360.dp, 800.dp), contentWidth = 360.dp, wide = false)
    }

    private fun assertFourPlaceAdditionProofFits(windowSize: DpSize, contentWidth: Dp, wide: Boolean) {
        val step = generateAdditionSteps(956, 378).lastIndex
        rule.setContent {
            DeviceConfigurationOverride(DeviceConfigurationOverride.ForcedSize(windowSize)) {
                DeviceConfigurationOverride(DeviceConfigurationOverride.FontScale(2f)) {
                    WithWindowSize(windowSize) {
                        MathXRayTheme(dynamicColor = false) {
                            Box(Modifier.width(contentWidth)) {
                                AdditionScreen(
                                    wide = wide, topInput = 956, bottomInput = 378,
                                    digitRange = DigitRange.Three, step = step,
                                    onStepChange = {}, onTopChange = {}, onBottomChange = {},
                                )
                            }
                        }
                    }
                }
            }
        }
        rule.onNodeWithText("5. Done: 956 + 378 = 1334").assertExists()

        val layouts = textNodes().associate { (_, layout) -> layout.layoutInput.text.text to layout }
        for (label in listOf("THOUSANDS", "HUNDREDS", "TENS", "ONES")) {
            val layout = checkNotNull(layouts[label]) { "$label is missing from the proof drawing" }
            assertEquals("$label must fit on one line", 1, layout.lineCount)
            assertTrue(
                "$label needs ${layout.multiParagraph.minIntrinsicWidth}px but has ${layout.size.width}px",
                layout.multiParagraph.minIntrinsicWidth <= layout.size.width + 1f,
            )
            assertFalse("$label is clipped vertically", layout.didOverflowHeight)
        }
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

    private fun centerX(text: String): Float = rule.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.center.x

    private fun assertSameColumn(what: String, scale: Float, texts: List<String>) {
        val centers = texts.map { centerX(it) }
        texts.forEachIndexed { i, t ->
            assertEquals("$what: '$t' is not in the column of '${texts[0]}' at font scale $scale", centers[0], centers[i], 0.5f)
        }
    }

    // P1-2: growing slots must not break column alignment between rows (hundreds, tens, ones).
    @Test fun subtractionColumnsStayAligned() {
        val state = subtractionDisplayState(987, 654, Stage.Start)
        setScaled { Column(Modifier.width(360.dp)) { NumericalView(state, Stage.Start, 987, 654) } }
        for (scale in listOf(1.0f, 1.3f, 2.0f)) {
            show(scale)
            assertSameColumn("hundreds", scale, listOf("9", "6"))
            assertSameColumn("tens", scale, listOf("8", "5"))
            assertSameColumn("ones", scale, listOf("7", "4"))
        }
    }

    // P1-2: the small carry labels and the big digits live in differently sized slots, so a label must
    // still sit in the same column as the digits below it.
    @Test fun subtractionCarryLabelsAlignWithDigitColumns() {
        val state = subtractionDisplayState(423, 156, Stage.SubtractOnes)
        setScaled { Column(Modifier.width(360.dp)) { NumericalView(state, Stage.SubtractOnes, 423, 156) } }
        for (scale in listOf(1.0f, 1.3f, 2.0f)) {
            show(scale)
            // ones column: carry label 13 (3 + 10), top digit 3, bottom digit 6, result digit 7
            assertSameColumn("ones", scale, listOf("13", "3", "6", "7"))
        }
    }

    @Test fun parentGateDialogStacksChoicesAtDoubleFontScale() {
        var passed = 0
        rule.setContent {
            DeviceConfigurationOverride(DeviceConfigurationOverride.ForcedSize(DpSize(360.dp, 740.dp))) {
                DeviceConfigurationOverride(DeviceConfigurationOverride.FontScale(2f)) {
                    MathXRayTheme(dynamicColor = false) {
                        ParentGateDialog(
                            onPassed = { passed++ },
                            onDismiss = {},
                            destination = ParentGateDestination.PlayStore,
                            initialChallenge = ParentGateChallenge(left = 7, right = 8, choices = listOf(54, 56, 64)),
                        )
                    }
                }
            }
        }
        rule.waitForIdle()
        val first = rule.onNodeWithText("54").fetchSemanticsNode().boundsInRoot
        val second = rule.onNodeWithText("56").fetchSemanticsNode().boundsInRoot
        val third = rule.onNodeWithText("64").fetchSemanticsNode().boundsInRoot
        assertTrue("Expected 54 above 56 at 2.0x font scale: $first vs $second", first.bottom <= second.top + 1f)
        assertTrue("Expected 56 above 64 at 2.0x font scale: $second vs $third", second.bottom <= third.top + 1f)
        for (choice in listOf("54", "56", "64")) {
            val layouts = mutableListOf<TextLayoutResult>()
            rule.onNodeWithText(choice, useUnmergedTree = true).fetchSemanticsNode()
                .config[SemanticsActions.GetTextLayoutResult].action!!(layouts)
            assertEquals("Choice '$choice' must stay single-line at 2.0x font scale", 1, layouts.single().lineCount)
        }
        rule.onNodeWithText("56").performScrollTo().performClick()
        assertEquals(1, passed)
    }

    @Test fun stickerTrayDialogFallsBackToSingleColumnAtDoubleFontScale() {
        rule.setContent {
            DeviceConfigurationOverride(DeviceConfigurationOverride.ForcedSize(DpSize(360.dp, 740.dp))) {
                DeviceConfigurationOverride(DeviceConfigurationOverride.FontScale(2f)) {
                    MathXRayTheme(dynamicColor = false) {
                        StickerTrayDialog(
                            unlockedIds = setOf(MathSticker.FirstSpark.id, MathSticker.ZeroHero.id),
                            solvedCount = 4,
                            onDismiss = {},
                        )
                    }
                }
            }
        }
        rule.waitForIdle()
        val first = rule.onNodeWithText("First Spark", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val second = rule.onNodeWithText("Regroup Star", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertTrue(
            "Expected sticker cards to stack in 1 column at 2.0x font scale: $first vs $second",
            first.bottom <= second.top + 1f,
        )
        for ((_, layout) in textNodes()) {
            assertFalse("'${layout.layoutInput.text.text}' clipped vertically at 2.0x", layout.didOverflowHeight)
            assertTrue(
                "'${layout.layoutInput.text.text}' too wide for box: ${layout.multiParagraph.minIntrinsicWidth} > ${layout.size.width}",
                layout.multiParagraph.minIntrinsicWidth <= layout.size.width + 1f,
            )
        }
    }

    @Test fun aboutLicensesDialogScrollsAtDoubleFontScale() {
        rule.setContent {
            DeviceConfigurationOverride(DeviceConfigurationOverride.ForcedSize(DpSize(360.dp, 740.dp))) {
                DeviceConfigurationOverride(DeviceConfigurationOverride.FontScale(2f)) {
                    MathXRayTheme(dynamicColor = false) {
                        AboutScreen(onNavigateBack = {})
                    }
                }
            }
        }
        rule.onNodeWithText("Open-source licenses").performScrollTo().performClick()
        rule.onNode(
            hasText("Nunito and JetBrains Mono", substring = true) and hasAnyAncestor(verticalScroll),
        ).assertExists()
        rule.onNodeWithText("Close").assertIsDisplayed().performClick()
    }

    @Test fun quizTextChoicesStackVerticallyAtDoubleFontScale() {
        rule.setContent {
            DeviceConfigurationOverride(DeviceConfigurationOverride.ForcedSize(DpSize(360.dp, 740.dp))) {
                DeviceConfigurationOverride(DeviceConfigurationOverride.FontScale(2f)) {
                    WithWindowSize(DpSize(360.dp, 740.dp)) {
                        MathXRayTheme(dynamicColor = false) {
                            SubtractionScreen(
                                wide = false,
                                topInput = 423,
                                bottomInput = 156,
                                digitRange = DigitRange.Three,
                                step = 1,
                                onStepChange = {},
                                onTopChange = {},
                                onBottomChange = {},
                                quizMode = true,
                            )
                        }
                    }
                }
            }
        }
        rule.waitForIdle()
        rule.onNodeWithText("Plenty Here!").performScrollTo()
        val goNext = rule.onNodeWithText("Go Next Door!").fetchSemanticsNode().boundsInRoot
        val plenty = rule.onNodeWithText("Plenty Here!").fetchSemanticsNode().boundsInRoot
        assertTrue(
            "Expected quiz text choices to stack vertically at 2.0x: $goNext vs $plenty",
            goNext.bottom <= plenty.top + 1f,
        )
        for (choice in listOf("Go Next Door!", "Plenty Here!")) {
            val layouts = mutableListOf<TextLayoutResult>()
            rule.onNodeWithText(choice, useUnmergedTree = true).fetchSemanticsNode()
                .config[SemanticsActions.GetTextLayoutResult].action!!(layouts)
            val layout = layouts.single()
            assertFalse("'$choice' clipped vertically at 2.0x", layout.didOverflowHeight)
            assertTrue(
                "'$choice' word wider than box: ${layout.multiParagraph.minIntrinsicWidth} > ${layout.size.width}",
                layout.multiParagraph.minIntrinsicWidth <= layout.size.width + 1f,
            )
        }
    }

    @Test fun quizNumericChoicesArrangeWithoutOverflowAtDoubleFontScale() {
        rule.setContent {
            DeviceConfigurationOverride(DeviceConfigurationOverride.ForcedSize(DpSize(360.dp, 740.dp))) {
                DeviceConfigurationOverride(DeviceConfigurationOverride.FontScale(2f)) {
                    WithWindowSize(DpSize(360.dp, 740.dp)) {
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
                }
            }
        }
        rule.onNodeWithText("Show X-Ray").performScrollTo()
        for ((_, layout) in textNodes()) {
            assertFalse("'${layout.layoutInput.text.text}' clipped vertically at 2.0x", layout.didOverflowHeight)
            assertTrue(
                "'${layout.layoutInput.text.text}' too wide for box: ${layout.multiParagraph.minIntrinsicWidth} > ${layout.size.width}",
                layout.multiParagraph.minIntrinsicWidth <= layout.size.width + 1f,
            )
        }
    }
}
