package com.happypuppy.mathx_ray.platform

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import com.happypuppy.mathx_ray.audio.LessonTtsSpeaker
import com.happypuppy.mathx_ray.audio.SoundPlayer
import com.happypuppy.mathx_ray.data.SettingsRepository
import com.happypuppy.mathx_ray.domain.SoundPack
import com.happypuppy.mathx_ray.domain.ThemeMode

interface ExternalLinkHandler {
    fun openUrl(url: String, onError: () -> Unit)
    fun openStoreReview(onError: () -> Unit)
}

expect object PlatformConfig {
    val isIos: Boolean
    val supportsDynamicColor: Boolean
    val supportsStoreReview: Boolean
}

expect fun logWarning(tag: String, message: String, throwable: Throwable? = null)

@Composable
expect fun rememberPlatformSettingsRepository(): SettingsRepository

@Composable
expect fun rememberPlatformSoundPlayer(
    soundPackProvider: () -> SoundPack,
    isEnabled: () -> Boolean,
): SoundPlayer

@Composable
expect fun rememberPlatformTtsSpeaker(): LessonTtsSpeaker

@Composable
expect fun rememberAppVersionInfo(): String

@Composable
expect fun rememberPlatformExternalLinkHandler(): ExternalLinkHandler

@Composable
expect fun platformDynamicColorScheme(darkTheme: Boolean): ColorScheme?

@Composable
expect fun rememberReducedMotionEnabled(): Boolean

@Composable
expect fun ApplyPlatformThemeSideEffects(
    themeMode: ThemeMode?,
    darkTheme: Boolean,
    backgroundArgb: Int,
)

@Composable
expect fun PlatformBackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
)
