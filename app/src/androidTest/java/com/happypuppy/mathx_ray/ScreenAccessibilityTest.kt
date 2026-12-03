package com.happypuppy.mathx_ray

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.tryPerformAccessibilityChecks
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import com.happypuppy.mathx_ray.domain.ColorPalette
import com.happypuppy.mathx_ray.domain.DigitRange
import com.happypuppy.mathx_ray.domain.MathSticker
import com.happypuppy.mathx_ray.domain.ParentGateChallenge
import com.happypuppy.mathx_ray.domain.ThemeMode
import com.happypuppy.mathx_ray.ui.components.AdditionChallengeSheet
import com.happypuppy.mathx_ray.ui.components.StickerTrayDialog
import com.happypuppy.mathx_ray.ui.components.SubtractionChallengeSheet
import com.happypuppy.mathx_ray.ui.screens.AboutScreen
import com.happypuppy.mathx_ray.ui.screens.AdditionScreen
import com.happypuppy.mathx_ray.ui.screens.ParentGateDestination
import com.happypuppy.mathx_ray.ui.screens.ParentGateDialog
import com.happypuppy.mathx_ray.ui.screens.SettingsScreen
import com.happypuppy.mathx_ray.ui.screens.SubtractionScreen
import com.happypuppy.mathx_ray.ui.theme.LocalReducedMotion
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Permanent Compose Accessibility Test Framework (ATF) suite covering every
 * Math X-Ray screen, dialog, color palette, quiz state, and Light/Dark theme with zero allow-list.
 */
@RunWith(AndroidJUnit4::class)
class ScreenAccessibilityTest {

    @get:Rule
    val rule = createComposeRule()

    @Before
    fun setUp() {
        rule.enableAccessibilityChecks()
    }

    private fun checkAllWindows() {
        rule.waitForIdle()
        rule.onAllNodes(isRoot()).tryPerformAccessibilityChecks()
    }

    @Test
    fun subtractionScreen_lightAndDark_allKeyStages_passAccessibilityChecks() {
        var dark by mutableStateOf(false)
        var step by mutableIntStateOf(0)
        var top by mutableIntStateOf(423)
        var bottom by mutableIntStateOf(156)

        rule.setContent {
            MathXRayTheme(darkTheme = dark, dynamicColor = false) {
                SubtractionScreen(
                    wide = false,
                    topInput = top,
                    bottomInput = bottom,
                    digitRange = DigitRange.Three,
                    step = step,
                    onStepChange = { step = it },
                    onTopChange = {},
                    onBottomChange = {},
                )
            }
        }

        for (target in listOf(0, 1, 2, 4)) {
            rule.runOnIdle { step = target }
            checkAllWindows()
        }

        rule.runOnIdle {
            dark = true
            top = 403
            bottom = 156
            step = 1
        }
        checkAllWindows()
        rule.runOnIdle { step = 2 }
        checkAllWindows()
        rule.runOnIdle { step = 4 }
        checkAllWindows()
    }

    @Test
    fun additionScreen_lightAndDark_carryToThousand_passesAccessibilityChecks() {
        var dark by mutableStateOf(false)
        var step by mutableIntStateOf(0)

        rule.setContent {
            MathXRayTheme(darkTheme = dark, dynamicColor = false) {
                AdditionScreen(
                    wide = false,
                    topInput = 956,
                    bottomInput = 378,
                    digitRange = DigitRange.Three,
                    step = step,
                    onStepChange = { step = it },
                    onTopChange = {},
                    onBottomChange = {},
                )
            }
        }

        for (target in listOf(0, 1, 3, 4)) {
            rule.runOnIdle { step = target }
            checkAllWindows()
        }

        rule.runOnIdle {
            dark = true
            step = 3
        }
        checkAllWindows()
        rule.runOnIdle { step = 4 }
        checkAllWindows()
    }

    @Test
    fun quizMode_subtractionAndAddition_passAccessibilityChecks() {
        var showAddition by mutableStateOf(false)
        var step by mutableIntStateOf(1)

        rule.setContent {
            MathXRayTheme(darkTheme = false, dynamicColor = false) {
                if (!showAddition) {
                    SubtractionScreen(
                        wide = false,
                        topInput = 423,
                        bottomInput = 156,
                        digitRange = DigitRange.Three,
                        step = step,
                        onStepChange = { step = it },
                        onTopChange = {},
                        onBottomChange = {},
                        quizMode = true,
                    )
                } else {
                    AdditionScreen(
                        wide = false,
                        topInput = 256,
                        bottomInput = 378,
                        digitRange = DigitRange.Three,
                        step = step,
                        onStepChange = { step = it },
                        onTopChange = {},
                        onBottomChange = {},
                        quizMode = true,
                    )
                }
            }
        }

        // Regroup prompt + wrong answer hint
        rule.onNodeWithText("Plenty Here!").performClick()
        rule.onNodeWithText("Look at the X-Ray blocks and try again!").assertIsDisplayed()
        checkAllWindows()

        // Numeric prompt + Show X-Ray reveal
        rule.runOnIdle { step = 2 }
        rule.onNodeWithText("Show X-Ray").assertIsDisplayed()
        checkAllWindows()

        // Addition quiz prompt
        rule.runOnIdle {
            showAddition = true
            step = 1
        }
        rule.onNodeWithText("Show X-Ray").assertIsDisplayed()
        checkAllWindows()
    }

    @Test
    fun allColorPalettes_lightAndDark_passAccessibilityChecks() {
        var palette by mutableStateOf(ColorPalette.Playroom)
        var dark by mutableStateOf(false)

        rule.setContent {
            MathXRayTheme(darkTheme = dark, dynamicColor = false, colorPalette = palette) {
                SubtractionScreen(
                    wide = false,
                    topInput = 423,
                    bottomInput = 156,
                    digitRange = DigitRange.Three,
                    step = 2,
                    onStepChange = {},
                    onTopChange = {},
                    onBottomChange = {},
                )
            }
        }

        for (p in ColorPalette.entries) {
            for (d in listOf(false, true)) {
                rule.runOnIdle {
                    palette = p
                    dark = d
                }
                checkAllWindows()
            }
        }
    }

    @Test
    fun settingsScreen_lightAndDark_andRateMeParentGate_passAccessibilityChecks() {
        var dark by mutableStateOf(false)

        rule.setContent {
            MathXRayTheme(darkTheme = dark, dynamicColor = false) {
                SettingsScreen(
                    themeMode = ThemeMode.System,
                    onThemeModeChange = {},
                    dynamicColor = false,
                    onDynamicColorChange = {},
                    digitRange = DigitRange.Three,
                    onDigitRangeChange = {},
                    soundEffects = true,
                    onSoundEffectsChange = {},
                )
            }
        }

        checkAllWindows()
        rule.runOnIdle { dark = true }
        checkAllWindows()

        rule.onNodeWithText("Rate on Google Play").performScrollTo().performClick()
        rule.onNodeWithText("Parents & Guardians").assertIsDisplayed()
        checkAllWindows()
    }

    @Test
    fun aboutScreen_lightDark_licensesAndParentGates_passAccessibilityChecks() {
        var dark by mutableStateOf(false)

        rule.setContent {
            MathXRayTheme(darkTheme = dark, dynamicColor = false) {
                AboutScreen(onNavigateBack = {})
            }
        }

        checkAllWindows()
        rule.runOnIdle { dark = true }
        checkAllWindows()

        rule.onNodeWithText("Privacy Policy").performScrollTo().performClick()
        rule.onNodeWithText("Parents & Guardians").assertIsDisplayed()
        checkAllWindows()
        rule.onNodeWithText("Cancel").performClick()

        rule.onNodeWithText("Rate on Google Play").performScrollTo().performClick()
        rule.onNodeWithText("Parents & Guardians").assertIsDisplayed()
        checkAllWindows()
        rule.onNodeWithText("Cancel").performClick()

        rule.onNodeWithText("Open-source licenses").performScrollTo().performClick()
        rule.onNodeWithText("Close").assertIsDisplayed()
        checkAllWindows()
    }

    @Test
    fun stickerTrayDialog_passesAccessibilityChecks() {
        rule.setContent {
            MathXRayTheme(darkTheme = false, dynamicColor = false) {
                StickerTrayDialog(
                    unlockedIds = setOf(MathSticker.FirstSpark.id, MathSticker.ZeroHero.id),
                    solvedCount = 4,
                    onDismiss = {},
                )
            }
        }
        rule.onNodeWithText("Buddy Sticker Album").assertIsDisplayed()
        checkAllWindows()
    }

    @Test
    fun parentGateDialog_requiresCorrectAnswerAndPassesAccessibilityChecks() {
        var passed = 0
        rule.setContent {
            MathXRayTheme(darkTheme = false, dynamicColor = false) {
                ParentGateDialog(
                    onPassed = { passed++ },
                    onDismiss = {},
                    destination = ParentGateDestination.PlayStore,
                    initialChallenge = ParentGateChallenge(left = 7, right = 8, choices = listOf(54, 56, 64)),
                )
            }
        }
        checkAllWindows()
        rule.onNodeWithText("56").performClick()
        assertEquals(1, passed)
    }

    @Test
    fun challengeSheets_passesAccessibilityChecks() {
        var showAddition by mutableStateOf(false)

        rule.setContent {
            MathXRayTheme(darkTheme = false, dynamicColor = false) {
                if (showAddition) {
                    AdditionChallengeSheet(digitRange = DigitRange.Three, onSelect = {}, onDismiss = {})
                } else {
                    SubtractionChallengeSheet(digitRange = DigitRange.Three, onSelect = {}, onDismiss = {})
                }
            }
        }

        rule.onNodeWithText("Subtraction Challenges").assertIsDisplayed()
        checkAllWindows()

        rule.runOnIdle { showAddition = true }
        rule.onNodeWithText("Addition Challenges").assertIsDisplayed()
        checkAllWindows()
    }

    @Test
    fun finishStep_withReducedMotion_passesAccessibilityChecks() {
        rule.setContent {
            MathXRayTheme(darkTheme = false, dynamicColor = false) {
                CompositionLocalProvider(LocalReducedMotion provides true) {
                    SubtractionScreen(
                        wide = false,
                        topInput = 423,
                        bottomInput = 156,
                        digitRange = DigitRange.Three,
                        step = 4,
                        onStepChange = {},
                        onTopChange = {},
                        onBottomChange = {},
                    )
                }
            }
        }
        checkAllWindows()
    }
}

/**
 * Adaptive wide-landscape accessibility and 840.dp width-cap checks at true
 * 1:1 physical display density.
 */
@RunWith(AndroidJUnit4::class)
class AdaptiveScreenAccessibilityTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun setUp() {
        rule.enableAccessibilityChecks()
    }

    @After
    fun restoreOrientation() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            ActivityLifecycleMonitorRegistry.getInstance()
                .getActivitiesInStage(Stage.RESUMED)
                .filterIsInstance<ComponentActivity>()
                .forEach { it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED }
        }
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
    }

    private fun switchToWideLandscape() {
        rule.activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        val deadlineMs = SystemClock.elapsedRealtime() + 10_000L
        var isWideLandscape = false
        while (!isWideLandscape && SystemClock.elapsedRealtime() < deadlineMs) {
            InstrumentationRegistry.getInstrumentation().waitForIdleSync()
            InstrumentationRegistry.getInstrumentation().runOnMainSync {
                val resumed = ActivityLifecycleMonitorRegistry.getInstance()
                    .getActivitiesInStage(Stage.RESUMED)
                    .firstOrNull { it is ComponentActivity }
                if (resumed != null) {
                    val config = resumed.resources.configuration
                    isWideLandscape =
                        config.orientation == Configuration.ORIENTATION_LANDSCAPE &&
                            config.screenWidthDp >= 600
                }
            }
            if (!isWideLandscape) SystemClock.sleep(50L)
        }
        assertTrue("Expected wide landscape width >= 600dp", isWideLandscape)
    }

    @Test
    fun wideLandscapeSettingsAndSubtraction_passAccessibilityChecks_andCapSettingsWidth() {
        switchToWideLandscape()
        var showSettings by mutableStateOf(true)
        rule.setContent {
            MathXRayTheme(darkTheme = true, dynamicColor = false) {
                if (showSettings) {
                    SettingsScreen(
                        themeMode = ThemeMode.Dark,
                        onThemeModeChange = {},
                        dynamicColor = false,
                        onDynamicColorChange = {},
                        digitRange = DigitRange.Three,
                        onDigitRangeChange = {},
                        soundEffects = true,
                        onSoundEffectsChange = {},
                    )
                } else {
                    SubtractionScreen(
                        wide = true,
                        topInput = 423,
                        bottomInput = 156,
                        digitRange = DigitRange.Three,
                        step = 1,
                        onStepChange = {},
                        onTopChange = {},
                        onBottomChange = {},
                    )
                }
            }
        }
        rule.waitForIdle()
        val cardBounds = rule.onNodeWithText("Appearance").getUnclippedBoundsInRoot()
        val cardWidth = cardBounds.right - cardBounds.left
        assertTrue("Settings content width ($cardWidth) must stay <= 840.dp", cardWidth <= 840.dp)
        rule.onAllNodes(isRoot()).tryPerformAccessibilityChecks()

        rule.runOnIdle { showSettings = false }
        rule.waitForIdle()
        rule.onAllNodes(isRoot()).tryPerformAccessibilityChecks()
    }
}

/**
 * Cold-start verification that MainActivity installs Jetpack core-splashscreen
 * and transitions cleanly from Theme.MathXRay.Starting into the Compose UI.
 */
@RunWith(AndroidJUnit4::class)
class StartupSplashInstrumentedTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coldStart_transitionsPastSplashScreenToLessonUi() {
        rule.waitForIdle()
        rule.onNodeWithText("Subtract").assertIsDisplayed()
    }
}
