package com.happypuppy.mathx_ray.ui.components

import com.happypuppy.mathx_ray.resources.Res
import com.happypuppy.mathx_ray.resources.label_proof_drawing

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.happypuppy.mathx_ray.domain.MathPlace
import com.happypuppy.mathx_ray.domain.SpotlightLevel
import com.happypuppy.mathx_ray.ui.theme.LocalExtendedColors
import com.happypuppy.mathx_ray.ui.theme.LocalReducedMotion
import com.happypuppy.mathx_ray.ui.theme.MathCardElevation
import com.happypuppy.mathx_ray.ui.theme.PlaceColumnLabel

@Composable
internal fun ProofDrawing(
    description: String,
    minBoardHeight: Dp,
    modifier: Modifier,
    effectTrigger: Any? = null,
    effectStyle: XRayEffectStyle = XRayEffectStyle.None,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val boardShape = MaterialTheme.shapes.medium
    Card(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = MathCardElevation.Proof),
        border = BorderStroke(2.dp, colors.primaryContainer),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(colors.primary, CircleShape),
                )
                Text(
                    stringResource(Res.string.label_proof_drawing),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .fillMaxWidth()
                    .heightIn(min = minBoardHeight)
                    .clip(boardShape)
                    .background(colors.surfaceContainer, boardShape)
                    .border(1.dp, colors.outlineVariant, boardShape),
            ) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    content()
                }
                XRayEffectsOverlay(
                    triggerKey = effectTrigger,
                    style = effectStyle,
                    modifier = Modifier.matchParentSize(),
                )
            }
        }
    }
}

@Composable
internal fun ProofPlace(
    label: String,
    place: MathPlace,
    spotlight: SpotlightLevel = SpotlightLevel.None,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val placeColor = LocalExtendedColors.current.placeAccent.forPlace(place)
    val reducedMotion = LocalReducedMotion.current
    val animSpec = if (reducedMotion) snap<Color>() else tween<Color>(durationMillis = 240)

    val bgTarget = when (spotlight) {
        SpotlightLevel.Primary -> placeColor.copy(alpha = 0.14f)
        SpotlightLevel.Secondary -> placeColor.copy(alpha = 0.06f)
        SpotlightLevel.None -> Color.Transparent
    }
    val borderTarget = when (spotlight) {
        SpotlightLevel.Primary -> placeColor.copy(alpha = 0.70f)
        SpotlightLevel.Secondary -> placeColor.copy(alpha = 0.34f)
        SpotlightLevel.None -> Color.Transparent
    }
    val labelTarget = when (spotlight) {
        SpotlightLevel.Primary -> colors.onSurface
        else -> colors.onSurfaceVariant
    }

    val bgColor by animateColorAsState(bgTarget, animSpec, label = "proofPlaceBg")
    val borderColor by animateColorAsState(borderTarget, animSpec, label = "proofPlaceBorder")
    val labelColor by animateColorAsState(labelTarget, animSpec, label = "proofPlaceLabel")
    val pillShape = MaterialTheme.shapes.small

    Column(
        modifier = Modifier
            .widthIn(min = 60.dp)
            .background(bgColor, pillShape)
            .border(width = 1.5.dp, color = borderColor, shape = pillShape)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.padding(bottom = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(placeColor, CircleShape),
            )
            Text(
                label,
                style = PlaceColumnLabel,
                color = labelColor,
            )
        }
        content()
    }
}
