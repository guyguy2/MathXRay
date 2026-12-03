package com.happypuppy.mathx_ray.ui.theme

import androidx.compose.ui.graphics.toArgb
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Verifies that `values/colors.xml` and `values-night/colors.xml` splash backgrounds
 * stay in exact hex parity with [LightColorScheme.background] and [DarkColorScheme.background],
 * and that `Theme.MathXRay.Starting` + `ic_splash.xml` are wired in the manifest.
 */
class SplashParityTest {

    private val colorRegex = Regex("""<color\s+name="splash_background">(#([0-9A-Fa-f]{6}|[0-9A-Fa-f]{8}))</color>""")

    private fun parseSplashColor(relativePath: String): Int {
        val file = File(relativePath)
        assertTrue("Missing $relativePath", file.isFile)
        val match = colorRegex.find(file.readText())
        assertTrue("splash_background missing in $relativePath", match != null)
        val hex = match!!.groupValues[2]
        val argbHex = if (hex.length == 6) "FF$hex" else hex
        return argbHex.toLong(16).toInt()
    }

    @Test fun `light splash background matches LightColorScheme background`() {
        assertEquals(LightColorScheme.background.toArgb(), parseSplashColor("src/main/res/values/colors.xml"))
    }

    @Test fun `dark splash background matches DarkColorScheme background`() {
        assertEquals(DarkColorScheme.background.toArgb(), parseSplashColor("src/main/res/values-night/colors.xml"))
    }

    @Test fun `splash drawable, starting theme, and manifest wiring exist`() {
        assertTrue("ic_splash.xml missing", File("src/main/res/drawable/ic_splash.xml").isFile)
        val themes = File("src/main/res/values/themes.xml").readText()
        assertTrue("Theme.MathXRay.Starting missing", "Theme.MathXRay.Starting" in themes)
        assertTrue("windowSplashScreenAnimatedIcon missing", "@drawable/ic_splash" in themes)
        assertTrue(
            "android:windowSplashScreenBrandingImage missing",
            "android:windowSplashScreenBrandingImage" in themes && "@drawable/splash_branding_happy_puppy" in themes
        )
        assertTrue("postSplashScreenTheme missing", "@style/Theme.MathXRay" in themes)

        val lightBranding = File("src/main/res/drawable-xxxhdpi/splash_branding_happy_puppy.webp")
        val darkBranding = File("src/main/res/drawable-night-xxxhdpi/splash_branding_happy_puppy.webp")
        assertTrue("light splash branding WebP missing or empty", lightBranding.isFile && lightBranding.length() > 0L)
        assertTrue("dark splash branding WebP missing or empty", darkBranding.isFile && darkBranding.length() > 0L)

        val manifest = File("src/main/AndroidManifest.xml").readText()
        assertTrue("MainActivity must use Theme.MathXRay.Starting", "@style/Theme.MathXRay.Starting" in manifest)
    }
}
