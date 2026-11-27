package com.happypuppy.mathx_ray

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.Locales
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.intl.LocaleList
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.happypuppy.mathx_ray.domain.generateAdditionSteps
import com.happypuppy.mathx_ray.domain.generateSteps
import com.happypuppy.mathx_ray.ui.components.LessonPanel
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LessonLocalizationTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun subtractionAndAdditionLessonCopyUsesTheActiveLocale() {
        val showAddition = mutableStateOf(false)
        val subtraction = generateSteps(423, 156)
        val addition = generateAdditionSteps(956, 378)

        rule.setContent {
            DeviceConfigurationOverride(DeviceConfigurationOverride.Locales(LocaleList(Locale("en-XA")))) {
                MathXRayTheme(dynamicColor = false) {
                    if (showAddition.value) {
                        LessonPanel(addition[2], 2, addition.size, {})
                    } else {
                        LessonPanel(subtraction.first(), 0, subtraction.size, {})
                    }
                }
            }
        }

        assertLocalizedLessonCopy()
        rule.runOnIdle { showAddition.value = true }
        assertLocalizedLessonCopy()
    }

    @Test
    fun subtractionTitlesStaySequentialWhenNoRegroupingIsNeeded() {
        val stepIndex = mutableIntStateOf(0)
        val steps = generateSteps(555, 111)
        rule.setContent {
            DeviceConfigurationOverride(DeviceConfigurationOverride.Locales(LocaleList(Locale("en-US")))) {
                MathXRayTheme(dynamicColor = false) {
                    LessonPanel(steps[stepIndex.intValue], stepIndex.intValue, steps.size, { stepIndex.intValue++ })
                }
            }
        }

        rule.onNodeWithText("1. Start: 555 - 111").assertExists()
        rule.onNodeWithText("Check the Ones").performClick()
        rule.onNodeWithText("2. Ones: Plenty of Pieces").assertExists()
        rule.onNodeWithText("Check the Tens").performClick()
        rule.onNodeWithText("3. Tens: Plenty of Pieces").assertExists()
        rule.onNodeWithText("Start over").assertExists()
    }

    private fun assertLocalizedLessonCopy() {
        val pseudolocalizedText = SemanticsMatcher("has accented pseudolocale text") { node ->
            node.config.getOrNull(SemanticsProperties.Text).orEmpty().any { value ->
                value.text.any { it.isLetter() && it.code > 127 }
            }
        }
        rule.onNode(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading) and pseudolocalizedText,
        ).assertExists()
        rule.onNode(
            SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite) and
                pseudolocalizedText,
        ).assertExists()
        rule.onNode(hasClickAction() and pseudolocalizedText).assertExists()
    }
}
