package com.happypuppy.mathx_ray.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.happypuppy.mathx_ray.ui.theme.Blue400
import com.happypuppy.mathx_ray.ui.theme.Emerald500
import com.happypuppy.mathx_ray.ui.theme.Gold400
import com.happypuppy.mathx_ray.ui.theme.Indigo500
import com.happypuppy.mathx_ray.ui.theme.LocalReducedMotion
import com.happypuppy.mathx_ray.ui.theme.Orange500
import com.happypuppy.mathx_ray.ui.theme.Pink400
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiPiece(
    val originXFraction: Float,
    val angleRad: Float,
    val speedFactor: Float,
    val spinDeg: Float,
    val sizeDp: Float,
    val isCircle: Boolean,
    val color: Color,
)

private val confettiPalette = listOf(
    Indigo500,
    Emerald500,
    Orange500,
    Gold400,
    Blue400,
    Pink400,
)

private val deterministicConfetti: List<ConfettiPiece> = run {
    val rng = Random(42_100)
    List(28) { i ->
        val spreadAngle = (-PI * 0.88 + (PI * 0.76) * rng.nextDouble()).toFloat()
        ConfettiPiece(
            originXFraction = 0.15f + rng.nextFloat() * 0.70f,
            angleRad = spreadAngle,
            speedFactor = 0.55f + rng.nextFloat() * 0.75f,
            spinDeg = (if (i % 2 == 0) 1f else -1f) * (180f + rng.nextFloat() * 260f),
            sizeDp = 5f + rng.nextFloat() * 4f,
            isCircle = i % 3 == 0,
            color = confettiPalette[i % confettiPalette.size],
        )
    }
}

/**
 * Lightweight Canvas celebration confetti overlay triggered when reaching the Finish step.
 * Completely skipped when [LocalReducedMotion] is enabled.
 */
@Composable
internal fun FinishConfetti(
    active: Boolean,
    burstKey: Int,
    modifier: Modifier = Modifier,
) {
    val reducedMotion = LocalReducedMotion.current
    if (!active || reducedMotion) return

    val progress = remember { Animatable(0f) }
    LaunchedEffect(burstKey) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1150, easing = LinearEasing),
        )
    }

    val p = progress.value
    if (p <= 0f || p >= 1f) return

    Canvas(modifier = modifier.semantics { hideFromAccessibility() }) {
        val w = size.width
        val h = size.height
        val alpha = ((1f - p) / 0.35f).coerceIn(0f, 1f)
        val gravity = h * 1.15f

        for (piece in deterministicConfetti) {
            val speed = w * 0.48f * piece.speedFactor
            val startX = w * piece.originXFraction
            val startY = h * 0.28f
            val vx = cos(piece.angleRad) * speed
            val vy = sin(piece.angleRad) * speed * 0.95f
            val x = startX + vx * p
            val y = startY + vy * p + 0.5f * gravity * p * p
            if (y < -20f || y > h + 20f || x < -20f || x > w + 20f) continue

            val piecePx = piece.sizeDp.dp.toPx()
            val color = piece.color.copy(alpha = alpha)
            if (piece.isCircle) {
                drawCircle(color = color, radius = piecePx * 0.5f, center = Offset(x, y))
            } else {
                rotate(degrees = piece.spinDeg * p, pivot = Offset(x, y)) {
                    drawRect(
                        color = color,
                        topLeft = Offset(x - piecePx * 0.6f, y - piecePx * 0.32f),
                        size = Size(piecePx * 1.2f, piecePx * 0.64f),
                    )
                }
            }
        }
    }
}
