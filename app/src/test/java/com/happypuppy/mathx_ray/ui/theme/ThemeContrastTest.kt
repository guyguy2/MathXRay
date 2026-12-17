package com.happypuppy.mathx_ray.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import com.happypuppy.mathx_ray.domain.ColorPalette
import com.happypuppy.mathx_ray.domain.MathPlace
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Accessibility checks across all selectable ColorPalettes in both Light and Dark modes. */
class ThemeContrastTest {

    private val minTextRatio = 4.5

    private fun assertText(label: String, foreground: Color, background: Color) {
        val ratio = contrastRatio(foreground, background)
        assertTrue("$label contrast is %.2f:1, needs >= $minTextRatio:1".format(ratio), ratio >= minTextRatio)
    }

    private fun assertTextPairs(name: String, scheme: ColorScheme, ext: ExtendedColors) {
        assertText("$name onPrimary on primary", scheme.onPrimary, scheme.primary)
        assertText("$name onSurfaceVariant on surfaceVariant", scheme.onSurfaceVariant, scheme.surfaceVariant)
        assertText("$name onSecondary on secondary", scheme.onSecondary, scheme.secondary)
        assertText("$name onTertiary on tertiary", scheme.onTertiary, scheme.tertiary)
        assertText("$name onPrimaryContainer on primaryContainer", scheme.onPrimaryContainer, scheme.primaryContainer)
        assertText("$name onSecondaryContainer on secondaryContainer", scheme.onSecondaryContainer, scheme.secondaryContainer)
        assertText("$name error on surface", scheme.error, scheme.surface)
        assertText("$name error on surfaceContainerLowest", scheme.error, scheme.surfaceContainerLowest)
        assertText("$name error on surfaceContainerLow", scheme.error, scheme.surfaceContainerLow)
        assertText("$name error on background", scheme.error, scheme.background)
        assertText("$name onError on error", scheme.onError, scheme.error)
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
        for (place in MathPlace.entries) {
            val accent = ext.placeAccent.forPlace(place)
            assertText("$name placeAccent($place) on surfaceContainerLowest", accent, scheme.surfaceContainerLowest)
            assertText("$name placeAccent($place) on surfaceContainer", accent, scheme.surfaceContainer)
        }
    }

    @Test fun `Finish header icon meets 3 to 1 in both schemes`() {
        for ((name, scheme) in listOf("light" to LightColorScheme, "dark" to DarkColorScheme)) {
            val ratio = contrastRatio(Emerald300, scheme.primary)
            assertTrue("$name Finish header icon contrast is %.2f:1, needs >= 3:1".format(ratio), ratio >= 3.0)
        }
    }

    @Test fun `proof shapes and the hundred cross meet 3 to 1 across all palettes`() {
        for (palette in ColorPalette.entries) {
            for (dark in listOf(false, true)) {
                val mode = "${palette.name}-${if (dark) "dark" else "light"}"
                val scheme = colorSchemeFor(palette, dark)
                val ext = extendedColorsFor(palette, dark)
                val pieces = mapOf(
                    "thousands" to ext.thousands,
                    "hundreds" to ext.hundreds,
                    "tens" to ext.tens,
                    "borrowed tens" to ext.borrowedTens,
                    "ones" to ext.ones,
                    "borrowed ones" to ext.borrowedOnes,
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
                val crossRatio = contrastRatio(ext.pieceStrike, ext.hundreds.fill)
                assertTrue("$mode proof cross contrast is %.2f:1".format(crossRatio), crossRatio >= 3.0)
            }
        }
    }

    @Test fun `proof place labels use at least 12sp`() {
        val mathType = buildMathTypography(
            androidx.compose.ui.text.font.FontFamily.SansSerif,
            androidx.compose.ui.text.font.FontFamily.Monospace,
        )
        assertTrue(mathType.placeColumnLabel.fontSize >= 12.sp)
    }

    @Test fun `bundled typography uses Nunito and JetBrains Mono`() {
        val nunito = androidx.compose.ui.text.font.FontFamily.SansSerif
        val mono = androidx.compose.ui.text.font.FontFamily.Monospace
        val typography = buildTypography(nunito)
        val mathType = buildMathTypography(nunito, mono, typography)
        assertEquals(nunito, typography.headlineLarge.fontFamily)
        assertEquals(nunito, typography.bodyLarge.fontFamily)
        assertEquals(nunito, typography.labelSmall.fontFamily)
        assertEquals(nunito, mathType.placeColumnLabel.fontFamily)
        assertEquals(mono, mathType.bigDigit.fontFamily)
        assertEquals(mono, mathType.smallLabel.fontFamily)
        assertEquals("tnum", mathType.bigDigit.fontFeatureSettings)
        assertEquals("tnum", mathType.smallLabel.fontFeatureSettings)
    }

    @Test fun `all palette light and dark text pairs meet 4_5 to 1`() {
        for (palette in ColorPalette.entries) {
            for (dark in listOf(false, true)) {
                val mode = "${palette.name}-${if (dark) "dark" else "light"}"
                assertTextPairs(mode, colorSchemeFor(palette, dark), extendedColorsFor(palette, dark))
            }
        }
    }

    @Test fun `contrast helper matches known WCAG values`() {
        assertEquals(21.0, contrastRatio(Color.Black, Color.White), 0.001)
        assertEquals(1.0, contrastRatio(Color.White, Color.White), 0.001)
        assertEquals(contrastRatio(Color.Black, Color.White), contrastRatio(Color.White, Color.Black), 0.0)
        // #767676 on white is the well-known lightest gray that passes AA (4.54:1).
        assertEquals(4.54, contrastRatio(Color(0xFF767676), Color.White), 0.01)
    }
}
