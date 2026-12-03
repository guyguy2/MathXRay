package com.happypuppy.mathx_ray.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.happypuppy.mathx_ray.domain.ColorPalette
import com.happypuppy.mathx_ray.domain.MathPlace

@Immutable
internal data class PieceColors(val fill: Color, val outline: Color)

@Immutable
internal data class PlaceAccentColors(
    val thousands: Color,
    val hundreds: Color,
    val tens: Color,
    val ones: Color,
) {
    fun forPlace(place: MathPlace): Color = when (place) {
        MathPlace.Thousands -> thousands
        MathPlace.Hundreds -> hundreds
        MathPlace.Tens -> tens
        MathPlace.Ones -> ones
    }
}

@Immutable
internal data class ExtendedColors(
    val thousands: PieceColors,
    val hundreds: PieceColors,
    val tens: PieceColors,
    val borrowedTens: PieceColors,
    val ones: PieceColors,
    val borrowedOnes: PieceColors,
    val carriedOutline: Color,
    val pieceStrike: Color,
    val digitStrike: Color,
    val placeAccent: PlaceAccentColors,
)

internal val LightExtendedColors = ExtendedColors(
    thousands = PieceColors(Indigo500, Indigo700),
    hundreds = PieceColors(Blue400, Blue600),
    tens = PieceColors(Emerald500, Emerald700),
    borrowedTens = PieceColors(Emerald300, Emerald700),
    ones = PieceColors(Orange500, Orange700),
    borrowedOnes = PieceColors(Orange300, Orange700),
    carriedOutline = Indigo700,
    pieceStrike = Red900,
    digitStrike = Red500,
    placeAccent = PlaceAccentColors(
        thousands = Indigo700,
        hundreds = Blue700,
        tens = Emerald700,
        ones = Orange700,
    ),
)

internal val DarkExtendedColors = ExtendedColors(
    thousands = PieceColors(Color(0xFFA5B4FC), Indigo700),
    hundreds = PieceColors(Color(0xFF93C5FD), Color(0xFF1E3A8A)),
    tens = PieceColors(Color(0xFF34D399), Color(0xFF064E3B)),
    borrowedTens = PieceColors(Color(0xFFA7F3D0), Color(0xFF064E3B)),
    ones = PieceColors(Orange300, Color(0xFF7C2D12)),
    borrowedOnes = PieceColors(Color(0xFFFFEDD5), Color(0xFF7C2D12)),
    carriedOutline = Color(0xFF312E81),
    pieceStrike = Red900,
    digitStrike = Red400,
    placeAccent = PlaceAccentColors(
        thousands = Color(0xFFA5B4FC),
        hundreds = Color(0xFF93C5FD),
        tens = Color(0xFF6EE7B7),
        ones = Orange300,
    ),
)

private val XRayLabLightExtended = LightExtendedColors.copy(
    thousands = PieceColors(XRayViolet600, XRayViolet900),
    hundreds = PieceColors(Color(0xFF38BDF8), XRayCyan800),
    tens = PieceColors(Color(0xFF14B8A6), SunnyTeal800),
    borrowedTens = PieceColors(Color(0xFF5EEAD4), SunnyTeal800),
    placeAccent = PlaceAccentColors(
        thousands = XRayViolet600,
        hundreds = XRayCyan700,
        tens = SunnyTeal700,
        ones = Orange700,
    ),
)

private val XRayLabDarkExtended = DarkExtendedColors.copy(
    thousands = PieceColors(XRayViolet400, XRayViolet900),
    hundreds = PieceColors(XRayCyan400, XRayCyan900),
    tens = PieceColors(SunnyTeal400, SunnyTeal800),
    borrowedTens = PieceColors(Color(0xFF99F6E4), SunnyTeal800),
    placeAccent = PlaceAccentColors(
        thousands = XRayViolet400,
        hundreds = XRayCyan400,
        tens = SunnyTeal400,
        ones = XRayOrange400,
    ),
)

private val SunnyStudioLightExtended = LightExtendedColors.copy(
    thousands = PieceColors(Color(0xFFEA580C), Color(0xFF9A3412)),
    hundreds = PieceColors(SunnyTeal400, SunnyTeal800),
    tens = PieceColors(Gold400, SunnyAmber900),
    borrowedTens = PieceColors(Color(0xFFFDE68A), SunnyAmber900),
    ones = PieceColors(Color(0xFFF43F5E), Color(0xFF9F1239)),
    borrowedOnes = PieceColors(Color(0xFFFDA4AF), Color(0xFF9F1239)),
    carriedOutline = SunnyTeal800,
    placeAccent = PlaceAccentColors(
        thousands = Orange700,
        hundreds = SunnyTeal700,
        tens = SunnyAmber700,
        ones = Color(0xFFBE123C),
    ),
)

private val SunnyStudioDarkExtended = DarkExtendedColors.copy(
    thousands = PieceColors(XRayOrange400, Color(0xFF7C2D12)),
    hundreds = PieceColors(SunnyTeal400, SunnyTeal800),
    tens = PieceColors(Gold400, SunnyAmber900),
    borrowedTens = PieceColors(Color(0xFFFDE68A), SunnyAmber900),
    ones = PieceColors(Color(0xFFFDA4AF), Color(0xFF881337)),
    borrowedOnes = PieceColors(Color(0xFFFFE4E6), Color(0xFF881337)),
    placeAccent = PlaceAccentColors(
        thousands = XRayOrange400,
        hundreds = SunnyTeal400,
        tens = Gold400,
        ones = Color(0xFFFDA4AF),
    ),
)

private val OceanLightExtended = LightExtendedColors.copy(
    thousands = PieceColors(Blue600, OceanBlue900),
    hundreds = PieceColors(Color(0xFF38BDF8), XRayCyan800),
    tens = PieceColors(Color(0xFF14B8A6), SunnyTeal800),
    borrowedTens = PieceColors(Color(0xFF99F6E4), SunnyTeal800),
    placeAccent = PlaceAccentColors(
        thousands = Blue700,
        hundreds = XRayCyan700,
        tens = SunnyTeal700,
        ones = Orange700,
    ),
)

private val OceanDarkExtended = DarkExtendedColors.copy(
    thousands = PieceColors(Blue400, OceanBlue900),
    hundreds = PieceColors(XRayCyan400, XRayCyan900),
    tens = PieceColors(SunnyTeal400, SunnyTeal800),
    borrowedTens = PieceColors(Color(0xFF99F6E4), SunnyTeal800),
    placeAccent = PlaceAccentColors(
        thousands = Color(0xFF93C5FD),
        hundreds = XRayCyan400,
        tens = SunnyTeal400,
        ones = Orange300,
    ),
)

internal fun extendedColorsFor(palette: ColorPalette, darkTheme: Boolean): ExtendedColors = when (palette) {
    ColorPalette.Playroom -> if (darkTheme) DarkExtendedColors else LightExtendedColors
    ColorPalette.XRayLab -> if (darkTheme) XRayLabDarkExtended else XRayLabLightExtended
    ColorPalette.SunnyStudio -> if (darkTheme) SunnyStudioDarkExtended else SunnyStudioLightExtended
    ColorPalette.Ocean -> if (darkTheme) OceanDarkExtended else OceanLightExtended
}

internal val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }
