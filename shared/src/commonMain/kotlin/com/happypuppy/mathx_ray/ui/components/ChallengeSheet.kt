package com.happypuppy.mathx_ray.ui.components

import com.happypuppy.mathx_ray.resources.Res
import com.happypuppy.mathx_ray.resources.challenge_across_zero
import com.happypuppy.mathx_ray.resources.challenge_add_carry_once_desc
import com.happypuppy.mathx_ray.resources.challenge_add_carry_to_thousand_desc
import com.happypuppy.mathx_ray.resources.challenge_add_double_carry_desc
import com.happypuppy.mathx_ray.resources.challenge_add_no_carry_desc
import com.happypuppy.mathx_ray.resources.challenge_addition_title
import com.happypuppy.mathx_ray.resources.challenge_borrow_once
import com.happypuppy.mathx_ray.resources.challenge_carry_once
import com.happypuppy.mathx_ray.resources.challenge_carry_to_thousand
import com.happypuppy.mathx_ray.resources.challenge_double_regroup
import com.happypuppy.mathx_ray.resources.challenge_needs_three_digits
import com.happypuppy.mathx_ray.resources.challenge_needs_two_digits
import com.happypuppy.mathx_ray.resources.challenge_no_regroup
import com.happypuppy.mathx_ray.resources.challenge_picker_subtitle
import com.happypuppy.mathx_ray.resources.challenge_sub_across_zero_desc
import com.happypuppy.mathx_ray.resources.challenge_sub_borrow_once_desc
import com.happypuppy.mathx_ray.resources.challenge_sub_double_regroup_desc
import com.happypuppy.mathx_ray.resources.challenge_sub_no_regroup_desc
import com.happypuppy.mathx_ray.resources.challenge_subtraction_title

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.happypuppy.mathx_ray.domain.AdditionChallenge
import com.happypuppy.mathx_ray.domain.DigitRange
import com.happypuppy.mathx_ray.domain.SubtractionChallenge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubtractionChallengeSheet(
    digitRange: DigitRange,
    onSelect: (SubtractionChallenge) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ChallengeSheetHeader(
                title = stringResource(Res.string.challenge_subtraction_title),
                subtitle = stringResource(Res.string.challenge_picker_subtitle),
            )
            SubtractionChallenge.entries.forEach { preset ->
                val enabled = preset.isAvailableIn(digitRange)
                ChallengePresetCard(
                    title = preset.titleText(),
                    subtitle = if (enabled) preset.subtitleText() else preset.minRange.requirementText(),
                    enabled = enabled,
                    onClick = { onSelect(preset) },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdditionChallengeSheet(
    digitRange: DigitRange,
    onSelect: (AdditionChallenge) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ChallengeSheetHeader(
                title = stringResource(Res.string.challenge_addition_title),
                subtitle = stringResource(Res.string.challenge_picker_subtitle),
            )
            AdditionChallenge.entries.forEach { preset ->
                val enabled = preset.isAvailableIn(digitRange)
                ChallengePresetCard(
                    title = preset.titleText(),
                    subtitle = if (enabled) preset.subtitleText() else preset.minRange.requirementText(),
                    enabled = enabled,
                    onClick = { onSelect(preset) },
                )
            }
        }
    }
}

@Composable
private fun ChallengeSheetHeader(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.padding(bottom = 4.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.semantics { heading() },
            )
        }
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ChallengePresetCard(
    title: String,
    subtitle: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        color = if (enabled) colors.surfaceContainerHigh else colors.surfaceContainer.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, if (enabled) colors.outlineVariant else colors.outlineVariant.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (enabled) colors.onSurface else colors.onSurfaceVariant.copy(alpha = 0.65f),
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = if (enabled) colors.onSurfaceVariant else colors.onSurfaceVariant.copy(alpha = 0.55f),
            )
        }
    }
}

@Composable
private fun SubtractionChallenge.titleText(): String = stringResource(
    when (this) {
        SubtractionChallenge.NoRegroup -> Res.string.challenge_no_regroup
        SubtractionChallenge.BorrowOnce -> Res.string.challenge_borrow_once
        SubtractionChallenge.DoubleRegroup -> Res.string.challenge_double_regroup
        SubtractionChallenge.AcrossZero -> Res.string.challenge_across_zero
    },
)

@Composable
private fun SubtractionChallenge.subtitleText(): String = stringResource(
    when (this) {
        SubtractionChallenge.NoRegroup -> Res.string.challenge_sub_no_regroup_desc
        SubtractionChallenge.BorrowOnce -> Res.string.challenge_sub_borrow_once_desc
        SubtractionChallenge.DoubleRegroup -> Res.string.challenge_sub_double_regroup_desc
        SubtractionChallenge.AcrossZero -> Res.string.challenge_sub_across_zero_desc
    },
)

@Composable
private fun AdditionChallenge.titleText(): String = stringResource(
    when (this) {
        AdditionChallenge.NoCarry -> Res.string.challenge_no_regroup
        AdditionChallenge.CarryOnce -> Res.string.challenge_carry_once
        AdditionChallenge.DoubleCarry -> Res.string.challenge_double_regroup
        AdditionChallenge.CarryToThousand -> Res.string.challenge_carry_to_thousand
    },
)

@Composable
private fun AdditionChallenge.subtitleText(): String = stringResource(
    when (this) {
        AdditionChallenge.NoCarry -> Res.string.challenge_add_no_carry_desc
        AdditionChallenge.CarryOnce -> Res.string.challenge_add_carry_once_desc
        AdditionChallenge.DoubleCarry -> Res.string.challenge_add_double_carry_desc
        AdditionChallenge.CarryToThousand -> Res.string.challenge_add_carry_to_thousand_desc
    },
)

@Composable
private fun DigitRange.requirementText(): String = stringResource(
    when (this) {
        DigitRange.One -> Res.string.challenge_needs_two_digits
        DigitRange.Two -> Res.string.challenge_needs_two_digits
        DigitRange.Three -> Res.string.challenge_needs_three_digits
    },
)
