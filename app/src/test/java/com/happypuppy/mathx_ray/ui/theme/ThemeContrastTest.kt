package com.happypuppy.mathx_ray.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * WCAG AA 4.5:1 for normal-size text on the static (non-dynamic) color schemes. With dynamic color
 * on, the roles come from the wallpaper palette and are the platform's responsibility.
 *
 * This is not a full-scheme audit. The 4.5:1 guard covers only the pairs in assertTextPairs:
 * onTertiary on tertiary, error on surface and background, and onError on error. Other known
 * failing pairs are pinned separately below so they cannot get worse.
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

    // Known failures, NOT covered by the 4.5:1 guard above. They are left for the owner to decide
    // (the colors are intentionally unchanged here). Each is pinned at its current ratio so it
    // cannot get worse. Once a pair is fixed, move it into assertTextPairs and delete its entry.
    //   dark onPrimary on primary: the main Advance button label
    //   light onSurfaceVariant on surfaceVariant: the lesson panel bottom box
    //   light onSecondary on secondary: no text is drawn on secondary today
    private fun assertNotWorse(label: String, foreground: Color, background: Color, current: Double) {
        val ratio = contrastRatio(foreground, background)
        assertTrue("$label dropped to %.2f:1, was about $current:1".format(ratio), ratio >= current - 0.005)
    }

    @Test fun `known failing pairs do not get worse`() {
        assertNotWorse("dark onPrimary on primary", DarkColorScheme.onPrimary, DarkColorScheme.primary, 4.47)
        assertNotWorse(
            "light onSurfaceVariant on surfaceVariant",
            LightColorScheme.onSurfaceVariant,
            LightColorScheme.surfaceVariant,
            4.34,
        )
        assertNotWorse("light onSecondary on secondary", LightColorScheme.onSecondary, LightColorScheme.secondary, 2.54)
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
