package com.happypuppy.mathx_ray.platform

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.happypuppy.mathx_ray.audio.IosLessonTtsSpeaker
import com.happypuppy.mathx_ray.audio.IosSoundPlayer
import com.happypuppy.mathx_ray.audio.LessonTtsSpeaker
import com.happypuppy.mathx_ray.audio.SoundPlayer
import com.happypuppy.mathx_ray.data.SettingsRepository
import com.happypuppy.mathx_ray.data.iosSettingsDataStore
import com.happypuppy.mathx_ray.domain.SoundPack
import com.happypuppy.mathx_ray.domain.ThemeMode
import platform.Foundation.NSBundle
import platform.Foundation.NSLog
import platform.Foundation.NSURL
import platform.StoreKit.SKStoreReviewController
import platform.UIKit.UIAccessibilityIsReduceMotionEnabled
import platform.UIKit.UIApplication
import platform.UIKit.UISceneActivationStateForegroundActive
import platform.UIKit.UIUserInterfaceStyle
import platform.UIKit.UIWindow
import platform.UIKit.UIWindowScene

private const val APPLE_APP_ID = ""

actual object PlatformConfig {
    actual val isIos: Boolean = true
    actual val supportsDynamicColor: Boolean = false
}

actual fun logWarning(tag: String, message: String, throwable: Throwable?) {
    if (throwable != null) {
        NSLog("WARN [%s]: %s (%s)", tag, message, throwable.message ?: throwable.toString())
    } else {
        NSLog("WARN [%s]: %s", tag, message)
    }
}

@Composable
actual fun rememberPlatformSettingsRepository(): SettingsRepository = remember {
    SettingsRepository(iosSettingsDataStore())
}

@Composable
actual fun rememberPlatformSoundPlayer(
    soundPackProvider: () -> SoundPack,
    isEnabled: () -> Boolean,
): SoundPlayer = remember {
    IosSoundPlayer(
        soundPackProvider = soundPackProvider,
        isEnabled = isEnabled,
    )
}

@Composable
actual fun rememberPlatformTtsSpeaker(): LessonTtsSpeaker = remember {
    IosLessonTtsSpeaker()
}

@Composable
actual fun rememberAppVersionInfo(): String = remember {
    val info = NSBundle.mainBundle.infoDictionary
    val versionName = (info?.get("CFBundleShortVersionString") as? String)?.takeIf { it.isNotBlank() } ?: "1.1.1"
    val versionCode = (info?.get("CFBundleVersion") as? String)?.takeIf { it.isNotBlank() } ?: "3"
    "$versionName ($versionCode)"
}

@Composable
actual fun rememberPlatformExternalLinkHandler(): ExternalLinkHandler = remember {
    object : ExternalLinkHandler {
        override fun openUrl(url: String, onError: () -> Unit) {
            val nsUrl = NSURL.URLWithString(url)
            if (nsUrl == null) {
                onError()
                return
            }
            UIApplication.sharedApplication.openURL(
                url = nsUrl,
                options = emptyMap<Any?, Any?>(),
                completionHandler = { opened ->
                    if (!opened) onError()
                },
            )
        }

        override fun openStoreReview(onError: () -> Unit) {
            if (APPLE_APP_ID.isNotBlank()) {
                openUrl("https://apps.apple.com/app/id$APPLE_APP_ID?action=write-review", onError)
                return
            }
            val activeScene = UIApplication.sharedApplication.connectedScenes
                .filterIsInstance<UIWindowScene>()
                .firstOrNull { it.activationState == UISceneActivationStateForegroundActive }
                ?: UIApplication.sharedApplication.connectedScenes
                    .filterIsInstance<UIWindowScene>()
                    .firstOrNull()
            if (activeScene != null) {
                SKStoreReviewController.requestReviewInScene(activeScene)
            } else {
                onError()
            }
        }
    }
}

@Composable
actual fun platformDynamicColorScheme(darkTheme: Boolean): ColorScheme? = null

@Composable
actual fun rememberReducedMotionEnabled(): Boolean = remember {
    UIAccessibilityIsReduceMotionEnabled()
}

@Composable
actual fun ApplyPlatformThemeSideEffects(
    themeMode: ThemeMode?,
    darkTheme: Boolean,
    backgroundArgb: Int,
) {
    LaunchedEffect(themeMode) {
        val style = when (themeMode) {
            ThemeMode.Light -> UIUserInterfaceStyle.UIUserInterfaceStyleLight
            ThemeMode.Dark -> UIUserInterfaceStyle.UIUserInterfaceStyleDark
            ThemeMode.System, null -> UIUserInterfaceStyle.UIUserInterfaceStyleUnspecified
        }
        UIApplication.sharedApplication.connectedScenes
            .filterIsInstance<UIWindowScene>()
            .flatMap { it.windows.filterIsInstance<UIWindow>() }
            .forEach { window ->
                window.overrideUserInterfaceStyle = style
            }
    }
}

@Composable
actual fun PlatformBackHandler(
    enabled: Boolean,
    onBack: () -> Unit,
) {
    // iOS uses visible in-screen navigation chrome rather than a hardware back button.
}
