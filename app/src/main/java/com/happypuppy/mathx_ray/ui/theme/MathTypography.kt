package com.happypuppy.mathx_ray.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp

val BigDigit = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.Black,
    fontSize = 36.sp,
    lineHeight = 42.sp,
    fontFeatureSettings = "tnum",
    textAlign = TextAlign.Center,
)

val SmallLabel = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.Bold,
    fontSize = 14.sp,
    lineHeight = 18.sp,
    fontFeatureSettings = "tnum",
    textAlign = TextAlign.Center,
)

internal val MathOperator = BigDigit.copy(fontSize = 28.sp, lineHeight = 34.sp)

internal val MathInput = BigDigit.copy(fontSize = 22.sp, lineHeight = 28.sp)

val PlaceColumnLabel = TextStyle(
    fontSize = 12.sp,
    lineHeight = 16.sp,
    fontWeight = FontWeight.Bold,
    textAlign = TextAlign.Center,
    letterSpacing = 0.3.sp,
)
