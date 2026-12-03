package com.happypuppy.mathx_ray.domain

enum class ThemeMode(val token: String) {
    System("system"),
    Light("light"),
    Dark("dark");

    companion object {
        fun fromToken(token: String?): ThemeMode =
            entries.firstOrNull { it.token == token } ?: System
    }
}

enum class DigitRange(val max: Int, val min: Int, val token: String) {
    One(9, 1, "one"),
    Two(99, 10, "two"),
    Three(999, 100, "three");

    companion object {
        fun fromToken(token: String?): DigitRange =
            entries.firstOrNull { it.token == token } ?: Three
    }
}

enum class ColorPalette(val token: String) {
    Playroom("playroom"),
    XRayLab("xray_lab"),
    SunnyStudio("sunny_studio"),
    Ocean("ocean");

    companion object {
        fun fromToken(token: String?): ColorPalette =
            entries.firstOrNull { it.token == token } ?: Playroom
    }
}

enum class SoundPack(val token: String) {
    Marimba("marimba"),
    Arcade("arcade"),
    ToyPop("toy_pop");

    companion object {
        fun fromToken(token: String?): SoundPack =
            entries.firstOrNull { it.token == token } ?: Marimba
    }
}
