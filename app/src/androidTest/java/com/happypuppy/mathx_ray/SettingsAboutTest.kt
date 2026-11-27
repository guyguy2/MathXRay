package com.happypuppy.mathx_ray

import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsAboutTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun aboutShowsTheBuildVersion() {
        rule.onNodeWithText("Settings").performClick()
        val version = rule.activity.getString(R.string.settings_about_version, BuildConfig.VERSION_NAME)
        rule.onNodeWithText(version).performScrollTo().assertExists()
    }
}
