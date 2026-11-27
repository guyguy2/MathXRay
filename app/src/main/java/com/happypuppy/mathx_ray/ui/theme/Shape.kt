package com.happypuppy.mathx_ray.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

internal val MathShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

internal object MathCardElevation {
    val Supporting = 1.dp
    val Numerical = 2.dp
    val Proof = 3.dp
    val Lesson = 4.dp
}
