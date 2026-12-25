package com.happypuppy.mathx_ray.ui.screens

import com.happypuppy.mathx_ray.resources.Res
import com.happypuppy.mathx_ray.resources.digit_range_one
import com.happypuppy.mathx_ray.resources.digit_range_one_caption
import com.happypuppy.mathx_ray.resources.digit_range_three
import com.happypuppy.mathx_ray.resources.digit_range_three_caption
import com.happypuppy.mathx_ray.resources.digit_range_two
import com.happypuppy.mathx_ray.resources.digit_range_two_caption
import com.happypuppy.mathx_ray.resources.palette_ocean
import com.happypuppy.mathx_ray.resources.palette_playroom
import com.happypuppy.mathx_ray.resources.palette_sunny_studio
import com.happypuppy.mathx_ray.resources.palette_xray_lab
import com.happypuppy.mathx_ray.resources.parent_gate_app_store_unavailable
import com.happypuppy.mathx_ray.resources.parent_gate_cancel
import com.happypuppy.mathx_ray.resources.parent_gate_equation
import com.happypuppy.mathx_ray.resources.parent_gate_prompt
import com.happypuppy.mathx_ray.resources.parent_gate_prompt_app_store
import com.happypuppy.mathx_ray.resources.parent_gate_prompt_play_store
import com.happypuppy.mathx_ray.resources.parent_gate_store_unavailable
import com.happypuppy.mathx_ray.resources.parent_gate_title
import com.happypuppy.mathx_ray.resources.parent_gate_try_again
import com.happypuppy.mathx_ray.resources.settings_about_row_title
import com.happypuppy.mathx_ray.resources.settings_about_version
import com.happypuppy.mathx_ray.resources.settings_label_color_theme
import com.happypuppy.mathx_ray.resources.settings_label_dynamic_color
import com.happypuppy.mathx_ray.resources.settings_label_number_range
import com.happypuppy.mathx_ray.resources.settings_label_quiz_mode
import com.happypuppy.mathx_ray.resources.settings_label_sound_effects
import com.happypuppy.mathx_ray.resources.settings_label_sound_pack
import com.happypuppy.mathx_ray.resources.settings_label_theme
import com.happypuppy.mathx_ray.resources.settings_practice_help
import com.happypuppy.mathx_ray.resources.settings_quiz_mode_subtitle
import com.happypuppy.mathx_ray.resources.settings_rate_app
import com.happypuppy.mathx_ray.resources.settings_rate_app_ios
import com.happypuppy.mathx_ray.resources.settings_rate_app_subtitle
import com.happypuppy.mathx_ray.resources.settings_rate_app_subtitle_ios
import com.happypuppy.mathx_ray.resources.settings_section_appearance
import com.happypuppy.mathx_ray.resources.settings_section_practice
import com.happypuppy.mathx_ray.resources.settings_section_support
import com.happypuppy.mathx_ray.resources.settings_studio_brand
import com.happypuppy.mathx_ray.resources.sound_pack_arcade
import com.happypuppy.mathx_ray.resources.sound_pack_marimba
import com.happypuppy.mathx_ray.resources.sound_pack_toy_pop
import com.happypuppy.mathx_ray.resources.theme_mode_dark
import com.happypuppy.mathx_ray.resources.theme_mode_light
import com.happypuppy.mathx_ray.resources.theme_mode_system
import com.happypuppy.mathx_ray.resources.happy_puppy_logo_badge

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
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Psychology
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.happypuppy.mathx_ray.audio.LocalSoundPlayer
import com.happypuppy.mathx_ray.domain.ColorPalette
import com.happypuppy.mathx_ray.domain.DigitRange
import com.happypuppy.mathx_ray.domain.PARENT_GATE_MAX_ATTEMPTS
import com.happypuppy.mathx_ray.domain.PARENT_GATE_RETRY_COOLDOWN_MS
import com.happypuppy.mathx_ray.domain.ParentGateChallenge
import com.happypuppy.mathx_ray.domain.SoundPack
import com.happypuppy.mathx_ray.domain.ThemeMode
import com.happypuppy.mathx_ray.domain.generateParentGateChallenge
import com.happypuppy.mathx_ray.platform.PlatformConfig
import com.happypuppy.mathx_ray.platform.rememberAppVersionInfo
import com.happypuppy.mathx_ray.platform.rememberPlatformExternalLinkHandler
import com.happypuppy.mathx_ray.ui.theme.LocalIsDarkTheme
import com.happypuppy.mathx_ray.ui.theme.MathXRayTheme
import com.happypuppy.mathx_ray.ui.theme.PracticeRangeCaption
import com.happypuppy.mathx_ray.ui.theme.colorSchemeFor
import com.happypuppy.mathx_ray.ui.theme.darkModeCardBorder
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

const val PRIVACY_POLICY_URL = "https://guyguy2.github.io/MathXRay/privacy.html"

enum class ParentGateDestination {
    PrivacyPolicy,
    PlayStore,
}

@Composable
private fun ThemeMode.label(): String = when (this) {
    ThemeMode.System -> stringResource(Res.string.theme_mode_system)
    ThemeMode.Light -> stringResource(Res.string.theme_mode_light)
    ThemeMode.Dark -> stringResource(Res.string.theme_mode_dark)
}

@Composable
private fun ColorPalette.label(): String = when (this) {
    ColorPalette.Playroom -> stringResource(Res.string.palette_playroom)
    ColorPalette.XRayLab -> stringResource(Res.string.palette_xray_lab)
    ColorPalette.SunnyStudio -> stringResource(Res.string.palette_sunny_studio)
    ColorPalette.Ocean -> stringResource(Res.string.palette_ocean)
}

@Composable
private fun SoundPack.label(): String = when (this) {
    SoundPack.Marimba -> stringResource(Res.string.sound_pack_marimba)
    SoundPack.Arcade -> stringResource(Res.string.sound_pack_arcade)
    SoundPack.ToyPop -> stringResource(Res.string.sound_pack_toy_pop)
}

@Composable
private fun DigitRange.label(): String = when (this) {
    DigitRange.One -> stringResource(Res.string.digit_range_one)
    DigitRange.Two -> stringResource(Res.string.digit_range_two)
    DigitRange.Three -> stringResource(Res.string.digit_range_three)
}

@Composable
private fun DigitRange.caption(): String = when (this) {
    DigitRange.One -> stringResource(Res.string.digit_range_one_caption)
    DigitRange.Two -> stringResource(Res.string.digit_range_two_caption)
    DigitRange.Three -> stringResource(Res.string.digit_range_three_caption)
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
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val soundPlayer = LocalSoundPlayer.current
    val haptics = LocalHapticFeedback.current
    val externalLinkHandler = rememberPlatformExternalLinkHandler()
    var showRateParentGate by rememberSaveable { mutableStateOf(false) }

    val versionInfo = rememberAppVersionInfo()
    val storeErrorMsg = stringResource(
        if (PlatformConfig.isIos) Res.string.parent_gate_app_store_unavailable
        else Res.string.parent_gate_store_unavailable,
    )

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
                SettingsSection(title = stringResource(Res.string.settings_section_appearance)) {
                    SettingsChoiceGroup(
                        label = stringResource(Res.string.settings_label_theme),
                        options = ThemeMode.entries,
                        selected = themeMode,
                        onSelect = onThemeModeChange,
                    ) { mode, _ ->
                        Text(mode.label())
                    }
                    SettingsDivider()
                    ColorPalettePickerRow(
                        selected = colorPalette,
                        enabled = !dynamicColor || !PlatformConfig.supportsDynamicColor,
                        onSelect = { palette ->
                            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                            onColorPaletteChange(palette)
                        },
                    )
                    if (PlatformConfig.supportsDynamicColor) {
                        SettingsDivider()
                        SettingsSwitchRow(
                            title = stringResource(Res.string.settings_label_dynamic_color),
                            checked = dynamicColor,
                            onCheckedChange = onDynamicColorChange,
                            icon = Icons.Outlined.Palette,
                        )
                    }
                }

                SettingsSection(title = stringResource(Res.string.settings_section_practice)) {
                    SettingsChoiceGroup(
                        label = stringResource(Res.string.settings_label_number_range),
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
                        stringResource(Res.string.settings_practice_help),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        title = stringResource(Res.string.settings_label_quiz_mode),
                        subtitle = stringResource(Res.string.settings_quiz_mode_subtitle),
                        checked = quizMode,
                        onCheckedChange = onQuizModeChange,
                        icon = Icons.Rounded.Psychology,
                    )
                    SettingsDivider()
                    SettingsSwitchRow(
                        title = stringResource(Res.string.settings_label_sound_effects),
                        checked = soundEffects,
                        onCheckedChange = onSoundEffectsChange,
                        icon = if (soundEffects) {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        },
                        iconTint = if (soundEffects) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                    SettingsDivider()
                    SettingsChoiceGroup(
                        label = stringResource(Res.string.settings_label_sound_pack),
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

                SettingsSection(title = stringResource(Res.string.settings_section_support)) {
                    if (PlatformConfig.supportsStoreReview || onOpenRateApp != null) {
                        SettingsActionRow(
                            title = stringResource(
                                if (PlatformConfig.isIos) Res.string.settings_rate_app_ios
                                else Res.string.settings_rate_app,
                            ),
                            subtitle = stringResource(
                                if (PlatformConfig.isIos) Res.string.settings_rate_app_subtitle_ios
                                else Res.string.settings_rate_app_subtitle,
                            ),
                            icon = Icons.Outlined.StarOutline,
                            onClick = { showRateParentGate = true },
                        )
                        SettingsDivider()
                    }
                    SettingsActionRow(
                        title = stringResource(Res.string.settings_about_row_title),
                        subtitle = stringResource(Res.string.settings_about_version, versionInfo),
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
                        painter = painterResource(Res.drawable.happy_puppy_logo_badge),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(64.dp),
                    )
                    Text(
                        text = stringResource(Res.string.settings_studio_brand),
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
                    externalLinkHandler.openStoreReview {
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
    val label = stringResource(Res.string.settings_label_color_theme)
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

private val ParentGateChallengeSaver = listSaver<ParentGateChallenge, Int>(
    save = { listOf(it.left, it.right) + it.choices },
    restore = { saved ->
        ParentGateChallenge(
            left = saved[0],
            right = saved[1],
            choices = saved.drop(2),
        )
    },
)

@Composable
fun ParentGateDialog(
    onPassed: () -> Unit,
    onDismiss: () -> Unit,
    destination: ParentGateDestination = ParentGateDestination.PrivacyPolicy,
    initialChallenge: ParentGateChallenge = remember { generateParentGateChallenge() },
    cooldownMillis: Long = PARENT_GATE_RETRY_COOLDOWN_MS,
    maxAttempts: Int = PARENT_GATE_MAX_ATTEMPTS,
) {
    var challenge by rememberSaveable(stateSaver = ParentGateChallengeSaver) {
        mutableStateOf(initialChallenge)
    }
    var wrongAttempts by rememberSaveable { mutableIntStateOf(0) }
    var coolingDown by remember { mutableStateOf(false) }

    LaunchedEffect(wrongAttempts) {
        if (wrongAttempts > 0 && cooldownMillis > 0L) {
            coolingDown = true
            delay(cooldownMillis)
            coolingDown = false
        }
    }

    val promptRes = if (destination == ParentGateDestination.PlayStore) {
        if (PlatformConfig.isIos) Res.string.parent_gate_prompt_app_store
        else Res.string.parent_gate_prompt_play_store
    } else {
        Res.string.parent_gate_prompt
    }

    val parentDensity = LocalDensity.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            CompositionLocalProvider(LocalDensity provides parentDensity) {
                Text(
                    text = stringResource(Res.string.parent_gate_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        },
        text = {
            CompositionLocalProvider(LocalDensity provides parentDensity) {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = if (wrongAttempts > 0) {
                            stringResource(Res.string.parent_gate_try_again)
                        } else {
                            stringResource(promptRes)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                    Text(
                        text = stringResource(Res.string.parent_gate_equation, challenge.left, challenge.right),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    val stackChoices = LocalDensity.current.fontScale >= 1.5f
                    val choiceButton: @Composable (Int, Modifier) -> Unit = { option, buttonModifier ->
                        FilledTonalButton(
                            onClick = {
                                if (coolingDown) return@FilledTonalButton
                                if (option == challenge.answer) {
                                    onPassed()
                                } else {
                                    val nextWrongAttempts = wrongAttempts + 1
                                    if (nextWrongAttempts >= maxAttempts) {
                                        onDismiss()
                                    } else {
                                        if (cooldownMillis > 0L) {
                                            coolingDown = true
                                        }
                                        wrongAttempts = nextWrongAttempts
                                        challenge = generateParentGateChallenge(
                                            exclude = challenge.left to challenge.right,
                                        )
                                    }
                                }
                            },
                            enabled = !coolingDown,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = buttonModifier.heightIn(min = 48.dp),
                        ) {
                            Text(
                                text = option.toString(),
                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                            )
                        }
                    }
                    if (stackChoices) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            challenge.choices.forEach { option ->
                                choiceButton(option, Modifier.fillMaxWidth())
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        ) {
                            challenge.choices.forEach { option ->
                                choiceButton(option, Modifier.weight(1f))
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
            }
        },
        confirmButton = {},
        dismissButton = {
            CompositionLocalProvider(LocalDensity provides parentDensity) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(Res.string.parent_gate_cancel))
                }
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
    icon: ImageVector? = null,
    iconTint: Color = MaterialTheme.colorScheme.primary,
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
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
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

@Preview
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
