package com.happypuppy.mathx_ray.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.happypuppy.mathx_ray.domain.StepKind
import com.happypuppy.mathx_ray.ui.theme.Emerald300
import com.happypuppy.mathx_ray.ui.theme.Gold400
import com.happypuppy.mathx_ray.ui.theme.Indigo700
import com.happypuppy.mathx_ray.ui.theme.LocalReducedMotion
import com.happypuppy.mathx_ray.ui.theme.Orange500

internal enum class BuddyMood { Curious, Thinking, Surprised, Encouraging, Proud }

internal fun buddyMoodFor(kind: StepKind, showWarning: Boolean, isHint: Boolean = false): BuddyMood = when {
    isHint -> BuddyMood.Encouraging
    showWarning -> BuddyMood.Surprised
    kind == StepKind.Finish -> BuddyMood.Proud
    kind == StepKind.Regroup -> BuddyMood.Thinking
    else -> BuddyMood.Curious
}

/**
 * Expressive `+ / -` Buddy mascot badge matching the app's launcher icon.
 * Reacts to the lesson step mood with spring motion gated by [LocalReducedMotion].
 */
@Composable
internal fun BuddyBadge(
    mood: BuddyMood,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
) {
    val reducedMotion = LocalReducedMotion.current
    val popScale = remember { Animatable(1f) }
    val tiltDeg = remember { Animatable(0f) }

    LaunchedEffect(mood, reducedMotion) {
        if (reducedMotion) {
            popScale.snapTo(1f)
            tiltDeg.snapTo(0f)
            return@LaunchedEffect
        }
        when (mood) {
            BuddyMood.Surprised -> {
                popScale.snapTo(1.22f)
                popScale.animateTo(
                    1f,
                    spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                )
                tiltDeg.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
            }
            BuddyMood.Proud -> {
                popScale.snapTo(1.28f)
                popScale.animateTo(
                    1f,
                    spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
                )
                tiltDeg.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
            }
            BuddyMood.Thinking -> {
                tiltDeg.animateTo(
                    -7f,
                    spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                )
            }
            BuddyMood.Encouraging -> {
                tiltDeg.animateTo(
                    6f,
                    spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                )
            }
            BuddyMood.Curious -> {
                tiltDeg.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
            }
        }
    }

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = popScale.value
                scaleY = popScale.value
                rotationZ = tiltDeg.value
            }
            .semantics { hideFromAccessibility() },
    ) {
        val w = this.size.width
        val h = this.size.height
        val corner = CornerRadius(w * 0.28f, h * 0.28f)
        val borderStroke = w * 0.06f
        val inset = borderStroke / 2f

        drawRoundRect(
            color = Indigo700,
            topLeft = Offset(inset, inset),
            size = Size(w - borderStroke, h - borderStroke),
            cornerRadius = corner,
        )
        drawRoundRect(
            color = when (mood) {
                BuddyMood.Proud -> Emerald300
                BuddyMood.Encouraging -> Gold400
                else -> Color.White
            },
            topLeft = Offset(inset, inset),
            size = Size(w - borderStroke, h - borderStroke),
            cornerRadius = corner,
            style = Stroke(width = borderStroke),
        )

        val eyeY = if (mood == BuddyMood.Surprised) h * 0.39f else h * 0.42f
        val eyeStroke = w * 0.095f
        val eyeHalf = w * 0.105f

        val leftX = w * 0.34f
        drawLine(
            color = Gold400,
            start = Offset(leftX - eyeHalf, eyeY),
            end = Offset(leftX + eyeHalf, eyeY),
            strokeWidth = eyeStroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = Gold400,
            start = Offset(leftX, eyeY - eyeHalf),
            end = Offset(leftX, eyeY + eyeHalf),
            strokeWidth = eyeStroke,
            cap = StrokeCap.Round,
        )

        val rightX = w * 0.66f
        drawLine(
            color = Gold400,
            start = Offset(rightX - eyeHalf, eyeY),
            end = Offset(rightX + eyeHalf, eyeY),
            strokeWidth = eyeStroke,
            cap = StrokeCap.Round,
        )

        val cheekRadius = w * (if (mood == BuddyMood.Proud) 0.082f else 0.062f)
        val cheekY = h * 0.64f
        drawCircle(color = Orange500.copy(alpha = 0.92f), radius = cheekRadius, center = Offset(w * 0.20f, cheekY))
        drawCircle(color = Orange500.copy(alpha = 0.92f), radius = cheekRadius, center = Offset(w * 0.80f, cheekY))

        val mouthStroke = w * 0.085f
        when (mood) {
            BuddyMood.Curious, BuddyMood.Encouraging -> {
                val smile = Path().apply {
                    moveTo(w * 0.36f, h * 0.68f)
                    quadraticTo(w * 0.50f, h * 0.80f, w * 0.64f, h * 0.68f)
                }
                drawPath(smile, color = Gold400, style = Stroke(width = mouthStroke, cap = StrokeCap.Round))
            }
            BuddyMood.Thinking -> {
                val grin = Path().apply {
                    moveTo(w * 0.38f, h * 0.72f)
                    quadraticTo(w * 0.52f, h * 0.72f, w * 0.64f, h * 0.65f)
                }
                drawPath(grin, color = Gold400, style = Stroke(width = mouthStroke, cap = StrokeCap.Round))
            }
            BuddyMood.Surprised -> {
                drawCircle(
                    color = Gold400,
                    radius = w * 0.095f,
                    center = Offset(w * 0.50f, h * 0.70f),
                    style = Stroke(width = mouthStroke),
                )
            }
            BuddyMood.Proud -> {
                val bigSmile = Path().apply {
                    moveTo(w * 0.32f, h * 0.64f)
                    quadraticTo(w * 0.50f, h * 0.86f, w * 0.68f, h * 0.64f)
                }
                drawPath(bigSmile, color = Gold400, style = Stroke(width = mouthStroke, cap = StrokeCap.Round))
                // Celebration cheek stars
                drawCircle(color = Emerald300, radius = w * 0.045f, center = Offset(w * 0.17f, h * 0.22f))
                drawCircle(color = Gold400, radius = w * 0.045f, center = Offset(w * 0.84f, h * 0.22f))
            }
        }
    }
}
