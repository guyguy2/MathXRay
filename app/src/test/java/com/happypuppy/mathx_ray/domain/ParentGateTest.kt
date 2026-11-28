package com.happypuppy.mathx_ray.domain

import com.happypuppy.mathx_ray.ui.screens.PRIVACY_POLICY_URL
import org.junit.Assert.assertEquals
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

    @Test fun `privacy policy URL uses HTTPS and matches docs privacy html`() {
        assertEquals("https://guyguy2.github.io/MathXRay/privacy.html", PRIVACY_POLICY_URL)
        assertTrue("docs/privacy.html must exist", File("../docs/privacy.html").isFile)
    }
}
