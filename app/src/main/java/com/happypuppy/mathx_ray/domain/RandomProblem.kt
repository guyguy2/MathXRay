package com.happypuppy.mathx_ray.domain

import kotlin.random.Random

private const val MAX_TRIES = 20

enum class SubtractionChallenge(val minRange: DigitRange) {
    NoRegroup(DigitRange.One),
    BorrowOnce(DigitRange.Two),
    DoubleRegroup(DigitRange.Three),
    AcrossZero(DigitRange.Three);

    fun isAvailableIn(range: DigitRange): Boolean = range.ordinal >= minRange.ordinal
}

enum class AdditionChallenge(val minRange: DigitRange) {
    NoCarry(DigitRange.One),
    CarryOnce(DigitRange.One),
    DoubleCarry(DigitRange.Two),
    CarryToThousand(DigitRange.Three);

    fun isAvailableIn(range: DigitRange): Boolean = range.ordinal >= minRange.ordinal
}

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

fun challengeSubtractionProblem(
    challenge: SubtractionChallenge,
    range: DigitRange,
    random: Random = Random.Default,
): Pair<Int, Int> {
    val effectiveRange = if (range.ordinal >= challenge.minRange.ordinal) range else challenge.minRange
    return when (challenge) {
        SubtractionChallenge.NoRegroup -> when (effectiveRange) {
            DigitRange.One -> {
                val t = random.nextInt(2, 10)
                val b = random.nextInt(1, t)
                t to b
            }
            DigitRange.Two -> {
                val tT = random.nextInt(2, 10)
                val bT = random.nextInt(1, tT)
                val tO = random.nextInt(1, 10)
                val bO = random.nextInt(0, tO + 1)
                (tT * 10 + tO) to (bT * 10 + bO)
            }
            DigitRange.Three -> {
                val tH = random.nextInt(2, 10)
                val bH = random.nextInt(1, tH)
                val tT = random.nextInt(1, 10)
                val bT = random.nextInt(0, tT + 1)
                val tO = random.nextInt(1, 10)
                val bO = random.nextInt(0, tO + 1)
                (tH * 100 + tT * 10 + tO) to (bH * 100 + bT * 10 + bO)
            }
        }
        SubtractionChallenge.BorrowOnce -> when (effectiveRange) {
            DigitRange.One, DigitRange.Two -> {
                val tT = random.nextInt(2, 10)
                val bT = random.nextInt(1, tT)
                val tO = random.nextInt(0, 9)
                val bO = random.nextInt(tO + 1, 10)
                (tT * 10 + tO) to (bT * 10 + bO)
            }
            DigitRange.Three -> if (random.nextBoolean()) {
                // Borrow in Ones only
                val tH = random.nextInt(2, 10)
                val bH = random.nextInt(1, tH + 1)
                val tT = random.nextInt(2, 10)
                val bT = random.nextInt(1, tT)
                val tO = random.nextInt(0, 9)
                val bO = random.nextInt(tO + 1, 10)
                (tH * 100 + tT * 10 + tO) to (bH * 100 + bT * 10 + bO)
            } else {
                // Borrow in Tens only
                val tH = random.nextInt(2, 10)
                val bH = random.nextInt(1, tH)
                val tT = random.nextInt(0, 9)
                val bT = random.nextInt(tT + 1, 10)
                val tO = random.nextInt(1, 10)
                val bO = random.nextInt(0, tO + 1)
                (tH * 100 + tT * 10 + tO) to (bH * 100 + bT * 10 + bO)
            }
        }
        SubtractionChallenge.DoubleRegroup -> {
            val tH = random.nextInt(2, 10)
            val bH = random.nextInt(1, tH)
            val tT = random.nextInt(1, 9)
            val bT = random.nextInt(tT, 10)
            val tO = random.nextInt(0, 9)
            val bO = random.nextInt(tO + 1, 10)
            (tH * 100 + tT * 10 + tO) to (bH * 100 + bT * 10 + bO)
        }
        SubtractionChallenge.AcrossZero -> {
            val tH = random.nextInt(2, 10)
            val bH = random.nextInt(1, tH)
            val bT = random.nextInt(1, 10)
            val tO = random.nextInt(0, 9)
            val bO = random.nextInt(tO + 1, 10)
            (tH * 100 + tO) to (bH * 100 + bT * 10 + bO)
        }
    }
}

fun challengeAdditionProblem(
    challenge: AdditionChallenge,
    range: DigitRange,
    random: Random = Random.Default,
): Pair<Int, Int> {
    val effectiveRange = if (range.ordinal >= challenge.minRange.ordinal) range else challenge.minRange
    return when (challenge) {
        AdditionChallenge.NoCarry -> when (effectiveRange) {
            DigitRange.One -> {
                val a = random.nextInt(1, 9)
                val b = random.nextInt(1, 10 - a)
                a to b
            }
            DigitRange.Two -> {
                val aT = random.nextInt(1, 9)
                val bT = random.nextInt(1, 10 - aT)
                val aO = random.nextInt(1, 9)
                val bO = random.nextInt(1, 10 - aO)
                (aT * 10 + aO) to (bT * 10 + bO)
            }
            DigitRange.Three -> {
                val aH = random.nextInt(1, 9)
                val bH = random.nextInt(1, 10 - aH)
                val aT = random.nextInt(1, 9)
                val bT = random.nextInt(1, 10 - aT)
                val aO = random.nextInt(1, 9)
                val bO = random.nextInt(1, 10 - aO)
                (aH * 100 + aT * 10 + aO) to (bH * 100 + bT * 10 + bO)
            }
        }
        AdditionChallenge.CarryOnce -> when (effectiveRange) {
            DigitRange.One -> {
                val a = random.nextInt(2, 10)
                val b = random.nextInt(10 - a, 10)
                a to b
            }
            DigitRange.Two -> {
                val aT = random.nextInt(1, 8)
                val bT = random.nextInt(1, 9 - aT)
                val aO = random.nextInt(2, 10)
                val bO = random.nextInt(10 - aO, 10)
                (aT * 10 + aO) to (bT * 10 + bO)
            }
            DigitRange.Three -> if (random.nextBoolean()) {
                // Carry from Ones to Tens only
                val aH = random.nextInt(1, 9)
                val bH = random.nextInt(1, 10 - aH)
                val aT = random.nextInt(1, 8)
                val bT = random.nextInt(1, 9 - aT)
                val aO = random.nextInt(2, 10)
                val bO = random.nextInt(10 - aO, 10)
                (aH * 100 + aT * 10 + aO) to (bH * 100 + bT * 10 + bO)
            } else {
                // Carry from Tens to Hundreds only
                val aH = random.nextInt(1, 8)
                val bH = random.nextInt(1, 9 - aH)
                val aT = random.nextInt(2, 10)
                val bT = random.nextInt(10 - aT, 10)
                val aO = random.nextInt(1, 9)
                val bO = random.nextInt(1, 10 - aO)
                (aH * 100 + aT * 10 + aO) to (bH * 100 + bT * 10 + bO)
            }
        }
        AdditionChallenge.DoubleCarry -> when (effectiveRange) {
            DigitRange.One, DigitRange.Two -> {
                val aO = random.nextInt(2, 10)
                val bO = random.nextInt(10 - aO, 10)
                val aT = random.nextInt(1, 10)
                val bT = random.nextInt((9 - aT).coerceAtLeast(1), 10)
                (aT * 10 + aO) to (bT * 10 + bO)
            }
            DigitRange.Three -> {
                val aO = random.nextInt(2, 10)
                val bO = random.nextInt(10 - aO, 10)
                val aT = random.nextInt(1, 10)
                val bT = random.nextInt((9 - aT).coerceAtLeast(1), 10)
                val aH = random.nextInt(1, 8)
                val bH = random.nextInt(1, 9 - aH)
                (aH * 100 + aT * 10 + aO) to (bH * 100 + bT * 10 + bO)
            }
        }
        AdditionChallenge.CarryToThousand -> {
            val aO = random.nextInt(2, 10)
            val bO = random.nextInt(10 - aO, 10)
            val aT = random.nextInt(1, 10)
            val bT = random.nextInt((9 - aT).coerceAtLeast(1), 10)
            val aH = random.nextInt(2, 10)
            val bH = random.nextInt((9 - aH).coerceAtLeast(1), 10)
            (aH * 100 + aT * 10 + aO) to (bH * 100 + bT * 10 + bO)
        }
    }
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
