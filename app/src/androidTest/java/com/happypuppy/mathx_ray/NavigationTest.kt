package com.happypuppy.mathx_ray

import android.content.res.Configuration
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavigationTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test fun backFromAdditionSelectsSubtraction() {
        rule.onNodeWithText("Add").performClick()
        rule.onNodeWithText("Add").assertIsSelected()

        Espresso.pressBack()

        rule.onNodeWithText("Subtract").assertIsSelected()
    }

    @Test fun activityRecreationRestoresSelectedTab() {
        rule.onNodeWithText("Settings").performClick()
        rule.onNodeWithText("Settings").assertIsSelected()

        rule.activityRule.scenario.recreate()

        rule.onNodeWithText("Settings").assertIsSelected()
    }

    @Test fun forcedThemeUpdatesActivityNightModeWithoutLosingSelection() {
        rule.onNodeWithText("Settings").performClick()
        selectSystemTheme()
        val systemMode = activityNightMode()
        val (label, expected) = if (systemMode == Configuration.UI_MODE_NIGHT_YES) {
            "Light" to Configuration.UI_MODE_NIGHT_NO
        } else {
            "Dark" to Configuration.UI_MODE_NIGHT_YES
        }

        try {
            rule.onNodeWithText(label).performClick()
            rule.waitUntil(5_000) { activityNightMode() == expected }
            rule.onNodeWithText("Settings").assertIsSelected()
        } finally {
            selectSystemTheme()
            rule.waitUntil(5_000) { activityNightMode() == systemMode }
        }
    }

    private fun selectSystemTheme() {
        rule.onNodeWithText("System").performClick()
        rule.waitUntil(5_000) {
            rule.onAllNodes(hasText("System") and isSelected()).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun activityNightMode(): Int {
        var mode = Configuration.UI_MODE_NIGHT_UNDEFINED
        rule.activityRule.scenario.onActivity {
            mode = it.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        }
        return mode
    }
}
