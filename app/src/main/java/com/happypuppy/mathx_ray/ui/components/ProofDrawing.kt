package com.happypuppy.mathx_ray.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.happypuppy.mathx_ray.R
import com.happypuppy.mathx_ray.domain.SpotlightLevel
import com.happypuppy.mathx_ray.ui.theme.LocalReducedMotion
import com.happypuppy.mathx_ray.ui.theme.MathCardElevation
import com.happypuppy.mathx_ray.ui.theme.PlaceColumnLabel

@Composable
internal fun ProofDrawing(
    description: String,
    minBoardHeight: Dp,
    modifier: Modifier,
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
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(Icons.Rounded.Info, null, tint = colors.onSurfaceVariant, modifier = Modifier.size(12.dp))
                Text(
                    stringResource(R.string.label_proof_drawing),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
            FlowRow(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .fillMaxWidth()
                    .heightIn(min = minBoardHeight)
                    .background(colors.surfaceContainer, boardShape)
                    .border(1.dp, colors.outlineVariant, boardShape)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                content()
            }
        }
    }
}

@Composable
internal fun ProofPlace(
    label: String,
    spotlight: SpotlightLevel = SpotlightLevel.None,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val reducedMotion = LocalReducedMotion.current
    val animSpec = if (reducedMotion) snap<Color>() else tween<Color>(durationMillis = 240)

    val bgTarget = when (spotlight) {
        SpotlightLevel.Primary -> colors.primaryContainer.copy(alpha = 0.55f)
        SpotlightLevel.Secondary -> colors.primaryContainer.copy(alpha = 0.22f)
        SpotlightLevel.None -> Color.Transparent
    }
    val borderTarget = when (spotlight) {
        SpotlightLevel.Primary -> colors.primary.copy(alpha = 0.65f)
        SpotlightLevel.Secondary -> colors.primary.copy(alpha = 0.30f)
        SpotlightLevel.None -> Color.Transparent
    }
    val labelTarget = when (spotlight) {
        SpotlightLevel.Primary -> colors.onPrimaryContainer
        else -> colors.onSurfaceVariant
    }

    val bgColor by animateColorAsState(bgTarget, animSpec, label = "proofPlaceBg")
    val borderColor by animateColorAsState(borderTarget, animSpec, label = "proofPlaceBorder")
    val labelColor by animateColorAsState(labelTarget, animSpec, label = "proofPlaceLabel")
    val pillShape = MaterialTheme.shapes.small

    Column(
        modifier = Modifier
            .widthIn(min = 64.dp)
            .background(bgColor, pillShape)
            .border(width = 1.5.dp, color = borderColor, shape = pillShape)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            label,
            style = PlaceColumnLabel,
            color = labelColor,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        content()
    }
}
