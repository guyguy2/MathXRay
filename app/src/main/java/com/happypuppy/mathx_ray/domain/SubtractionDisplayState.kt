package com.happypuppy.mathx_ray.domain

data class SubtractionDisplayState(
    val top: Digits,
    val bottom: Digits,
    val needsUngroupOnes: Boolean,
    val acrossZero: Boolean,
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
    val acrossZero = needsUngroupOnes && t.tens == 0
    val ungroupedOnes = needsUngroupOnes &&
        stage != Stage.Start &&
        stage != Stage.UngroupOnes &&
        stage != Stage.UngroupHundredsForOnes
    val currentTens = when {
        acrossZero -> 9
        needsUngroupOnes -> t.tens - 1
        else -> t.tens
    }
    val needsUngroupTens = acrossZero || currentTens < b.tens
    val ungroupedTens = when {
        acrossZero -> stage == Stage.UngroupHundredsForOnes || stage == Stage.SubtractOnes || stage == Stage.Finish
        else -> needsUngroupTens && stage == Stage.Finish
    }
    val showResult = stage == Stage.Finish
    val finalOnes = if (needsUngroupOnes) t.ones + 10 - b.ones else t.ones - b.ones
    val finalTens = when {
        acrossZero -> 9 - b.tens
        needsUngroupTens -> currentTens + 10 - b.tens
        else -> currentTens - b.tens
    }
    val finalHundreds = if (needsUngroupTens) t.hundreds - 1 - b.hundreds else t.hundreds - b.hundreds
    return SubtractionDisplayState(
        top = t,
        bottom = b,
        needsUngroupOnes = needsUngroupOnes,
        acrossZero = acrossZero,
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

/** The first original tens stick is the one traded away for ten ones (when not borrowing across zero). */
fun SubtractionDisplayState.isTenStickTraded(index: Int): Boolean = !acrossZero && ungroupedOnes && index == 0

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

/** When borrowing across zero, the first of the 10 borrowed tens sticks is traded to the ones place. */
fun SubtractionDisplayState.isBorrowedTenStickTraded(index: Int): Boolean =
    acrossZero && ungroupedOnes && index == 0

/**
 * Whether the [index]-th borrowed tens stick (0..9) is crossed out during subtraction.
 * Across zero, stick 0 was traded to ones, so sticks 1..bottom.tens are subtracted.
 */
fun SubtractionDisplayState.isBorrowedTenStickSubtracted(index: Int): Boolean {
    if (!showResult) return false
    val firstAvailable = if (acrossZero && ungroupedOnes) 1 else 0
    return index >= firstAvailable && index < firstAvailable + bottom.tens
}
