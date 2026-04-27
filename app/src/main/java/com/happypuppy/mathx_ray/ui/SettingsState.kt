package com.happypuppy.mathx_ray.ui

enum class ThemeMode(val label: String) {
    System("System"),
    Light("Light"),
    Dark("Dark"),
}

enum class DigitRange(val label: String, val max: Int, val min: Int) {
    One("1-digit", 9, 1),
    Two("2-digit", 99, 10),
    Three("3-digit", 999, 100),
}
