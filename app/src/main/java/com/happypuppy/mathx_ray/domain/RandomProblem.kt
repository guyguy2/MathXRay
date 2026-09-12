package com.happypuppy.mathx_ray.domain

import kotlin.random.Random

private const val MAX_TRIES = 20

fun randomSubtractionProblem(range: DigitRange, random: Random = Random.Default): Pair<Int, Int> {
    repeat(MAX_TRIES) {
        val t = random.nextInt(range.min, range.max + 1)
        if (t == 0) return@repeat
        val b = random.nextInt(0, t + 1)
        if (b == t) return@repeat
        if (range == DigitRange.One) {
            if (b > 0) return t to b
            return@repeat
        }
        val td = digits(t)
        val bd = digits(b)
        val needsOnesUngroup = td.ones < bd.ones
        val curTens = if (needsOnesUngroup) td.tens - 1 else td.tens
        val needsTensUngroup = curTens < bd.tens
        if (needsOnesUngroup || needsTensUngroup) return t to b
    }
    val t = random.nextInt(range.min, range.max + 1)
    val b = if (t > 0) random.nextInt(0, t) else 0
    return t to b
}

fun randomAdditionProblem(range: DigitRange, random: Random = Random.Default): Pair<Int, Int> {
    val secondaryMin = (range.min / 10).coerceAtLeast(1)
    repeat(MAX_TRIES) {
        val a = random.nextInt(range.min, range.max + 1)
        val b = random.nextInt(secondaryMin, range.max + 1)
        val ad = digits(a)
        val bd = digits(b)
        val sumOnes = ad.ones + bd.ones
        val sumTens = ad.tens + bd.tens + sumOnes / 10
        val carries = sumOnes >= 10 || sumTens >= 10
        val (top, bottom) = if (random.nextBoolean()) a to b else b to a
        if (range == DigitRange.One) return top to bottom
        if (carries) return top to bottom
    }
    val a = random.nextInt(range.min, range.max + 1)
    val b = random.nextInt(secondaryMin, range.max + 1)
    return if (random.nextBoolean()) a to b else b to a
}

/**
 * Keeps the current subtraction problem when it fits [range]; otherwise draws a fresh
 * instructive one. Clamping the old operands instead would collapse them to degenerate
 * problems such as 9 - 9 or 99 - 99.
 */
fun fitSubtractionToRange(top: Int, bottom: Int, range: DigitRange, random: Random = Random.Default): Pair<Int, Int> =
    if (top in range.min..range.max && bottom in 0..top) top to bottom else randomSubtractionProblem(range, random)

/** Addition counterpart of [fitSubtractionToRange]; the smaller addend may sit below [DigitRange.min]. */
fun fitAdditionToRange(top: Int, bottom: Int, range: DigitRange, random: Random = Random.Default): Pair<Int, Int> =
    if (top in range.min..range.max && bottom in 0..range.max) top to bottom else randomAdditionProblem(range, random)
