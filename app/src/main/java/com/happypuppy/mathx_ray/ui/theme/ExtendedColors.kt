package com.happypuppy.mathx_ray.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
internal data class PieceColors(val fill: Color, val outline: Color)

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
)

internal val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }
