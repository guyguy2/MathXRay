package com.happypuppy.mathx_ray.domain

data class SubtractionDisplayState(
    val top: Digits,
    val bottom: Digits,
    val needsUngroupOnes: Boolean,
    val ungroupedOnes: Boolean,
    val currentTens: Int,
    val needsUngroupTens: Boolean,
    val ungroupedTens: Boolean,
    val showResult: Boolean,
    val finalOnes: Int,
    val finalTens: Int,
    val finalHundreds: Int,
)

fun subtractionDisplayState(top: Int, bottom: Int, stage: Stage): SubtractionDisplayState {
    val t = digits(top)
    val b = digits(bottom)
    val needsUngroupOnes = t.ones < b.ones
    val ungroupedOnes = needsUngroupOnes && stage != Stage.Start && stage != Stage.UngroupOnes
    val currentTens = if (needsUngroupOnes) t.tens - 1 else t.tens
    val needsUngroupTens = currentTens < b.tens
    val ungroupedTens = needsUngroupTens && stage == Stage.Finish
    val showResult = stage == Stage.Finish
    val finalOnes = if (needsUngroupOnes) t.ones + 10 - b.ones else t.ones - b.ones
    val finalTens = if (needsUngroupTens) currentTens + 10 - b.tens else currentTens - b.tens
    val finalHundreds = if (needsUngroupTens) t.hundreds - 1 - b.hundreds else t.hundreds - b.hundreds
    return SubtractionDisplayState(
        top = t,
        bottom = b,
        needsUngroupOnes = needsUngroupOnes,
        ungroupedOnes = ungroupedOnes,
        currentTens = currentTens,
        needsUngroupTens = needsUngroupTens,
        ungroupedTens = ungroupedTens,
        showResult = showResult,
        finalOnes = finalOnes,
        finalTens = finalTens,
        finalHundreds = finalHundreds,
    )
}

/** The first original tens stick is the one traded away for ten ones. */
fun SubtractionDisplayState.isTenStickTraded(index: Int): Boolean = ungroupedOnes && index == 0

/**
 * Whether the [index]-th original tens stick is crossed out. Only the sticks left after any
 * trade are subtracted from, and when the tens themselves must be ungrouped the subtraction
 * is drawn against the ten borrowed sticks instead.
 */
fun SubtractionDisplayState.isTenStickSubtracted(index: Int): Boolean {
    if (!showResult || needsUngroupTens || isTenStickTraded(index)) return false
    val firstAvailable = if (ungroupedOnes) 1 else 0
    return index < firstAvailable + bottom.tens
}
