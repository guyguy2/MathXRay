package com.happypuppy.mathx_ray.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp

@Immutable
data class MathTypography(
    val bigDigit: TextStyle,
    val smallLabel: TextStyle,
    val mathOperator: TextStyle,
    val mathInput: TextStyle,
    val placeColumnLabel: TextStyle,
    val lessonTitle: TextStyle,
    val lessonInstruction: TextStyle,
    val lessonWarning: TextStyle,
    val lessonAdvance: TextStyle,
    val practiceRangeCaption: TextStyle,
)

fun buildMathTypography(
    nunitoFontFamily: FontFamily,
    mathMonoFontFamily: FontFamily,
    typography: Typography = buildTypography(nunitoFontFamily),
): MathTypography {
    val bigDigit = TextStyle(
        fontFamily = mathMonoFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        fontFeatureSettings = "tnum",
        textAlign = TextAlign.Center,
    )
    val smallLabel = TextStyle(
        fontFamily = mathMonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        fontFeatureSettings = "tnum",
        textAlign = TextAlign.Center,
    )
    return MathTypography(
        bigDigit = bigDigit,
        smallLabel = smallLabel,
        mathOperator = bigDigit.copy(fontSize = 28.sp, lineHeight = 34.sp),
        mathInput = bigDigit.copy(fontSize = 22.sp, lineHeight = 28.sp),
        placeColumnLabel = TextStyle(
            fontFamily = nunitoFontFamily,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            letterSpacing = 0.25.sp,
        ),
        lessonTitle = typography.titleSmall.copy(
            fontSize = 14.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.ExtraBold,
        ),
        lessonInstruction = typography.bodySmall.copy(
            fontSize = 13.5.sp,
            lineHeight = 19.sp,
            fontStyle = FontStyle.Italic,
        ),
        lessonWarning = typography.labelMedium.copy(
            fontWeight = FontWeight.Black,
            letterSpacing = 0.4.sp,
        ),
        lessonAdvance = typography.titleSmall.copy(
            fontWeight = FontWeight.ExtraBold,
        ),
        practiceRangeCaption = typography.labelMedium,
    )
}

internal val LocalMathTypography = staticCompositionLocalOf {
    buildMathTypography(FontFamily.SansSerif, FontFamily.Monospace)
}

val BigDigit: TextStyle
    @Composable @ReadOnlyComposable get() = LocalMathTypography.current.bigDigit

val SmallLabel: TextStyle
    @Composable @ReadOnlyComposable get() = LocalMathTypography.current.smallLabel

internal val MathOperator: TextStyle
    @Composable @ReadOnlyComposable get() = LocalMathTypography.current.mathOperator

internal val MathInput: TextStyle
    @Composable @ReadOnlyComposable get() = LocalMathTypography.current.mathInput

val PlaceColumnLabel: TextStyle
    @Composable @ReadOnlyComposable get() = LocalMathTypography.current.placeColumnLabel
