package com.happypuppy.mathx_ray.ui.components

import com.happypuppy.mathx_ray.resources.Res
import com.happypuppy.mathx_ray.resources.input_clear
import com.happypuppy.mathx_ray.resources.input_label_bottom
import com.happypuppy.mathx_ray.resources.input_label_top
import com.happypuppy.mathx_ray.resources.separator_subtract

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.happypuppy.mathx_ray.audio.LocalSoundPlayer
import com.happypuppy.mathx_ray.ui.theme.LocalReducedMotion
import com.happypuppy.mathx_ray.ui.theme.MathCardElevation
import com.happypuppy.mathx_ray.ui.theme.MathInput
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme

@Composable
fun InputCard(
    top: Int,
    bottom: Int,
    onTopChange: (Int) -> Unit,
    onBottomChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    separator: String = stringResource(Res.string.separator_subtract),
    topMin: Int = 1,
    topMax: Int = 999,
    bottomMin: Int = 0,
    bottomMax: Int = top,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = MathCardElevation.Supporting),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NumField(
                value = top,
                onChange = onTopChange,
                label = stringResource(Res.string.input_label_top),
                min = topMin,
                max = topMax,
                modifier = Modifier.weight(1f),
            )
            Text(separator, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            NumField(
                value = bottom,
                onChange = onBottomChange,
                label = stringResource(Res.string.input_label_bottom),
                min = bottomMin,
                max = bottomMax,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun NumField(
    value: Int,
    onChange: (Int) -> Unit,
    label: String,
    min: Int,
    max: Int,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val soundPlayer = LocalSoundPlayer.current
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    val reducedMotion = LocalReducedMotion.current
    var clampPulse by remember { mutableIntStateOf(0) }
    val shake = remember { Animatable(0f) }
    LaunchedEffect(clampPulse, reducedMotion) {
        if (clampPulse == 0 || reducedMotion) {
            shake.snapTo(0f)
            return@LaunchedEffect
        }
        listOf(8f, -8f, 6f, -6f).forEach { target ->
            shake.animateTo(target, animationSpec = tween(durationMillis = 45))
        }
        shake.animateTo(0f, animationSpec = spring(dampingRatio = 0.45f, stiffness = 900f))
    }
    // The field owns its text so the user can delete and retype without every intermediate
    // keystroke being clamped up to `min`. External value changes (Random, range change,
    // parent clamping) re-sync the text.
    var text by remember { mutableStateOf(value.toString()) }
    var hasFocus by remember { mutableStateOf(false) }
    LaunchedEffect(value) {
        if (text.toIntOrNull() != value) text = value.toString()
    }
    val shakeAndBuzz = {
        clampPulse++
        haptics.performHapticFeedback(HapticFeedbackType.Reject)
        soundPlayer.playClampThud()
    }
    val commit = {
        val committed = commitNumFieldInput(text, min, max, fallback = value)
        val typed = text.toIntOrNull()
        if (typed != null && typed != committed) shakeAndBuzz()
        text = committed.toString()
        if (committed != value) onChange(committed)
    }
    OutlinedTextField(
        value = text,
        onValueChange = { s ->
            val edit = sanitizeNumFieldInput(s, min, max)
            if (edit.clamped) shakeAndBuzz()
            text = edit.text
            if (edit.value != null && edit.value != value) onChange(edit.value)
        },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
        textStyle = MathInput,
        trailingIcon = if (text.isNotEmpty()) {
            {
                IconButton(onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                    text = ""
                    // Keep focus in the field so losing it later commits (or restores) a value.
                    focusRequester.requestFocus()
                }) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = stringResource(Res.string.input_clear),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else null,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
            .offset { IntOffset(shake.value.dp.roundToPx(), 0) }
            .focusRequester(focusRequester)
            .onFocusChanged { state ->
                if (hasFocus && !state.isFocused) commit()
                hasFocus = state.isFocused
            },
    )
}

@Preview
@Preview
@Preview
@Composable
private fun InputCardPreview() {
    MathXRayTheme(dynamicColor = false) {
        InputCard(423, 156, {}, {}, modifier = Modifier.padding(16.dp))
    }
}
