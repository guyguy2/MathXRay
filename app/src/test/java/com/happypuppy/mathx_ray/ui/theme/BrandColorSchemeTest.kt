package com.happypuppy.mathx_ray.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.happypuppy.mathx_ray.domain.ColorPalette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pins every Material 3 role of [LightColorScheme] and [DarkColorScheme],
 * guards monotonic 5-tier tonal surface-container elevation across all palettes,
 * and validates bundled Nunito + JetBrains Mono typography metrics.
 */
class BrandColorSchemeTest {

    private fun pinnedRoles(s: ColorScheme): Map<String, Int> = mapOf(
        "primary" to s.primary.toArgb(),
        "onPrimary" to s.onPrimary.toArgb(),
        "primaryContainer" to s.primaryContainer.toArgb(),
        "onPrimaryContainer" to s.onPrimaryContainer.toArgb(),
        "secondary" to s.secondary.toArgb(),
        "onSecondary" to s.onSecondary.toArgb(),
        "tertiary" to s.tertiary.toArgb(),
        "onTertiary" to s.onTertiary.toArgb(),
        "background" to s.background.toArgb(),
        "onBackground" to s.onBackground.toArgb(),
        "surface" to s.surface.toArgb(),
        "onSurface" to s.onSurface.toArgb(),
        "surfaceVariant" to s.surfaceVariant.toArgb(),
        "onSurfaceVariant" to s.onSurfaceVariant.toArgb(),
        "surfaceContainerLowest" to s.surfaceContainerLowest.toArgb(),
        "surfaceContainerLow" to s.surfaceContainerLow.toArgb(),
        "surfaceContainer" to s.surfaceContainer.toArgb(),
        "surfaceContainerHigh" to s.surfaceContainerHigh.toArgb(),
        "surfaceContainerHighest" to s.surfaceContainerHighest.toArgb(),
        "outline" to s.outline.toArgb(),
        "outlineVariant" to s.outlineVariant.toArgb(),
        "error" to s.error.toArgb(),
        "onError" to s.onError.toArgb(),
    )

    private val expectedLight = mapOf(
        "primary" to 0xFF4F46E5.toInt(),
        "onPrimary" to 0xFFFFFFFF.toInt(),
        "primaryContainer" to 0xFFE0E7FF.toInt(),
        "onPrimaryContainer" to 0xFF4338CA.toInt(),
        "secondary" to 0xFF10B981.toInt(),
        "onSecondary" to 0xFF0F172A.toInt(),
        "tertiary" to 0xFFC2410C.toInt(),
        "onTertiary" to 0xFFFFFFFF.toInt(),
        "background" to 0xFFF8FAFC.toInt(),
        "onBackground" to 0xFF0F172A.toInt(),
        "surface" to 0xFFFFFFFF.toInt(),
        "onSurface" to 0xFF1E293B.toInt(),
        "surfaceVariant" to 0xFFF1F5F9.toInt(),
        "onSurfaceVariant" to 0xFF526075.toInt(),
        "surfaceContainerLowest" to 0xFFFFFFFF.toInt(),
        "surfaceContainerLow" to 0xFFF6F8FC.toInt(),
        "surfaceContainer" to 0xFFEEF2F8.toInt(),
        "surfaceContainerHigh" to 0xFFE6ECF5.toInt(),
        "surfaceContainerHighest" to 0xFFDCE4F0.toInt(),
        "outline" to 0xFFCBD5E1.toInt(),
        "outlineVariant" to 0xFFE2E8F0.toInt(),
        "error" to 0xFFC81E1E.toInt(),
        "onError" to 0xFFFFFFFF.toInt(),
    )

    private val expectedDark = mapOf(
        "primary" to 0xFF5F62ED.toInt(),
        "onPrimary" to 0xFFFFFFFF.toInt(),
        "primaryContainer" to 0xFF4338CA.toInt(),
        "onPrimaryContainer" to 0xFFE0E7FF.toInt(),
        "secondary" to 0xFF10B981.toInt(),
        "onSecondary" to 0xFF000000.toInt(),
        "tertiary" to 0xFFF97316.toInt(),
        "onTertiary" to 0xFF000000.toInt(),
        "background" to 0xFF0F172A.toInt(),
        "onBackground" to 0xFFF8FAFC.toInt(),
        "surface" to 0xFF1E293B.toInt(),
        "onSurface" to 0xFFF8FAFC.toInt(),
        "surfaceVariant" to 0xFF334155.toInt(),
        "onSurfaceVariant" to 0xFFCBD5E1.toInt(),
        "surfaceContainerLowest" to 0xFF0B1120.toInt(),
        "surfaceContainerLow" to 0xFF152033.toInt(),
        "surfaceContainer" to 0xFF1E293B.toInt(),
        "surfaceContainerHigh" to 0xFF273549.toInt(),
        "surfaceContainerHighest" to 0xFF334155.toInt(),
        "outline" to 0xFF475569.toInt(),
        "outlineVariant" to 0xFF334155.toInt(),
        "error" to 0xFFF87171.toInt(),
        "onError" to 0xFF000000.toInt(),
    )

    private fun assertScheme(expected: Map<String, Int>, actual: Map<String, Int>) {
        assertEquals(expected.keys, actual.keys)
        for ((role, argb) in expected) {
            assertEquals(
                "%s expected #%08X but was #%08X".format(role, argb, actual.getValue(role)),
                argb,
                actual.getValue(role),
            )
        }
    }

    @Test fun `light scheme keeps every brand role`() = assertScheme(expectedLight, pinnedRoles(LightColorScheme))

    @Test fun `dark scheme keeps every brand role`() = assertScheme(expectedDark, pinnedRoles(DarkColorScheme))

    @Test fun `surface containers step monotonically in luminance across all palettes`() {
        for (palette in ColorPalette.entries) {
            val light = colorSchemeFor(palette, darkTheme = false)
            val lightLadder = listOf(
                light.surfaceContainerLowest,
                light.surfaceContainerLow,
                light.surfaceContainer,
                light.surfaceContainerHigh,
                light.surfaceContainerHighest,
            ).map { it.luminance() }
            assertTrue(
                "$palette light surface containers must darken monotonically: $lightLadder",
                lightLadder.zipWithNext().all { (a, b) -> b < a },
            )

            val dark = colorSchemeFor(palette, darkTheme = true)
            val darkLadder = listOf(
                dark.surfaceContainerLowest,
                dark.surfaceContainerLow,
                dark.surfaceContainer,
                dark.surfaceContainerHigh,
                dark.surfaceContainerHighest,
            ).map { it.luminance() }
            assertTrue(
                "$palette dark surface containers must brighten monotonically: $darkLadder",
                darkLadder.zipWithNext().all { (a, b) -> b > a },
            )
        }
    }

    @Test fun `typography defines custom fonts, explicit line heights, tracking, and weights`() {
        val uiStyles = listOf(
            "displayLarge" to Typography.displayLarge,
            "displayMedium" to Typography.displayMedium,
            "displaySmall" to Typography.displaySmall,
            "headlineLarge" to Typography.headlineLarge,
            "headlineMedium" to Typography.headlineMedium,
            "headlineSmall" to Typography.headlineSmall,
            "titleLarge" to Typography.titleLarge,
            "titleMedium" to Typography.titleMedium,
            "titleSmall" to Typography.titleSmall,
            "bodyLarge" to Typography.bodyLarge,
            "bodyMedium" to Typography.bodyMedium,
            "bodySmall" to Typography.bodySmall,
            "labelLarge" to Typography.labelLarge,
            "labelMedium" to Typography.labelMedium,
            "labelSmall" to Typography.labelSmall,
        )
        uiStyles.forEach { (name, style) ->
            assertEquals("$name should use NunitoFontFamily", NunitoFontFamily, style.fontFamily)
            assertNotEquals("$name should not use FontFamily.Default", FontFamily.Default, style.fontFamily)
            assertEquals("$name must leave color unspecified", Color.Unspecified, style.color)
            assertTrue("$name must define lineHeight in sp", style.lineHeight.isSp)
            assertTrue("$name must define letterSpacing in sp", style.letterSpacing.isSp)
            assertTrue(
                "$name lineHeight (${style.lineHeight}) should be >= 1.15x fontSize (${style.fontSize})",
                style.lineHeight.value >= style.fontSize.value * 1.15f,
            )
            val weight = style.fontWeight?.weight ?: FontWeight.Normal.weight
            assertTrue("$name weight ($weight) should be >= 400", weight >= 400)
        }

        val mathStyles = listOf(
            "BigDigit" to BigDigit,
            "SmallLabel" to SmallLabel,
            "MathOperator" to MathOperator,
            "MathInput" to MathInput,
        )
        mathStyles.forEach { (name, style) ->
            assertEquals("$name should use MathMonoFontFamily", MathMonoFontFamily, style.fontFamily)
            assertEquals("$name must keep tabular numerals (tnum)", "tnum", style.fontFeatureSettings)
        }
    }
}
