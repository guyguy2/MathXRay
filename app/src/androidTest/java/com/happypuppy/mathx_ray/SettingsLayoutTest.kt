package com.happypuppy.mathx_ray

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.FontScale
import androidx.compose.ui.test.ForcedSize
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.happypuppy.mathx_ray.domain.DigitRange
import com.happypuppy.mathx_ray.domain.ThemeMode
import com.happypuppy.mathx_ray.ui.screens.SettingsScreen
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsLayoutTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun numberRangeOptionsStayReadableAtDoubleFontScale() {
        var range by mutableStateOf(DigitRange.Three)
        rule.setContent {
            DeviceConfigurationOverride(DeviceConfigurationOverride.ForcedSize(DpSize(360.dp, 740.dp))) {
                DeviceConfigurationOverride(DeviceConfigurationOverride.FontScale(2f)) {
                    MathXRayTheme(dynamicColor = false) {
                        SettingsScreen(ThemeMode.System, {}, false, {}, range, { range = it })
                    }
                }
            }
        }

        for (label in listOf("Number range", "Easy", "Medium", "Hard")) {
            val text = rule.onNodeWithText(label, useUnmergedTree = true).fetchSemanticsNode()
            val layouts = mutableListOf<TextLayoutResult>()
            text.config[SemanticsActions.GetTextLayoutResult].action!!(layouts)
            assertEquals("$label must fit on one line", 1, layouts.single().lineCount)
        }

        rule.onNodeWithText("Medium").performScrollTo().performClick().assertIsSelected()
    }

    @Test
    fun soundEffectsToggleHasMinTouchTargetAndTogglesState() {
        var soundOn by mutableStateOf(true)
        rule.setContent {
            MathXRayTheme(dynamicColor = false) {
                SettingsScreen(
                    themeMode = ThemeMode.System,
                    onThemeModeChange = {},
                    dynamicColor = false,
                    onDynamicColorChange = {},
                    digitRange = DigitRange.Two,
                    onDigitRangeChange = {},
                    soundEffects = soundOn,
                    onSoundEffectsChange = { soundOn = it },
                )
            }
        }

        val soundRow = rule.onNodeWithText("Sound effects")
        soundRow.performScrollTo()
            .assertHeightIsAtLeast(48.dp)
            .assertIsOn()
            .performClick()
        rule.waitForIdle()
        assertEquals(false, soundOn)
        soundRow.assertIsOff()
        rule.onNodeWithText("Try It! Quiz mode")
            .performScrollTo()
            .assertHeightIsAtLeast(48.dp)
        rule.onNodeWithText("Dynamic color (Material You)")
            .performScrollTo()
            .assertHeightIsAtLeast(48.dp)
    }
}
