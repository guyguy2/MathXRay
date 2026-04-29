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
