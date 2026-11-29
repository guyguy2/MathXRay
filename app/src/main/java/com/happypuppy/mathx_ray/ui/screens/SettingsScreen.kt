package com.happypuppy.mathx_ray.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.happypuppy.mathx_ray.BuildConfig
import com.happypuppy.mathx_ray.R
import com.happypuppy.mathx_ray.domain.DigitRange
import com.happypuppy.mathx_ray.domain.ParentGateChallenge
import com.happypuppy.mathx_ray.domain.ThemeMode
import com.happypuppy.mathx_ray.domain.generateParentGateChallenge
import com.happypuppy.mathx_ray.ui.theme.MathCardElevation
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme
import com.happypuppy.mathx_ray.ui.theme.PracticeRangeCaption

internal const val PRIVACY_POLICY_URL = "https://guyguy2.github.io/MathXRay/privacy.html"

@Composable
private fun ThemeMode.label(): String = when (this) {
    ThemeMode.System -> stringResource(R.string.theme_mode_system)
    ThemeMode.Light -> stringResource(R.string.theme_mode_light)
    ThemeMode.Dark -> stringResource(R.string.theme_mode_dark)
}

@Composable
private fun DigitRange.label(): String = when (this) {
    DigitRange.One -> stringResource(R.string.digit_range_one)
    DigitRange.Two -> stringResource(R.string.digit_range_two)
    DigitRange.Three -> stringResource(R.string.digit_range_three)
}

@Composable
private fun DigitRange.caption(): String = when (this) {
    DigitRange.One -> stringResource(R.string.digit_range_one_caption)
    DigitRange.Two -> stringResource(R.string.digit_range_two_caption)
    DigitRange.Three -> stringResource(R.string.digit_range_three_caption)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit,
    dynamicColor: Boolean,
    onDynamicColorChange: (Boolean) -> Unit,
    digitRange: DigitRange,
    onDigitRangeChange: (DigitRange) -> Unit,
    soundEffects: Boolean = true,
    onSoundEffectsChange: (Boolean) -> Unit = {},
    onOpenPrivacyPolicy: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    var showParentGate by rememberSaveable { mutableStateOf(false) }
    var browserUnavailable by rememberSaveable { mutableStateOf(false) }

    val openPrivacyUrl = {
        if (onOpenPrivacyPolicy != null) {
            onOpenPrivacyPolicy()
        } else {
            val intent = Intent(Intent.ACTION_VIEW, PRIVACY_POLICY_URL.toUri())
            try {
                context.startActivity(intent)
            } catch (_: ActivityNotFoundException) {
                browserUnavailable = true
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SettingsSection(title = stringResource(R.string.settings_section_appearance)) {
                SettingsChoiceGroup(
                    label = stringResource(R.string.settings_label_theme),
                    options = ThemeMode.entries,
                    selected = themeMode,
                    onSelect = onThemeModeChange,
                ) { mode, _ ->
                    Text(mode.label())
                }
                SettingRow(
                    label = stringResource(R.string.settings_label_dynamic_color),
                    modifier = Modifier.toggleable(dynamicColor, role = Role.Switch, onValueChange = onDynamicColorChange),
                ) {
                    Switch(checked = dynamicColor, onCheckedChange = null)
                }
            }

            SettingsSection(title = stringResource(R.string.settings_section_practice)) {
                SettingsChoiceGroup(
                    label = stringResource(R.string.settings_label_number_range),
                    options = DigitRange.entries,
                    selected = digitRange,
                    onSelect = onDigitRangeChange,
                ) { range, stacked ->
                    val textAlign = if (stacked) TextAlign.Start else TextAlign.Center
                    Column(horizontalAlignment = if (stacked) Alignment.Start else Alignment.CenterHorizontally) {
                        Text(
                            range.label(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = textAlign,
                        )
                        Text(
                            range.caption(),
                            style = PracticeRangeCaption,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = textAlign,
                        )
                    }
                }
                Text(
                    stringResource(R.string.settings_practice_help),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp),
                )
                SettingRow(
                    label = stringResource(R.string.settings_label_sound_effects),
                    modifier = Modifier.toggleable(soundEffects, role = Role.Switch, onValueChange = onSoundEffectsChange),
                ) {
                    Switch(checked = soundEffects, onCheckedChange = null)
                }
            }

            SettingsSection(title = stringResource(R.string.settings_section_about)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.small),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.Calculate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.app_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(stringResource(R.string.settings_about_version, BuildConfig.VERSION_NAME), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Text(stringResource(R.string.settings_about_tagline), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
                AboutEntry(
                    title = stringResource(R.string.settings_about_privacy_title),
                    body = stringResource(R.string.settings_about_privacy_body),
                )
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(MaterialTheme.shapes.small)
                        .clickable(role = Role.Button) {
                            browserUnavailable = false
                            showParentGate = true
                        },
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = stringResource(R.string.settings_about_privacy_policy_link),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            textDecoration = TextDecoration.Underline,
                        ),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (browserUnavailable) {
                    Text(
                        text = stringResource(R.string.parent_gate_browser_unavailable, PRIVACY_POLICY_URL),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
                AboutEntry(
                    title = stringResource(R.string.settings_about_licenses_title),
                    body = stringResource(R.string.settings_about_licenses_body),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Image(
                    painter = painterResource(R.drawable.happy_puppy_logo_badge),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(68.dp),
                )
                Text(
                    text = stringResource(R.string.settings_studio_brand),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }

    if (showParentGate) {
        ParentGateDialog(
            onPassed = {
                showParentGate = false
                openPrivacyUrl()
            },
            onDismiss = { showParentGate = false },
        )
    }
}

@Composable
internal fun ParentGateDialog(
    onPassed: () -> Unit,
    onDismiss: () -> Unit,
    initialChallenge: ParentGateChallenge = remember { generateParentGateChallenge() },
) {
    var challenge by remember { mutableStateOf(initialChallenge) }
    var wrongAttempt by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Text(
                text = stringResource(R.string.parent_gate_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = if (wrongAttempt) {
                        stringResource(R.string.parent_gate_try_again)
                    } else {
                        stringResource(R.string.parent_gate_prompt)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
                Text(
                    text = stringResource(R.string.parent_gate_equation, challenge.left, challenge.right),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                ) {
                    challenge.choices.forEach { option ->
                        FilledTonalButton(
                            onClick = {
                                if (option == challenge.answer) {
                                    onPassed()
                                } else {
                                    wrongAttempt = true
                                    challenge = generateParentGateChallenge()
                                }
                            },
                            modifier = Modifier.heightIn(min = 48.dp).weight(1f),
                        ) {
                            Text(option.toString(), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
                Text(
                    text = PRIVACY_POLICY_URL,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.parent_gate_cancel))
            }
        },
    )
}

@Composable
private fun AboutEntry(title: String, body: String) {
    Column(modifier = Modifier.padding(top = 4.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = MathCardElevation.Supporting),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                title.uppercase(),
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            content()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> SettingsChoiceGroup(
    label: String,
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    content: @Composable (option: T, stacked: Boolean) -> Unit,
) {
    val groupLabel = Modifier.semantics { contentDescription = label }
    val hideDuplicateLabel = Modifier.semantics { hideFromAccessibility() }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (LocalDensity.current.fontScale >= 1.5f && maxWidth < 480.dp) {
            Column(groupLabel.selectableGroup()) {
                Text(label, style = MaterialTheme.typography.bodyMedium, modifier = hideDuplicateLabel)
                options.forEach { option ->
                    val isSelected = option == selected
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onSelect(option) })
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = isSelected, onClick = null)
                        content(option, true)
                    }
                }
            }
        } else {
            SettingRow(label, labelModifier = hideDuplicateLabel) {
                SingleChoiceSegmentedButtonRow(modifier = groupLabel) {
                    options.forEachIndexed { index, option ->
                        SegmentedButton(
                            selected = option == selected,
                            onClick = { onSelect(option) },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                        ) { content(option, false) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingRow(
    label: String,
    modifier: Modifier = Modifier,
    labelModifier: Modifier = Modifier,
    control: @Composable () -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = labelModifier.padding(end = 12.dp))
        control()
    }
}

@PreviewLightDark
@Composable
private fun SettingsScreenPreview() {
    MathXRayTheme(dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            SettingsScreen(
                themeMode = ThemeMode.System,
                onThemeModeChange = {},
                dynamicColor = false,
                onDynamicColorChange = {},
                digitRange = DigitRange.Two,
                onDigitRangeChange = {},
            )
        }
    }
}
