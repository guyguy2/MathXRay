package com.happypuppy.mathx_ray.ui.components

import com.happypuppy.mathx_ray.resources.Res
import com.happypuppy.mathx_ray.resources.a11y_crossed_out_digit

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import com.happypuppy.mathx_ray.ui.theme.LocalExtendedColors
import com.happypuppy.mathx_ray.ui.theme.LocalReducedMotion
import kotlin.math.hypot

@Composable
fun StrikeThroughText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    strikeColor: Color = LocalExtendedColors.current.digitStrike,
) {
    val description = stringResource(Res.string.a11y_crossed_out_digit, text)
    val reducedMotion = LocalReducedMotion.current
    val progress = remember { Animatable(if (reducedMotion) 1f else 0f) }
    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            progress.snapTo(1f)
        } else {
            progress.animateTo(1f, animationSpec = tween(durationMillis = 200))
        }
    }
    Box(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, style = style, color = color)
        Canvas(modifier = Modifier.matchParentSize()) {
            val p = progress.value
            if (p <= 0f) return@Canvas
            val padX = size.width * 0.1f
            val padY = size.height * 0.1f
            val start = Offset(padX, size.height - padY)
            val targetEnd = Offset(size.width - padX, padY)
            val end = Offset(
                start.x + (targetEnd.x - start.x) * p,
                start.y + (targetEnd.y - start.y) * p,
            )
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
