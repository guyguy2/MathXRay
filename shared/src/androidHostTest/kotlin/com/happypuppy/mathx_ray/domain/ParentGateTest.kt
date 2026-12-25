package com.happypuppy.mathx_ray.domain

import com.happypuppy.mathx_ray.ui.screens.PRIVACY_POLICY_URL
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

class ParentGateTest {

    @Test fun `parent gate always generates adult multiplication with 3 distinct choices containing answer`() {
        for (seed in 0 until 200) {
            val challenge = generateParentGateChallenge(Random(seed))
            assertTrue("left ${challenge.left} out of 6..9", challenge.left in 6..9)
            assertTrue("right ${challenge.right} out of 6..9", challenge.right in 6..9)
            assertEquals(challenge.left * challenge.right, challenge.answer)
            assertEquals(3, challenge.choices.size)
            assertEquals(3, challenge.choices.distinct().size)
            assertTrue("answer missing from choices", challenge.answer in challenge.choices)
            assertTrue("all choices must be positive", challenge.choices.all { it > 0 })
        }
    }

    @Test fun `parent gate regenerate excludes prior factor pair and enforces retry cap`() {
        assertTrue("retry cap must prevent unlimited attempts", PARENT_GATE_MAX_ATTEMPTS in 1..2)
        assertTrue("cooldown must slow down rapid tapping", PARENT_GATE_RETRY_COOLDOWN_MS >= 1_000L)
        for (seed in 0 until 100) {
            val first = generateParentGateChallenge(Random(seed))
            val next = generateParentGateChallenge(Random(seed), exclude = first.left to first.right)
            assertNotEquals(
                "Regenerated challenge should not repeat ${first.left}x${first.right}",
                first.left to first.right,
                next.left to next.right,
            )
            assertTrue(next.left in 6..9)
            assertTrue(next.right in 6..9)
            assertTrue(next.answer in next.choices)
        }
    }

    @Test fun `privacy policy URL uses HTTPS and docs privacy html covers all local keys and features`() {
        assertEquals("https://guyguy2.github.io/MathXRay/privacy.html", PRIVACY_POLICY_URL)
        val policyFile = File("../docs/privacy.html")
        assertTrue("docs/privacy.html must exist", policyFile.isFile)
        val html = policyFile.readText()
        for (requiredDisclosure in listOf(
            "Theme choice",
            "Color palette",
            "Dynamic color",
            "Practice number range",
            "Quiz mode",
            "sound pack",
            "solved problems",
            "Buddy Sticker Album",
            "Text-to-Speech",
            "App Store rating",
            "Okio",
        )) {
            assertTrue(
                "docs/privacy.html must disclose '$requiredDisclosure'",
                html.contains(requiredDisclosure, ignoreCase = true),
            )
        }
    }

    @Test fun `ios privacy manifest exists and is wired into Xcode resources`() {
        val manifest = File("../iosApp/iosApp/PrivacyInfo.xcprivacy")
        assertTrue("PrivacyInfo.xcprivacy must exist", manifest.isFile)
        val xml = manifest.readText()
        assertTrue(xml.contains("NSPrivacyTracking"))
        assertTrue(xml.contains("NSPrivacyAccessedAPICategoryFileTimestamp"))
        assertTrue(xml.contains("NSPrivacyAccessedAPICategorySystemBootTime"))

        val pbxproj = File("../iosApp/iosApp.xcodeproj/project.pbxproj")
        assertTrue("project.pbxproj must exist", pbxproj.isFile)
        assertTrue(
            "project.pbxproj must bundle PrivacyInfo.xcprivacy in Resources",
            pbxproj.readText().contains("PrivacyInfo.xcprivacy in Resources"),
        )
    }
}
