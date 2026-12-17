package com.happypuppy.mathx_ray.ui.components

import kotlin.math.PI

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.happypuppy.mathx_ray.ui.theme.Gold400
import com.happypuppy.mathx_ray.ui.theme.LocalExtendedColors
import com.happypuppy.mathx_ray.ui.theme.LocalReducedMotion
import kotlin.math.sin

internal enum class XRayEffectStyle { None, Scan, Regroup, Carry }

/**
 * Hardware-accelerated Canvas overlay rendering an X-Ray scan beam sweep and
 * curved parabolic regroup/carry particle bursts across the proof board.
 * Completely skipped when [LocalReducedMotion] is enabled.
 */
@Composable
internal fun XRayEffectsOverlay(
    triggerKey: Any?,
    style: XRayEffectStyle,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = LocalReducedMotion.current
    if (reducedMotion || style == XRayEffectStyle.None) return

    val progress = remember { Animatable(1f) }
    val ext = LocalExtendedColors.current

    LaunchedEffect(triggerKey) {
        if (style == XRayEffectStyle.None) return@LaunchedEffect
        progress.snapTo(0f)
        val duration = if (style == XRayEffectStyle.Scan) 420 else 540
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = duration, easing = FastOutSlowInEasing),
        )
    }

    val p = progress.value
    if (p <= 0f || p >= 1f) return

    Canvas(modifier = modifier.semantics { hideFromAccessibility() }) {
        val w = size.width
        val h = size.height
        val beamWidth = 44.dp.toPx()
        val beamCenterX = -beamWidth / 2f + (w + beamWidth) * p
        val beamAlpha = (sin(p * PI).toFloat() * 0.34f).coerceIn(0f, 0.4f)
        val beamColor = ext.placeAccent.hundreds

        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    beamColor.copy(alpha = beamAlpha),
                    Color.White.copy(alpha = beamAlpha * 0.85f),
                    beamColor.copy(alpha = beamAlpha),
                    Color.Transparent,
                ),
                startX = beamCenterX - beamWidth,
                endX = beamCenterX + beamWidth,
            ),
            topLeft = Offset((beamCenterX - beamWidth).coerceAtLeast(0f), 0f),
            size = Size((beamWidth * 2f).coerceAtMost(w), h),
        )

        if (style == XRayEffectStyle.Regroup || style == XRayEffectStyle.Carry) {
            val isRegroup = style == XRayEffectStyle.Regroup
            val startX = if (isRegroup) w * 0.36f else w * 0.72f
            val endX = if (isRegroup) w * 0.74f else w * 0.34f
            val orbColor = if (isRegroup) ext.tens.fill else ext.ones.fill
            val fade = (1f - p).coerceIn(0f, 1f)

            for (i in 0 until 10) {
                val stagger = i * 0.03f
                val localP = ((p - stagger) / (1f - stagger)).coerceIn(0f, 1f)
                if (localP <= 0f) continue
                val arcLift = (0.16f + (i % 4) * 0.07f) * h
                val yBase = h * (0.35f + (i % 3) * 0.14f)
                val x = startX + (endX - startX) * localP
                val y = yBase - sin(localP * PI).toFloat() * arcLift
                val radius = (4.5f - (i % 2) * 1.1f).dp.toPx() * (0.6f + 0.4f * fade)

                drawCircle(
                    color = (if (i % 3 == 0) Gold400 else orbColor).copy(alpha = 0.85f * fade),
                    radius = radius,
                    center = Offset(x, y),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.55f * fade),
                    radius = radius * 0.42f,
                    center = Offset(x, y),
                )
            }
        }
    }
}
