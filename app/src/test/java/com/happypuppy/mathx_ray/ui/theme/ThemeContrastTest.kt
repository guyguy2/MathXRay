package com.happypuppy.mathx_ray.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * WCAG AA 4.5:1 for normal-size text on the static (non-dynamic) color schemes. With dynamic color
 * on, the roles come from the wallpaper palette and are the platform's responsibility.
 */
class ThemeContrastTest {

    private val minTextRatio = 4.5

    private fun assertText(label: String, foreground: Color, background: Color) {
        val ratio = contrastRatio(foreground, background)
        assertTrue("$label contrast is %.2f:1, needs >= $minTextRatio:1".format(ratio), ratio >= minTextRatio)
    }

    private fun assertTextPairs(name: String, scheme: ColorScheme) {
        // Regroup step button label.
        assertText("$name onTertiary on tertiary", scheme.onTertiary, scheme.tertiary)
        // Lesson warning text and icon are drawn on the lesson Card (surface).
        assertText("$name error on surface", scheme.error, scheme.surface)
        assertText("$name error on background", scheme.error, scheme.background)
        assertText("$name onError on error", scheme.onError, scheme.error)
    }

    @Test fun `light scheme text pairs meet 4_5 to 1`() = assertTextPairs("light", LightColorScheme)

    @Test fun `dark scheme text pairs meet 4_5 to 1`() = assertTextPairs("dark", DarkColorScheme)

    @Test fun `contrast helper matches known WCAG values`() {
        assertEquals(21.0, contrastRatio(Color.Black, Color.White), 0.001)
        assertEquals(1.0, contrastRatio(Color.White, Color.White), 0.001)
        assertEquals(contrastRatio(Color.Black, Color.White), contrastRatio(Color.White, Color.Black), 0.0)
        // #767676 on white is the well-known lightest gray that passes AA (4.54:1).
        assertEquals(4.54, contrastRatio(Color(0xFF767676), Color.White), 0.01)
    }
}
