package com.happypuppy.mathx_ray.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Accessibility checks for the app's static light and dark themes. */
class ThemeContrastTest {

    private val minTextRatio = 4.5

    private fun assertText(label: String, foreground: Color, background: Color) {
        val ratio = contrastRatio(foreground, background)
        assertTrue("$label contrast is %.2f:1, needs >= $minTextRatio:1".format(ratio), ratio >= minTextRatio)
    }

    private fun assertTextPairs(name: String, scheme: ColorScheme) {
        // Advance button and lesson header text.
        assertText("$name onPrimary on primary", scheme.onPrimary, scheme.primary)
        assertText("$name onSurfaceVariant on surfaceVariant", scheme.onSurfaceVariant, scheme.surfaceVariant)
        assertText("$name onSecondary on secondary", scheme.onSecondary, scheme.secondary)
        // Regroup step button label.
        assertText("$name onTertiary on tertiary", scheme.onTertiary, scheme.tertiary)
        // Lesson warning text and icon are drawn on the lesson Card (surfaceContainerLow).
        assertText("$name error on surface", scheme.error, scheme.surface)
        assertText("$name error on surfaceContainerLowest", scheme.error, scheme.surfaceContainerLowest)
        assertText("$name error on surfaceContainerLow", scheme.error, scheme.surfaceContainerLow)
        assertText("$name error on background", scheme.error, scheme.background)
        assertText("$name onError on error", scheme.onError, scheme.error)
        // Verify 5-tier tonal surface ramp readability.
        for ((tierName, tierColor) in listOf(
            "surfaceContainerLowest" to scheme.surfaceContainerLowest,
            "surfaceContainerLow" to scheme.surfaceContainerLow,
            "surfaceContainer" to scheme.surfaceContainer,
            "surfaceContainerHigh" to scheme.surfaceContainerHigh,
            "surfaceContainerHighest" to scheme.surfaceContainerHighest,
        )) {
            assertText("$name onSurface on $tierName", scheme.onSurface, tierColor)
            assertText("$name onSurfaceVariant on $tierName", scheme.onSurfaceVariant, tierColor)
        }
        assertText("$name onPrimaryContainer on primaryContainer", scheme.onPrimaryContainer, scheme.primaryContainer)
    }

    @Test fun `Finish header icon meets 3 to 1 in both schemes`() {
        for ((name, scheme) in listOf("light" to LightColorScheme, "dark" to DarkColorScheme)) {
            val ratio = contrastRatio(Emerald300, scheme.primary)
            assertTrue("$name Finish header icon contrast is %.2f:1, needs >= 3:1".format(ratio), ratio >= 3.0)
        }
    }

    @Test fun `proof shapes and the hundred cross meet 3 to 1 in both modes`() {
        val palettes = listOf(
            Triple("light", LightColorScheme, LightExtendedColors),
            Triple("dark", DarkColorScheme, DarkExtendedColors),
        )
        for ((mode, scheme, palette) in palettes) {
            val pieces = mapOf(
                "thousands" to palette.thousands,
                "hundreds" to palette.hundreds,
                "tens" to palette.tens,
                "borrowed tens" to palette.borrowedTens,
                "ones" to palette.ones,
                "borrowed ones" to palette.borrowedOnes,
            )
            for ((name, colors) in pieces) {
                for ((boardName, boardColor) in listOf(
                    "surfaceVariant" to scheme.surfaceVariant,
                    "surfaceContainer" to scheme.surfaceContainer,
                )) {
                    val ratio = maxOf(
                        contrastRatio(colors.fill, boardColor),
                        contrastRatio(colors.outline, boardColor),
                    )
                    assertTrue("$mode $name on $boardName contrast is %.2f:1".format(ratio), ratio >= 3.0)
                }
            }
            val crossRatio = contrastRatio(palette.pieceStrike, palette.hundreds.fill)
            assertTrue("$mode proof cross contrast is %.2f:1".format(crossRatio), crossRatio >= 3.0)
        }
    }

    @Test fun `proof place labels use at least 12sp`() {
        assertTrue(PlaceColumnLabel.fontSize >= 12.sp)
    }

    @Test fun `bundled typography uses Nunito and JetBrains Mono`() {
        assertEquals(NunitoFontFamily, Typography.headlineLarge.fontFamily)
        assertEquals(NunitoFontFamily, Typography.bodyLarge.fontFamily)
        assertEquals(NunitoFontFamily, Typography.labelSmall.fontFamily)
        assertEquals(NunitoFontFamily, PlaceColumnLabel.fontFamily)
        assertEquals(MathMonoFontFamily, BigDigit.fontFamily)
        assertEquals(MathMonoFontFamily, SmallLabel.fontFamily)
        assertEquals("tnum", BigDigit.fontFeatureSettings)
        assertEquals("tnum", SmallLabel.fontFeatureSettings)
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
