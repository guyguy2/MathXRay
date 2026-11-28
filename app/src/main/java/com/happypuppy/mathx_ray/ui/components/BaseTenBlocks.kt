package com.happypuppy.mathx_ray.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.happypuppy.mathx_ray.ui.theme.LocalExtendedColors
import com.happypuppy.mathx_ray.ui.theme.LocalReducedMotion
import com.happypuppy.mathx_ray.ui.theme.PieceColors

@Composable
private fun rememberStrikeProgress(active: Boolean): Float {
    val reducedMotion = LocalReducedMotion.current
    val progress by animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec = if (reducedMotion) snap() else tween(durationMillis = 220),
        label = "strikeProgress",
    )
    return progress
}

/**
 * Tactile 10x10 hundred-flat drawn with Canvas grid lines, subtle specular bevel,
 * and animated cross-out or trade slash strokes.
 */
@Composable
internal fun TactileHundredFlat(
    colors: PieceColors,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    outlineColor: Color = colors.outline,
    outlineWidth: Dp = 1.5.dp,
    isSubtracted: Boolean = false,
    isTraded: Boolean = false,
    alpha: Float = 1f,
) {
    val strikeColor = LocalExtendedColors.current.pieceStrike
    val crossProgress = rememberStrikeProgress(isSubtracted)
    val tradeProgress = rememberStrikeProgress(isTraded)

    Canvas(modifier = modifier.size(size)) {
        val corner = CornerRadius(3.dp.toPx(), 3.dp.toPx())
        val inset = outlineWidth.toPx() / 2f
        val innerSize = Size(this.size.width - inset * 2f, this.size.height - inset * 2f)

        // Base fill (exact colors.fill when alpha == 1f)
        drawRoundRect(
            color = colors.fill.copy(alpha = alpha),
            topLeft = Offset(inset, inset),
            size = innerSize,
            cornerRadius = corner,
        )

        // Tactile 10x10 grid lines (subtle inner etching with a slightly clearer 5x5 center cross)
        val stepX = innerSize.width / 10f
        val stepY = innerSize.height / 10f
        for (i in 1 until 10) {
            val lineAlpha = (if (i == 5) 0.34f else 0.20f) * alpha
            val strokePx = if (i == 5) 0.75.dp.toPx() else 0.45.dp.toPx()
            val x = inset + stepX * i
            drawLine(
                color = outlineColor.copy(alpha = lineAlpha),
                start = Offset(x, inset + 1f),
                end = Offset(x, inset + innerSize.height - 1f),
                strokeWidth = strokePx,
            )
            val y = inset + stepY * i
            drawLine(
                color = outlineColor.copy(alpha = lineAlpha),
                start = Offset(inset + 1f, y),
                end = Offset(inset + innerSize.width - 1f, y),
                strokeWidth = strokePx,
            )
        }

        // Subtle top bevel highlight
        drawLine(
            color = Color.White.copy(alpha = 0.24f * alpha),
            start = Offset(inset + 2.dp.toPx(), inset + 1.dp.toPx()),
            end = Offset(this.size.width - inset - 2.dp.toPx(), inset + 1.dp.toPx()),
            strokeWidth = 1.dp.toPx(),
            cap = StrokeCap.Round,
        )

        // Crisp perimeter outline
        drawRoundRect(
            color = outlineColor.copy(alpha = alpha),
            topLeft = Offset(inset, inset),
            size = innerSize,
            cornerRadius = corner,
            style = Stroke(width = outlineWidth.toPx()),
        )

        // Animated subtraction X cross
        if (crossProgress > 0f) {
            val pad = this.size.width * 0.20f
            val stroke = 2.4.dp.toPx()
            val p1 = (crossProgress * 2f).coerceIn(0f, 1f)
            val p2 = ((crossProgress - 0.5f) * 2f).coerceIn(0f, 1f)
            drawLine(
                color = strikeColor,
                start = Offset(pad, pad),
                end = Offset(pad + (this.size.width - pad * 2f) * p1, pad + (this.size.height - pad * 2f) * p1),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
            if (p2 > 0f) {
                drawLine(
                    color = strikeColor,
                    start = Offset(this.size.width - pad, pad),
                    end = Offset(
                        this.size.width - pad - (this.size.width - pad * 2f) * p2,
                        pad + (this.size.height - pad * 2f) * p2,
                    ),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
            }
        }

        // Animated trade slash
        if (tradeProgress > 0f) {
            val pad = this.size.width * 0.14f
            drawLine(
                color = strikeColor,
                start = Offset(pad, this.size.height - pad),
                end = Offset(
                    pad + (this.size.width - pad * 2f) * tradeProgress,
                    this.size.height - pad - (this.size.height - pad * 2f) * tradeProgress,
                ),
                strokeWidth = 2.2.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

/**
 * Tactile 10-segment rod with 9 etched horizontal notches and animated strike slash.
 */
@Composable
internal fun TactileTenStick(
    colors: PieceColors,
    height: Dp,
    modifier: Modifier = Modifier,
    width: Dp = 7.dp,
    outlineColor: Color = colors.outline,
    outlineWidth: Dp = 1.dp,
    struck: Boolean = false,
    alpha: Float = 1f,
) {
    val strikeColor = LocalExtendedColors.current.pieceStrike
    val strikeProgress = rememberStrikeProgress(struck)

    Canvas(modifier = modifier.size(width = width, height = height)) {
        val corner = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        val inset = outlineWidth.toPx() / 2f
        val innerSize = Size(this.size.width - inset * 2f, this.size.height - inset * 2f)

        drawRoundRect(
            color = colors.fill.copy(alpha = alpha),
            topLeft = Offset(inset, inset),
            size = innerSize,
            cornerRadius = corner,
        )

        // Left specular sheen
        drawLine(
            color = Color.White.copy(alpha = 0.26f * alpha),
            start = Offset(inset + 1.dp.toPx(), inset + 1.5.dp.toPx()),
            end = Offset(inset + 1.dp.toPx(), this.size.height - inset - 1.5.dp.toPx()),
            strokeWidth = 0.9.dp.toPx(),
            cap = StrokeCap.Round,
        )

        // 9 horizontal segment notches dividing the stick into 10 equal units
        val segH = innerSize.height / 10f
        for (i in 1 until 10) {
            val y = inset + segH * i
            val isMid = i == 5
            drawLine(
                color = outlineColor.copy(alpha = (if (isMid) 0.65f else 0.42f) * alpha),
                start = Offset(inset + 0.5.dp.toPx(), y),
                end = Offset(this.size.width - inset - 0.5.dp.toPx(), y),
                strokeWidth = if (isMid) 1.dp.toPx() else 0.65.dp.toPx(),
            )
        }

        drawRoundRect(
            color = outlineColor.copy(alpha = alpha),
            topLeft = Offset(inset, inset),
            size = innerSize,
            cornerRadius = corner,
            style = Stroke(width = outlineWidth.toPx()),
        )

        if (strikeProgress > 0f) {
            val yMid = this.size.height * 0.5f
            val dy = this.size.height * 0.14f
            drawLine(
                color = strikeColor,
                start = Offset(0f, yMid + dy),
                end = Offset(this.size.width * strikeProgress, yMid + dy - dy * 2f * strikeProgress),
                strokeWidth = 2.2.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

/**
 * Tactile glossy ones-dot bead with subtle specular highlight and animated strike slash.
 */
@Composable
internal fun TactileOneDot(
    colors: PieceColors,
    modifier: Modifier = Modifier,
    size: Dp = 11.dp,
    struck: Boolean = false,
    alpha: Float = 1f,
) {
    val strikeColor = LocalExtendedColors.current.pieceStrike
    val strikeProgress = rememberStrikeProgress(struck)

    Canvas(modifier = modifier.size(size)) {
        val strokePx = 1.dp.toPx()
        val radius = (this.size.minDimension - strokePx) / 2f
        val center = Offset(this.size.width / 2f, this.size.height / 2f)

        drawCircle(
            color = colors.fill.copy(alpha = alpha),
            radius = radius,
            center = center,
        )

        // Glossy top-left bead highlight
        drawCircle(
            color = Color.White.copy(alpha = 0.38f * alpha),
            radius = radius * 0.30f,
            center = Offset(center.x - radius * 0.28f, center.y - radius * 0.28f),
        )

        drawCircle(
            color = colors.outline.copy(alpha = alpha),
            radius = radius,
            center = center,
            style = Stroke(width = strokePx),
        )

        if (strikeProgress > 0f) {
            val pad = this.size.width * 0.12f
            drawLine(
                color = strikeColor,
                start = Offset(pad, this.size.height - pad),
                end = Offset(
                    pad + (this.size.width - pad * 2f) * strikeProgress,
                    this.size.height - pad - (this.size.height - pad * 2f) * strikeProgress,
                ),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

/**
 * Tactile 3D-hint thousand cube (10 hundred-flats stacked) for sums reaching 1,000+.
 */
@Composable
internal fun TactileThousandCube(
    colors: PieceColors,
    modifier: Modifier = Modifier,
    size: Dp = 30.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val depth = w * 0.22f
        val faceSize = w - depth
        val strokePx = 1.3.dp.toPx()

        // Top face (lighter bevel)
        val topFace = Path().apply {
            moveTo(0f, depth)
            lineTo(depth, 0f)
            lineTo(w, 0f)
            lineTo(faceSize, depth)
            close()
        }
        drawPath(topFace, color = colors.fill.copy(alpha = 0.78f))
        drawPath(topFace, color = colors.outline, style = Stroke(width = strokePx))

        // Right face (deeper shade)
        val rightFace = Path().apply {
            moveTo(faceSize, depth)
            lineTo(w, 0f)
            lineTo(w, faceSize)
            lineTo(faceSize, h)
            close()
        }
        drawPath(rightFace, color = colors.outline.copy(alpha = 0.55f))
        drawPath(rightFace, color = colors.outline, style = Stroke(width = strokePx))

        // Front face with subtle 4x4 grid
        val frontTopLeft = Offset(0f, depth)
        val frontDim = Size(faceSize, faceSize)
        drawRect(color = colors.fill, topLeft = frontTopLeft, size = frontDim)
        for (i in 1..3) {
            val gx = faceSize * i / 4f
            val gy = depth + faceSize * i / 4f
            drawLine(
                color = colors.outline.copy(alpha = 0.30f),
                start = Offset(gx, depth),
                end = Offset(gx, h),
                strokeWidth = 0.6.dp.toPx(),
            )
            drawLine(
                color = colors.outline.copy(alpha = 0.30f),
                start = Offset(0f, gy),
                end = Offset(faceSize, gy),
                strokeWidth = 0.6.dp.toPx(),
            )
        }
        drawRect(
            color = colors.outline,
            topLeft = frontTopLeft,
            size = frontDim,
            style = Stroke(width = strokePx),
        )
    }
}
