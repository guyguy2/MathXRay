package com.happypuppy.mathx_ray.util

import android.content.ActivityNotFoundException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExternalLinkLauncherTest {

    @Test
    fun `rejects non-https schemes before launching`() {
        var launched = false
        var errors = 0
        for (unsafe in listOf("http://example.com", "javascript:alert(1)", "file:///etc/passwd", "intent://foo", "https://")) {
            assertFalse("Expected $unsafe to be rejected", ExternalLinkLauncher.isSafeHttpsUrl(unsafe))
            ExternalLinkLauncher.launchUrlSafely(
                url = unsafe,
                startBrowser = { launched = true },
                onError = { errors++ },
            )
        }
        assertFalse(launched)
        assertEquals(5, errors)
    }

    @Test
    fun `catches SecurityException and invokes onError`() {
        var errors = 0
        ExternalLinkLauncher.launchUrlSafely(
            url = "https://guyguy2.github.io/MathXRay/privacy.html",
            startBrowser = { throw SecurityException("Family Link blocked browser") },
            onError = { errors++ },
        )
        assertEquals(1, errors)
    }

    @Test
    fun `play store SecurityException falls back to https and handles fallback SecurityException`() {
        var webUrlAttempted: String? = null
        var errors = 0

        ExternalLinkLauncher.launchPlayStoreSafely(
            packageName = "com.happypuppy.mathx_ray",
            startMarket = { throw SecurityException("Market blocked") },
            startWebFallback = { url ->
                webUrlAttempted = url
                throw SecurityException("Browser blocked")
            },
            onError = { errors++ },
        )

        assertEquals(
            "https://play.google.com/store/apps/details?id=com.happypuppy.mathx_ray",
            webUrlAttempted,
        )
        assertEquals(1, errors)
    }

    @Test
    fun `play store ActivityNotFoundException falls back to https successfully`() {
        var webUrlAttempted: String? = null
        var errors = 0

        ExternalLinkLauncher.launchPlayStoreSafely(
            packageName = "com.happypuppy.mathx_ray",
            startMarket = { throw ActivityNotFoundException("No Play Store") },
            startWebFallback = { url -> webUrlAttempted = url },
            onError = { errors++ },
        )

        assertTrue(ExternalLinkLauncher.isSafeHttpsUrl(webUrlAttempted!!))
        assertEquals(0, errors)
    }
}
