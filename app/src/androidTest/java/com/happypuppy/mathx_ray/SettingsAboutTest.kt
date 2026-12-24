package com.happypuppy.mathx_ray

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.happypuppy.mathx_ray.util.AppVersionInfo
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsAboutTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun settingsNavigatesToAboutAndOpensLicensesDialog() {
        rule.onNodeWithText("Settings").performClick()
        val fullVersion = AppVersionInfo.getFullVersionInfo(rule.activity)
        val versionLabel = rule.activity.getString(R.string.settings_about_version, fullVersion)

        rule.onNodeWithText("About Math X-Ray").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText(versionLabel).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("About Math X-Ray").performClick()

        rule.onNodeWithText("Offline \u00B7 Ad-free \u00B7 No data collected").assertIsDisplayed()
        rule.onNodeWithText("Families safe").assertIsDisplayed()
        rule.onNodeWithText(versionLabel).assertIsDisplayed()
        rule.onNodeWithText("Privacy Policy").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Rate on Google Play").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Happy Puppy Apps").performScrollTo().assertIsDisplayed()

        rule.onNodeWithText("Open-source licenses").performScrollTo().performClick()
        rule.onNodeWithText("Close").assertIsDisplayed().performClick()
    }
}
