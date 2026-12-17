package com.happypuppy.mathx_ray.ui.components

/** Hard cap on typed digits; the app never handles numbers above 999. */
private const val MAX_TYPED_DIGITS = 3

/**
 * Outcome of sanitizing one keystroke in a [NumField].
 *
 * @property text what the field should display.
 * @property value the number to commit to the caller, or null while the text is an
 *   intermediate state (empty, or below [min]) that must not replace the current problem yet.
 * @property clamped true when the typed number exceeded the maximum and was pulled down to it.
 */
internal data class NumFieldEdit(val text: String, val value: Int?, val clamped: Boolean)

/**
 * Keeps digits only, caps the length, and clamps values above [max]. Values below [min]
 * (including empty text) are allowed as intermediate input so the user can delete and
 * retype a number; they are only enforced by [commitNumFieldInput] when focus leaves.
 */
internal fun sanitizeNumFieldInput(raw: String, min: Int, max: Int): NumFieldEdit {
    val digits = raw.filter { it.isDigit() }.take(MAX_TYPED_DIGITS)
    if (digits.isEmpty()) return NumFieldEdit(text = "", value = null, clamped = false)
    val n = digits.toInt()
    return when {
        n > max -> NumFieldEdit(text = max.toString(), value = max, clamped = true)
        n < min -> NumFieldEdit(text = digits, value = null, clamped = false)
        else -> NumFieldEdit(text = digits, value = n, clamped = false)
    }
}

/**
 * Value to commit when the field loses focus: the typed number clamped into [min]..[max],
 * or [fallback] (the current value) when nothing parseable was typed.
 */
internal fun commitNumFieldInput(text: String, min: Int, max: Int, fallback: Int): Int =
    (text.toIntOrNull() ?: fallback).coerceIn(min, max)
