package com.happypuppy.mathx_ray.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.TextStyle
import androidx.compose.material3.Text
import com.happypuppy.mathx_ray.ui.theme.Red500
import kotlin.math.hypot

@Composable
fun StrikeThroughText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    strikeColor: Color = Red500,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(text = text, style = style, color = color)
        Canvas(modifier = Modifier.matchParentSize()) {
            val padX = size.width * 0.1f
            val padY = size.height * 0.1f
            val start = Offset(padX, size.height - padY)
            val end = Offset(size.width - padX, padY)
            val stroke = hypot(size.width, size.height) * 0.06f
            drawLine(
                color = strikeColor,
                start = start,
                end = end,
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }
    }
}
