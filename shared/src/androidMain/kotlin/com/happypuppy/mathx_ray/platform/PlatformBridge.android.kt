package com.happypuppy.mathx_ray.platform

import android.app.UiModeManager
import android.graphics.Color as AndroidColor
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.core.graphics.drawable.toDrawable
import com.happypuppy.mathx_ray.audio.AndroidLessonTtsSpeaker
import com.happypuppy.mathx_ray.audio.AndroidSoundPlayer
import com.happypuppy.mathx_ray.audio.LessonTtsSpeaker
import com.happypuppy.mathx_ray.audio.SoundPlayer
import com.happypuppy.mathx_ray.data.SettingsRepository
import com.happypuppy.mathx_ray.domain.SoundPack
import com.happypuppy.mathx_ray.domain.ThemeMode
import com.happypuppy.mathx_ray.util.AppVersionInfo
import com.happypuppy.mathx_ray.util.ExternalLinkLauncher

private const val NavigationBarLightScrim = 0xE6FFFFFF.toInt()
private const val NavigationBarDarkScrim = 0x801B1B1B.toInt()

actual object PlatformConfig {
    actual val isIos: Boolean = false
    actual val supportsDynamicColor: Boolean = true
    actual val supportsStoreReview: Boolean = true
}

actual fun logWarning(tag: String, message: String, throwable: Throwable?) {
    if (throwable != null) {
        Log.w(tag, message, throwable)
    } else {
        Log.w(tag, message)
    }
}

@Composable
actual fun rememberPlatformSettingsRepository(): SettingsRepository {
    val context = LocalContext.current
    return remember(context) { SettingsRepository(context.applicationContext) }
}

@Composable
actual fun rememberPlatformSoundPlayer(
    soundPackProvider: () -> SoundPack,
    isEnabled: () -> Boolean,
): SoundPlayer = remember {
    AndroidSoundPlayer(
        soundPackProvider = soundPackProvider,
        isEnabled = isEnabled,
    )
}

@Composable
actual fun rememberPlatformTtsSpeaker(): LessonTtsSpeaker {
    val context = LocalContext.current
    return remember(context) { AndroidLessonTtsSpeaker(context) }
}

@Composable
actual fun rememberAppVersionInfo(): String {
    val context = LocalContext.current
    return remember(context) { AppVersionInfo.getFullVersionInfo(context) }
}

@Composable
actual fun rememberPlatformExternalLinkHandler(): ExternalLinkHandler {
    val context = LocalContext.current
    return remember(context) {
        object : ExternalLinkHandler {
            override fun openUrl(url: String, onError: () -> Unit) {
                ExternalLinkLauncher.openUrl(context, url, onError)
            }

            override fun openStoreReview(onError: () -> Unit) {
                ExternalLinkLauncher.openPlayStore(context = context, onError = onError)
            }
        }
    }
}

@Composable
actual fun platformDynamicColorScheme(darkTheme: Boolean): ColorScheme? {
    val context = LocalContext.current
    return if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
}

@Composable
actual fun rememberReducedMotionEnabled(): Boolean {
    val context = LocalContext.current
    val isInspection = LocalInspectionMode.current
    return remember(context, isInspection) {
        if (isInspection) {
            false
        } else {
            runCatching {
                Settings.Global.getFloat(
                    context.contentResolver,
                    Settings.Global.ANIMATOR_DURATION_SCALE,
                    1f,
                ) == 0f
            }.getOrDefault(false)
        }
    }
}

@Composable
actual fun ApplyPlatformThemeSideEffects(
    themeMode: ThemeMode?,
    darkTheme: Boolean,
    backgroundArgb: Int,
) {
    val context = LocalContext.current
    val view = LocalView.current
    val activity = LocalActivity.current as? ComponentActivity
    if (!view.isInEditMode && activity != null) {
        DisposableEffect(activity, darkTheme, backgroundArgb) {
            activity.enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.auto(
                    AndroidColor.TRANSPARENT,
                    AndroidColor.TRANSPARENT,
                ) { darkTheme },
                navigationBarStyle = SystemBarStyle.auto(
                    NavigationBarLightScrim,
                    NavigationBarDarkScrim,
                ) { darkTheme },
            )
            activity.window.setBackgroundDrawable(backgroundArgb.toDrawable())
            onDispose {}
        }
    }
    LaunchedEffect(themeMode) {
        val nightMode = when (themeMode) {
            ThemeMode.System -> UiModeManager.MODE_NIGHT_AUTO
            ThemeMode.Light -> UiModeManager.MODE_NIGHT_NO
            ThemeMode.Dark -> UiModeManager.MODE_NIGHT_YES
            null -> return@LaunchedEffect
        }
        context.getSystemService(UiModeManager::class.java)?.setApplicationNightMode(nightMode)
    }
}

@Composable
actual fun PlatformBackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
) {
    BackHandler(enabled = enabled, onBack = onBack)
}
