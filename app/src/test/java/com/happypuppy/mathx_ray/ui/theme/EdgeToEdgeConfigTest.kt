package com.happypuppy.mathx_ray.ui.theme

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Guards edge-to-edge configuration so manifest IME resize, display-cutout insets,
 * and clean XML themes (free of deprecated API 35+ window attributes) do not regress.
 */
class EdgeToEdgeConfigTest {

    @Test fun `manifest enables adjustResize on MainActivity for Compose IME insets`() {
        val manifest = File("src/main/AndroidManifest.xml").readText()
        assertTrue(
            "MainActivity must declare android:windowSoftInputMode=\"adjustResize\"",
            """android:windowSoftInputMode="adjustResize"""" in manifest,
        )
    }

    @Test fun `app themes do not declare deprecated edge-to-edge window attributes`() {
        val forbidden = listOf(
            "android:statusBarColor",
            "android:navigationBarColor",
            "android:navigationBarDividerColor",
            "android:windowLayoutInDisplayCutoutMode",
            "android:windowOptOutEdgeToEdgeEnforcement",
            "android:windowTranslucentStatus",
            "android:windowTranslucentNavigation",
        )
        for (path in listOf("src/main/res/values/themes.xml", "src/main/res/values-night/themes.xml")) {
            val content = File(path).readText()
            for (attr in forbidden) {
                assertFalse("$path must not declare deprecated attribute $attr", attr in content)
            }
        }
    }

    @Test fun `root Scaffold unions displayCutout insets for landscape edge-to-edge`() {
        val appSource = File("../shared/src/commonMain/kotlin/com/happypuppy/mathx_ray/ui/MathXRayApp.kt").readText()
        assertTrue(
            "MathXRayApp root Scaffold must include WindowInsets.displayCutout",
            "WindowInsets.displayCutout" in appSource,
        )
    }
}
