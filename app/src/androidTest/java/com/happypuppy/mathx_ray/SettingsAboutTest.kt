package com.happypuppy.mathx_ray

import android.content.ContextWrapper
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.happypuppy.mathx_ray.domain.ParentGateChallenge
import com.happypuppy.mathx_ray.ui.screens.ParentGateDestination
import com.happypuppy.mathx_ray.ui.screens.ParentGateDialog
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme
import com.happypuppy.mathx_ray.util.AppVersionInfo
import com.happypuppy.mathx_ray.util.ExternalLinkLauncher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
        val versionLabel = "Version $fullVersion"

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

@RunWith(AndroidJUnit4::class)
class ParentGateAndLinkHardeningTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun parentGateAppliesCooldownOnFirstMissAndDismissesOnSecondMiss() {
        var passed = 0
        var dismissed = 0
        rule.mainClock.autoAdvance = false
        rule.setContent {
            MathXRayTheme(dynamicColor = false) {
                ParentGateDialog(
                    onPassed = { passed++ },
                    onDismiss = { dismissed++ },
                    destination = ParentGateDestination.PlayStore,
                    initialChallenge = ParentGateChallenge(left = 7, right = 8, choices = listOf(54, 56, 64)),
                    cooldownMillis = 2_000L,
                    maxAttempts = 2,
                )
            }
        }
        rule.mainClock.advanceTimeByFrame()

        // First wrong answer triggers retry prompt + cooldown disabling choices
        rule.onNodeWithText("54").performClick()
        rule.mainClock.advanceTimeByFrame()
        assertEquals(0, passed)
        assertEquals(0, dismissed)
        rule.onNodeWithText("Not quite", substring = true).assertIsDisplayed()

        // Find a regenerated choice and verify it is disabled during cooldown
        val eqText = rule.onNodeWithText("= ?", substring = true)
            .fetchSemanticsNode()
            .config[androidx.compose.ui.semantics.SemanticsProperties.Text]
            .single()
            .text
        val nums = Regex("\\d+").findAll(eqText).map { it.value.toInt() }.toList()
        val correctAnswer = nums[0] * nums[1]
        val wrongChoiceText = (30..90)
            .firstOrNull { candidate ->
                candidate != correctAnswer &&
                    rule.onAllNodes(androidx.compose.ui.test.hasText(candidate.toString()))
                        .fetchSemanticsNodes()
                        .isNotEmpty()
            }
            ?.toString()
        assertTrue("Expected a regenerated wrong choice button", wrongChoiceText != null)
        rule.onNodeWithText(wrongChoiceText!!).assertIsNotEnabled()

        // Advance past cooldown so regenerated choices re-enable, then tap wrong choice again
        rule.mainClock.advanceTimeBy(2_500L)
        rule.mainClock.advanceTimeByFrame()
        rule.onNodeWithText(wrongChoiceText).assertIsEnabled().performClick()
        rule.mainClock.advanceTimeByFrame()

        assertEquals(0, passed)
        assertEquals("Second wrong answer must dismiss parent gate", 1, dismissed)
    }

    @Test
    fun externalLinkLauncherSetsBrowsableAndHandlesSecurityException() {
        val capturedIntents = mutableListOf<Intent>()
        val baseContext = InstrumentationRegistry.getInstrumentation().targetContext
        val blockingContext = object : ContextWrapper(baseContext) {
            override fun startActivity(intent: Intent?) {
                if (intent != null) capturedIntents += intent
                throw SecurityException("Restricted profile")
            }
        }

        var urlErrors = 0
        ExternalLinkLauncher.openUrl(blockingContext, "https://guyguy2.github.io/MathXRay/privacy.html") {
            urlErrors++
        }
        assertEquals(1, urlErrors)
        assertEquals(1, capturedIntents.size)
        assertTrue(
            "Browser intent must declare CATEGORY_BROWSABLE",
            capturedIntents.single().hasCategory(Intent.CATEGORY_BROWSABLE),
        )

        var storeErrors = 0
        ExternalLinkLauncher.openPlayStore(blockingContext, "com.happypuppy.mathx_ray") {
            storeErrors++
        }
        assertEquals(1, storeErrors)
        assertEquals(
            "openPlayStore should try market:// then fall back to https://",
            3,
            capturedIntents.size,
        )
        assertTrue(capturedIntents.last().hasCategory(Intent.CATEGORY_BROWSABLE))
    }
}
