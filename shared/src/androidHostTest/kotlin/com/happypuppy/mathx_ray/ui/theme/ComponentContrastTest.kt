package com.happypuppy.mathx_ray.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import com.happypuppy.mathx_ray.domain.ColorPalette
import com.happypuppy.mathx_ray.domain.MathPlace
import com.happypuppy.mathx_ray.domain.MathSticker
import com.happypuppy.mathx_ray.domain.SpotlightLevel
import com.happypuppy.mathx_ray.ui.components.accentColor
import com.happypuppy.mathx_ray.ui.components.spotlightFillAlpha
import com.happypuppy.mathx_ray.ui.components.stepCountPillColors
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

/** WCAG contrast guards for internal component tokens across all 4 palettes in Light and Dark modes. */
class ComponentContrastTest {

    private fun relativeLuminance(color: Color): Double {
        fun channel(value: Float): Double {
            val v = value.toDouble()
            return if (v <= 0.04045) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(color.red) + 0.7152 * channel(color.green) + 0.0722 * channel(color.blue)
    }

    private fun contrastRatio(a: Color, b: Color): Double {
        val la = relativeLuminance(a)
        val lb = relativeLuminance(b)
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    @Test
    fun `step count pill meets 4_5 to 1 across all palettes in light and dark`() {
        for (palette in ColorPalette.entries) {
            for (dark in listOf(false, true)) {
                val mode = "${palette.name}-${if (dark) "dark" else "light"}"
                val scheme = colorSchemeFor(palette, dark)
                val (fg, bg) = stepCountPillColors(scheme)
                val ratio = contrastRatio(fg, bg)
                assertTrue("$mode step-count pill contrast is %.2f:1, needs >= 4.5:1".format(ratio), ratio >= 4.5)
            }
        }
    }

    @Test
    fun `sticker emblems meet 3 to 1 non-text contrast across all palettes in light and dark`() {
        for (palette in ColorPalette.entries) {
            for (dark in listOf(false, true)) {
                val mode = "${palette.name}-${if (dark) "dark" else "light"}"
                val cardBg = colorSchemeFor(palette, dark).surfaceContainerLow
                for (sticker in MathSticker.entries) {
                    val accent = sticker.accentColor(darkTheme = dark)
                    val cardRatio = contrastRatio(accent, cardBg)
                    assertTrue(
                        "$mode ${sticker.name} on surfaceContainerLow is %.2f:1, needs >= 3.0:1".format(cardRatio),
                        cardRatio >= 3.0,
                    )
                    val discBg = accent.copy(alpha = 0.22f).compositeOver(cardBg)
                    val discRatio = contrastRatio(accent, discBg)
                    assertTrue(
                        "$mode ${sticker.name} on tinted emblem disc is %.2f:1, needs >= 3.0:1".format(discRatio),
                        discRatio >= 3.0,
                    )
                }
            }
        }
    }

    @Test
    fun `numerical spotlight fill preserves 4_5 to 1 for place accents and carry error text`() {
        for (palette in ColorPalette.entries) {
            for (dark in listOf(false, true)) {
                val mode = "${palette.name}-${if (dark) "dark" else "light"}"
                val scheme = colorSchemeFor(palette, dark)
                val ext = extendedColorsFor(palette, dark)
                val fillAlpha = spotlightFillAlpha(SpotlightLevel.Primary, darkTheme = dark)
                for (place in MathPlace.entries) {
                    val accent = ext.placeAccent.forPlace(place)
                    val compositedBg = accent.copy(alpha = fillAlpha).compositeOver(scheme.surfaceContainerLowest)
                    val accentRatio = contrastRatio(accent, compositedBg)
                    assertTrue(
                        "$mode $place label on primary spotlight is %.2f:1, needs >= 4.5:1".format(accentRatio),
                        accentRatio >= 4.5,
                    )
                    val errorRatio = contrastRatio(scheme.error, compositedBg)
                    assertTrue(
                        "$mode $place error carry on primary spotlight is %.2f:1, needs >= 4.5:1".format(errorRatio),
                        errorRatio >= 4.5,
                    )
                }
            }
        }
    }
}
