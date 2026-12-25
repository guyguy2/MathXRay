package com.happypuppy.mathx_ray.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Fast JVM unit guards enforcing the HappyPuppyApps Typography Standard:
 * - Complete 15/15 M3 slot coverage with expected bundled font families (no silent Roboto fallback)
 * - Unspecified colors so M3 LocalContentColor works across surfaces, palettes, and themes
 * - Minimum 12.sp floor across all 15 M3 slots and custom MathTypography slots
 * - Safe line-height ratios (>= 1.12x display/headline/titleLarge, >= 1.20x body/label/titleMedium/Small)
 * - Dark-mode readable weights (>= 400) across all slots
 * - Kid-readable primary lesson instruction sizing (>= 15.sp / 21.sp, non-italic)
 * - Tabular numerals (tnum) on monospace math digit slots
 */
class TypographyGuardTest {

    private val nunitoFontFamily: FontFamily = FontFamily.SansSerif
    private val mathMonoFontFamily: FontFamily = FontFamily.Monospace
    private val typography = buildTypography(nunitoFontFamily)
    private val mathTypography = buildMathTypography(nunitoFontFamily, mathMonoFontFamily, typography)

    private val displaySlots: List<Pair<String, TextStyle>> = listOf(
        "displayLarge" to typography.displayLarge,
        "displayMedium" to typography.displayMedium,
        "displaySmall" to typography.displaySmall,
        "headlineLarge" to typography.headlineLarge,
        "headlineMedium" to typography.headlineMedium,
        "headlineSmall" to typography.headlineSmall,
        "titleLarge" to typography.titleLarge,
    )

    private val bodyAndLabelSlots: List<Pair<String, TextStyle>> = listOf(
        "titleMedium" to typography.titleMedium,
        "titleSmall" to typography.titleSmall,
        "bodyLarge" to typography.bodyLarge,
        "bodyMedium" to typography.bodyMedium,
        "bodySmall" to typography.bodySmall,
        "labelLarge" to typography.labelLarge,
        "labelMedium" to typography.labelMedium,
        "labelSmall" to typography.labelSmall,
    )

    private val allSlots: List<Pair<String, TextStyle>> = displaySlots + bodyAndLabelSlots

    private val mathSlots: List<Pair<String, TextStyle>> = listOf(
        "bigDigit" to mathTypography.bigDigit,
        "smallLabel" to mathTypography.smallLabel,
        "mathOperator" to mathTypography.mathOperator,
        "mathInput" to mathTypography.mathInput,
        "placeColumnLabel" to mathTypography.placeColumnLabel,
        "lessonTitle" to mathTypography.lessonTitle,
        "lessonInstruction" to mathTypography.lessonInstruction,
        "lessonWarning" to mathTypography.lessonWarning,
        "lessonAdvance" to mathTypography.lessonAdvance,
        "practiceRangeCaption" to mathTypography.practiceRangeCaption,
    )

    @Test
    fun all15Slots_useExpectedBundledFontFamilies() {
        assertEquals("Must verify all 15 Material 3 typography slots", 15, allSlots.size)
        allSlots.forEach { (name, style) ->
            assertEquals("$name should use expected Nunito FontFamily", nunitoFontFamily, style.fontFamily)
            assertNotEquals("$name must not silently fall back to FontFamily.Default", FontFamily.Default, style.fontFamily)
        }
    }

    @Test
    fun all15Slots_doNotHardcodeColor() {
        (allSlots + mathSlots).forEach { (name, style) ->
            assertEquals(
                "$name must leave color as Color.Unspecified so LocalContentColor works",
                Color.Unspecified,
                style.color,
            )
        }
    }

    @Test
    fun all15Slots_meetMinimum12SpFloorAndSafeLineHeightRatios() {
        displaySlots.forEach { (name, style) ->
            assertTrue("$name must define explicit sp fontSize", style.fontSize.isSp)
            assertTrue("$name must define explicit sp lineHeight", style.lineHeight.isSp)
            assertTrue(
                "$name fontSize (${style.fontSize}) must be >= 12.sp",
                style.fontSize.value >= 12f,
            )
            assertTrue(
                "$name lineHeight (${style.lineHeight}) should be >= 1.12x fontSize (${style.fontSize})",
                style.lineHeight.value >= style.fontSize.value * 1.12f,
            )
        }
        bodyAndLabelSlots.forEach { (name, style) ->
            assertTrue("$name must define explicit sp fontSize", style.fontSize.isSp)
            assertTrue("$name must define explicit sp lineHeight", style.lineHeight.isSp)
            assertTrue(
                "$name fontSize (${style.fontSize}) must be >= 12.sp",
                style.fontSize.value >= 12f,
            )
            assertTrue(
                "$name lineHeight (${style.lineHeight}) should be >= 1.20x fontSize (${style.fontSize})",
                style.lineHeight.value >= style.fontSize.value * 1.20f,
            )
        }
    }

    @Test
    fun all15Slots_useDarkModeReadableFontWeights() {
        (allSlots + mathSlots).forEach { (name, style) ->
            val weight = style.fontWeight?.weight
            assertNotNull("$name must define an explicit FontWeight", weight)
            assertTrue(
                "$name weight ($weight) must be >= 400 to prevent dark-mode legibility loss",
                weight!! >= FontWeight.Normal.weight,
            )
        }
    }

    @Test
    fun mathTypography_meetsKidReadabilityFloorsAndTabularNumerals() {
        mathSlots.forEach { (name, style) ->
            assertTrue("$name must define explicit sp fontSize", style.fontSize.isSp)
            assertTrue("$name must define explicit sp lineHeight", style.lineHeight.isSp)
            assertTrue(
                "$name fontSize (${style.fontSize}) must be >= 12.sp",
                style.fontSize.value >= 12f,
            )
            assertTrue(
                "$name lineHeight (${style.lineHeight}) should be >= 1.20x fontSize (${style.fontSize})",
                style.lineHeight.value >= style.fontSize.value * 1.20f,
            )
        }

        val instruction = mathTypography.lessonInstruction
        assertTrue(
            "lessonInstruction fontSize (${instruction.fontSize}) must be >= 15.sp for early-reader legibility",
            instruction.fontSize.value >= 15f,
        )
        assertTrue(
            "lessonInstruction lineHeight (${instruction.lineHeight}) must be >= 21.sp",
            instruction.lineHeight.value >= 21f,
        )
        assertNotEquals(
            "lessonInstruction must be non-italic for early-reader legibility",
            FontStyle.Italic,
            instruction.fontStyle,
        )

        val numericMathSlots = listOf(
            "bigDigit" to mathTypography.bigDigit,
            "smallLabel" to mathTypography.smallLabel,
            "mathOperator" to mathTypography.mathOperator,
            "mathInput" to mathTypography.mathInput,
        )
        numericMathSlots.forEach { (name, style) ->
            assertEquals("$name should use monospace font family", mathMonoFontFamily, style.fontFamily)
            assertEquals("$name must set tabular numerals (tnum)", "tnum", style.fontFeatureSettings)
        }
    }

    @Test
    fun bundledOflFontResources_existOffline() {
        val fontDir = File("../shared/src/commonMain/composeResources/font")
        assertTrue("nunito_variable.ttf missing", File(fontDir, "nunito_variable.ttf").isFile)
        assertTrue("nunito_italic_variable.ttf missing", File(fontDir, "nunito_italic_variable.ttf").isFile)
        assertTrue("jetbrains_mono_variable.ttf missing", File(fontDir, "jetbrains_mono_variable.ttf").isFile)
    }
}
