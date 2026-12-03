package com.happypuppy.mathx_ray.ui.theme

import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toDrawable
import com.happypuppy.mathx_ray.domain.ColorPalette
import android.graphics.Color as AndroidColor

internal val LocalReducedMotion = staticCompositionLocalOf { false }
internal val LocalIsDarkTheme = staticCompositionLocalOf { false }

private const val NavigationBarLightScrim = 0xE6FFFFFF.toInt()
private const val NavigationBarDarkScrim = 0x801B1B1B.toInt()

// Playroom (Canonical brand scheme)
internal val LightColorScheme = lightColorScheme(
    primary = Indigo600,
    onPrimary = Color.White,
    primaryContainer = Indigo100,
    onPrimaryContainer = Indigo700,
    secondary = Emerald500,
    onSecondary = Slate900,
    secondaryContainer = Emerald100,
    onSecondaryContainer = Emerald900,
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
    secondaryContainer = Emerald800,
    onSecondaryContainer = Emerald100,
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

internal val XRayLabLightColorScheme = lightColorScheme(
    primary = XRayCyan700,
    onPrimary = Color.White,
    primaryContainer = XRayCyan100,
    onPrimaryContainer = XRayCyan800,
    secondary = XRayViolet600,
    onSecondary = Color.White,
    secondaryContainer = XRayViolet100,
    onSecondaryContainer = XRayViolet900,
    tertiary = Orange700,
    onTertiary = Color.White,
    background = Color(0xFFF4F9FE),
    onBackground = Color(0xFF0C192C),
    surface = Color.White,
    onSurface = Color(0xFF0F223D),
    surfaceVariant = Color(0xFFEBF3FA),
    onSurfaceVariant = Color(0xFF41556E),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF5FAFF),
    surfaceContainer = Color(0xFFEBF4FC),
    surfaceContainerHigh = Color(0xFFE0ECF7),
    surfaceContainerHighest = Color(0xFFD4E4F2),
    outline = Color(0xFFB8CCE0),
    outlineVariant = Color(0xFFD4E2EF),
    error = LightErrorRed,
    onError = Color.White,
)

internal val XRayLabDarkColorScheme = darkColorScheme(
    primary = XRayCyan400,
    onPrimary = XRayCyan950,
    primaryContainer = XRayCyan900,
    onPrimaryContainer = XRayCyan100,
    secondary = XRayViolet400,
    onSecondary = XRayViolet950,
    secondaryContainer = XRayViolet900,
    onSecondaryContainer = XRayViolet100,
    tertiary = XRayOrange400,
    onTertiary = XRayOrange950,
    background = Color(0xFF081221),
    onBackground = Color(0xFFF0F7FF),
    surface = Color(0xFF0F1D32),
    onSurface = Color(0xFFF0F7FF),
    surfaceVariant = Color(0xFF1C2E47),
    onSurfaceVariant = Color(0xFFCBD9EB),
    surfaceContainerLowest = Color(0xFF060E1A),
    surfaceContainerLow = Color(0xFF0D1A2D),
    surfaceContainer = Color(0xFF15253D),
    surfaceContainerHigh = Color(0xFF1E314D),
    surfaceContainerHighest = Color(0xFF283E5E),
    outline = Color(0xFF435A7A),
    outlineVariant = Color(0xFF2B3F5E),
    error = Red400,
    onError = Color.Black,
)

internal val SunnyStudioLightColorScheme = lightColorScheme(
    primary = SunnyTeal700,
    onPrimary = Color.White,
    primaryContainer = SunnyTeal100,
    onPrimaryContainer = SunnyTeal800,
    secondary = SunnyAmber700,
    onSecondary = Color.White,
    secondaryContainer = SunnyAmber100,
    onSecondaryContainer = SunnyAmber900,
    tertiary = Orange700,
    onTertiary = Color.White,
    background = Color(0xFFFFFDF7),
    onBackground = Color(0xFF1F1B16),
    surface = Color.White,
    onSurface = Color(0xFF29231B),
    surfaceVariant = Color(0xFFFAF3E6),
    onSurfaceVariant = Color(0xFF5C5142),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFCF8EE),
    surfaceContainer = Color(0xFFF7F0E0),
    surfaceContainerHigh = Color(0xFFEFE6D1),
    surfaceContainerHighest = Color(0xFFE6DBC2),
    outline = Color(0xFFD4C8B0),
    outlineVariant = Color(0xFFE8DEC8),
    error = LightErrorRed,
    onError = Color.White,
)

internal val SunnyStudioDarkColorScheme = darkColorScheme(
    primary = SunnyTeal400,
    onPrimary = SunnyTeal950,
    primaryContainer = SunnyTeal800,
    onPrimaryContainer = SunnyTeal100,
    secondary = Gold400,
    onSecondary = SunnyAmber950,
    secondaryContainer = SunnyAmber900,
    onSecondaryContainer = SunnyAmber100,
    tertiary = XRayOrange400,
    onTertiary = XRayOrange950,
    background = Color(0xFF161410),
    onBackground = Color(0xFFFAF5EB),
    surface = Color(0xFF211D17),
    onSurface = Color(0xFFFAF5EB),
    surfaceVariant = Color(0xFF363026),
    onSurfaceVariant = Color(0xFFDED4C3),
    surfaceContainerLowest = Color(0xFF110F0C),
    surfaceContainerLow = Color(0xFF1B1813),
    surfaceContainer = Color(0xFF25201A),
    surfaceContainerHigh = Color(0xFF302A22),
    surfaceContainerHighest = Color(0xFF3C352B),
    outline = Color(0xFF635A4C),
    outlineVariant = Color(0xFF423B31),
    error = Red400,
    onError = Color.Black,
)

internal val OceanLightColorScheme = lightColorScheme(
    primary = Blue700,
    onPrimary = Color.White,
    primaryContainer = OceanBlue100,
    onPrimaryContainer = OceanBlue800,
    secondary = SunnyTeal700,
    onSecondary = Color.White,
    secondaryContainer = SunnyTeal100,
    onSecondaryContainer = SunnyTeal800,
    tertiary = Orange700,
    onTertiary = Color.White,
    background = Color(0xFFF4F9FF),
    onBackground = Color(0xFF0E1B33),
    surface = Color.White,
    onSurface = Color(0xFF122340),
    surfaceVariant = Color(0xFFEAF2FC),
    onSurfaceVariant = Color(0xFF445978),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF4F9FF),
    surfaceContainer = Color(0xFFE9F2FC),
    surfaceContainerHigh = Color(0xFFDCEAF9),
    surfaceContainerHighest = Color(0xFFCEE1F5),
    outline = Color(0xFFB6CBE4),
    outlineVariant = Color(0xFFD2E1F2),
    error = LightErrorRed,
    onError = Color.White,
)

internal val OceanDarkColorScheme = darkColorScheme(
    primary = Blue400,
    onPrimary = OceanBlue950,
    primaryContainer = OceanBlue900,
    onPrimaryContainer = OceanBlue100,
    secondary = SunnyTeal400,
    onSecondary = SunnyTeal950,
    secondaryContainer = SunnyTeal800,
    onSecondaryContainer = SunnyTeal100,
    tertiary = XRayOrange400,
    onTertiary = XRayOrange950,
    background = Color(0xFF081326),
    onBackground = Color(0xFFEFF6FF),
    surface = Color(0xFF0F1E38),
    onSurface = Color(0xFFEFF6FF),
    surfaceVariant = Color(0xFF1C3052),
    onSurfaceVariant = Color(0xFFCBD9EE),
    surfaceContainerLowest = Color(0xFF050D1C),
    surfaceContainerLow = Color(0xFF0D1A31),
    surfaceContainer = Color(0xFF152542),
    surfaceContainerHigh = Color(0xFF1E3254),
    surfaceContainerHighest = Color(0xFF283F66),
    outline = Color(0xFF465E85),
    outlineVariant = Color(0xFF2B4063),
    error = Red400,
    onError = Color.Black,
)

internal fun colorSchemeFor(palette: ColorPalette, darkTheme: Boolean): ColorScheme = when (palette) {
    ColorPalette.Playroom -> if (darkTheme) DarkColorScheme else LightColorScheme
    ColorPalette.XRayLab -> if (darkTheme) XRayLabDarkColorScheme else XRayLabLightColorScheme
    ColorPalette.SunnyStudio -> if (darkTheme) SunnyStudioDarkColorScheme else SunnyStudioLightColorScheme
    ColorPalette.Ocean -> if (darkTheme) OceanDarkColorScheme else OceanLightColorScheme
}

@Composable
@ReadOnlyComposable
internal fun darkModeCardBorder(): BorderStroke? =
    if (LocalIsDarkTheme.current) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null

@Composable
fun MathXRayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    colorPalette: ColorPalette = ColorPalette.Playroom,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> colorSchemeFor(colorPalette, darkTheme)
    }
    val view = LocalView.current
    val activity = LocalActivity.current as? ComponentActivity
    if (!view.isInEditMode && activity != null) {
        val windowBackground = colorScheme.background.toArgb()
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
    val extendedColors = extendedColorsFor(colorPalette, darkTheme)
    CompositionLocalProvider(
        LocalExtendedColors provides extendedColors,
        LocalReducedMotion provides reducedMotion,
        LocalIsDarkTheme provides darkTheme,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = MathShapes,
            content = content,
        )
    }
}
