package com.happypuppy.mathx_ray.ui.theme

import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.core.graphics.drawable.toDrawable
import android.graphics.Color as AndroidColor

internal val LocalReducedMotion = staticCompositionLocalOf { false }

// Same values as androidx.activity's default navigation bar scrims for enableEdgeToEdge().
// These are const val ints, which the compiler inlines at use sites, so this file's static
// initializer never calls android.graphics.Color.argb(). That call throws "not mocked" in JVM
// unit tests, and the tests load this file to read the color schemes. Do not turn these into
// non-const vals built with Color.argb().
private const val NavigationBarLightScrim = 0xE6FFFFFF.toInt()
private const val NavigationBarDarkScrim = 0x801B1B1B.toInt()

internal val LightColorScheme = lightColorScheme(
    primary = Indigo600,
    onPrimary = Color.White,
    primaryContainer = Indigo100,
    onPrimaryContainer = Indigo700,
    secondary = Emerald500,
    onSecondary = Slate900,
    tertiary = Orange700,
    onTertiary = Color.White,
    background = Slate50,
    onBackground = Slate900,
    surface = Color.White,
    onSurface = Slate800,
    surfaceVariant = Slate100,
    onSurfaceVariant = LightOnSurfaceVariantSlate,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = LightSurfaceLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceHigh,
    surfaceContainerHighest = LightSurfaceHighest,
    outline = Slate300,
    outlineVariant = Slate200,
    error = LightErrorRed,
    onError = Color.White,
)

internal val DarkColorScheme = darkColorScheme(
    primary = DarkPrimaryIndigo,
    onPrimary = Color.White,
    primaryContainer = Indigo700,
    onPrimaryContainer = Indigo100,
    secondary = Emerald500,
    onSecondary = Color.Black,
    tertiary = Orange500,
    onTertiary = Color.Black,
    background = Slate900,
    onBackground = Slate50,
    surface = Slate800,
    onSurface = Slate50,
    surfaceVariant = Slate700,
    onSurfaceVariant = Slate300,
    surfaceContainerLowest = DarkSurfaceLowest,
    surfaceContainerLow = DarkSurfaceLow,
    surfaceContainer = Slate800,
    surfaceContainerHigh = DarkSurfaceHigh,
    surfaceContainerHighest = Slate700,
    outline = Slate600,
    outlineVariant = Slate700,
    error = Red400,
    onError = Color.Black,
)

@Composable
fun MathXRayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val view = LocalView.current
    val activity = LocalActivity.current as? ComponentActivity
    if (!view.isInEditMode && activity != null) {
        val windowBackground = colorScheme.background.toArgb()
        // The in-app Light/Dark override can differ from the system setting, so the bar icon
        // style, the navigation scrim and the window background all follow darkTheme here.
        DisposableEffect(activity, darkTheme, windowBackground) {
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
            activity.window.setBackgroundDrawable(windowBackground.toDrawable())
            onDispose {}
        }
    }
    val context = LocalContext.current
    val isInspection = LocalInspectionMode.current
    val reducedMotion = remember(context, isInspection) {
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
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors
    CompositionLocalProvider(
        LocalExtendedColors provides extendedColors,
        LocalReducedMotion provides reducedMotion,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = MathShapes,
            content = content,
        )
    }
}
