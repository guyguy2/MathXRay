package com.happypuppy.mathx_ray.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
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
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.happypuppy.mathx_ray.R
import com.happypuppy.mathx_ray.audio.LocalSoundPlayer
import com.happypuppy.mathx_ray.domain.ColorPalette
import com.happypuppy.mathx_ray.domain.DigitRange
import com.happypuppy.mathx_ray.domain.ParentGateChallenge
import com.happypuppy.mathx_ray.domain.SoundPack
import com.happypuppy.mathx_ray.domain.ThemeMode
import com.happypuppy.mathx_ray.domain.generateParentGateChallenge
import com.happypuppy.mathx_ray.ui.theme.LocalIsDarkTheme
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme
import com.happypuppy.mathx_ray.ui.theme.PracticeRangeCaption
import com.happypuppy.mathx_ray.ui.theme.colorSchemeFor
import com.happypuppy.mathx_ray.ui.theme.darkModeCardBorder
import com.happypuppy.mathx_ray.util.AppVersionInfo
import com.happypuppy.mathx_ray.util.ExternalLinkLauncher
import kotlinx.coroutines.launch

internal const val PRIVACY_POLICY_URL = "https://guyguy2.github.io/MathXRay/privacy.html"

internal enum class ParentGateDestination {
    PrivacyPolicy,
    PlayStore,
}

@Composable
private fun ThemeMode.label(): String = when (this) {
    ThemeMode.System -> stringResource(R.string.theme_mode_system)
    ThemeMode.Light -> stringResource(R.string.theme_mode_light)
    ThemeMode.Dark -> stringResource(R.string.theme_mode_dark)
}

@Composable
private fun ColorPalette.label(): String = when (this) {
    ColorPalette.Playroom -> stringResource(R.string.palette_playroom)
    ColorPalette.XRayLab -> stringResource(R.string.palette_xray_lab)
    ColorPalette.SunnyStudio -> stringResource(R.string.palette_sunny_studio)
    ColorPalette.Ocean -> stringResource(R.string.palette_ocean)
}

@Composable
private fun SoundPack.label(): String = when (this) {
    SoundPack.Marimba -> stringResource(R.string.sound_pack_marimba)
    SoundPack.Arcade -> stringResource(R.string.sound_pack_arcade)
    SoundPack.ToyPop -> stringResource(R.string.sound_pack_toy_pop)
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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
    colorPalette: ColorPalette = ColorPalette.Playroom,
    onColorPaletteChange: (ColorPalette) -> Unit = {},
    soundPack: SoundPack = SoundPack.Marimba,
    onSoundPackChange: (SoundPack) -> Unit = {},
    quizMode: Boolean = false,
    onQuizModeChange: (Boolean) -> Unit = {},
    onOpenAbout: () -> Unit = {},
    onOpenRateApp: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val soundPlayer = LocalSoundPlayer.current
    val haptics = LocalHapticFeedback.current
    var showRateParentGate by rememberSaveable { mutableStateOf(false) }

    val versionInfo = remember(context) { AppVersionInfo.getFullVersionInfo(context) }
    val storeErrorMsg = stringResource(R.string.parent_gate_store_unavailable)

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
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
                    SettingsDivider()
                    ColorPalettePickerRow(
                        selected = colorPalette,
                        enabled = !dynamicColor,
                        onSelect = { palette ->
                            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                            onColorPaletteChange(palette)
                        },
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_label_dynamic_color),
                        checked = dynamicColor,
                        onCheckedChange = onDynamicColorChange,
                    )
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
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_label_quiz_mode),
                        subtitle = stringResource(R.string.settings_quiz_mode_subtitle),
                        checked = quizMode,
                        onCheckedChange = onQuizModeChange,
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        title = stringResource(R.string.settings_label_sound_effects),
                        checked = soundEffects,
                        onCheckedChange = onSoundEffectsChange,
                    )
                    SettingsDivider()
                    SettingsChoiceGroup(
                        label = stringResource(R.string.settings_label_sound_pack),
                        options = SoundPack.entries,
                        selected = soundPack,
                        onSelect = { pack ->
                            onSoundPackChange(pack)
                            soundPlayer.playPackPreview(pack)
                        },
                    ) { pack, _ ->
                        Text(pack.label())
                    }
                }

                SettingsSection(title = stringResource(R.string.settings_section_support)) {
                    SettingsActionRow(
                        title = stringResource(R.string.settings_rate_app),
                        subtitle = stringResource(R.string.settings_rate_app_subtitle),
                        icon = Icons.Outlined.StarOutline,
                        onClick = { showRateParentGate = true },
                    )
                    SettingsDivider()
                    SettingsActionRow(
                        title = stringResource(R.string.settings_about_row_title),
                        subtitle = stringResource(R.string.settings_about_version, versionInfo),
                        icon = Icons.Outlined.Info,
                        onClick = onOpenAbout,
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Image(
                        painter = painterResource(R.drawable.happy_puppy_logo_badge),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(64.dp),
                    )
                    Text(
                        text = stringResource(R.string.settings_studio_brand),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }

    if (showRateParentGate) {
        ParentGateDialog(
            destination = ParentGateDestination.PlayStore,
            onPassed = {
                showRateParentGate = false
                if (onOpenRateApp != null) {
                    onOpenRateApp()
                } else {
                    ExternalLinkLauncher.openPlayStore(context) {
                        scope.launch { snackbarHostState.showSnackbar(storeErrorMsg) }
                    }
                }
            },
            onDismiss = { showRateParentGate = false },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorPalettePickerRow(
    selected: ColorPalette,
    enabled: Boolean,
    onSelect: (ColorPalette) -> Unit,
) {
    val isDark = LocalIsDarkTheme.current
    val label = stringResource(R.string.settings_label_color_theme)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = label }
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            for (palette in ColorPalette.entries) {
                val isSelected = palette == selected
                val scheme = colorSchemeFor(palette, isDark)
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .selectable(
                            selected = isSelected,
                            enabled = enabled,
                            role = Role.RadioButton,
                            onClick = { onSelect(palette) },
                        ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Canvas(modifier = Modifier.size(18.dp)) {
                            val r = size.minDimension / 2f
                            drawCircle(
                                color = scheme.primary,
                                radius = r,
                                center = Offset(r, r),
                            )
                            drawCircle(
                                color = scheme.secondary,
                                radius = r * 0.45f,
                                center = Offset(size.width * 0.68f, size.height * 0.68f),
                            )
                        }
                        Text(
                            text = palette.label(),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ParentGateDialog(
    onPassed: () -> Unit,
    onDismiss: () -> Unit,
    destination: ParentGateDestination = ParentGateDestination.PrivacyPolicy,
    initialChallenge: ParentGateChallenge = remember { generateParentGateChallenge() },
) {
    var challenge by remember { mutableStateOf(initialChallenge) }
    var wrongAttempt by remember { mutableStateOf(false) }

    val promptRes = if (destination == ParentGateDestination.PlayStore) {
        R.string.parent_gate_prompt_play_store
    } else {
        R.string.parent_gate_prompt
    }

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
                        stringResource(promptRes)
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
                if (destination == ParentGateDestination.PrivacyPolicy) {
                    Text(
                        text = PRIVACY_POLICY_URL,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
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
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(horizontal = 4.dp)
                .semantics { heading() },
        )
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = darkModeCardBorder(),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                content = content,
            )
        }
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
) {
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = { next ->
                    haptic.performHapticFeedback(
                        if (next) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff,
                    )
                    onCheckedChange(next)
                },
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = null,
            thumbContent = if (checked) {
                {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        modifier = Modifier.size(SwitchDefaults.IconSize),
                    )
                }
            } else null,
        )
    }
}

@Composable
private fun SettingsActionRow(
    title: String,
    onClick: () -> Unit,
    subtitle: String? = null,
    icon: ImageVector? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.width(16.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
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
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = hideDuplicateLabel,
        )
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (LocalDensity.current.fontScale >= 1.5f || maxWidth < 320.dp) {
                Column(groupLabel.selectableGroup()) {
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
                SingleChoiceSegmentedButtonRow(modifier = groupLabel.fillMaxWidth()) {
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
