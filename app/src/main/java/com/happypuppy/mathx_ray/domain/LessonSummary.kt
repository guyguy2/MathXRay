package com.happypuppy.mathx_ray.domain

internal enum class MathPlace { Ones, Tens, Hundreds, Thousands }

internal enum class MathOperation { Subtraction, Addition }

internal data class PlaceCalculation(
    val place: MathPlace,
    val left: Int,
    val right: Int,
    val result: Int,
    val carryIn: Int = 0,
    val carryOut: Int = 0,
)

internal data class DigitChange(val place: MathPlace, val crossedOut: Int?, val replacement: Int)

internal data class NumericalSummary(
    val operation: MathOperation,
    val top: Int,
    val bottom: Int,
    val changes: List<DigitChange>,
    val columns: List<PlaceCalculation>,
    val result: Int?,
)

internal data class ProofPlace(
    val place: MathPlace,
    val pieces: Int,
    val regroupedIn: Int = 0,
    val tradedOut: Int = 0,
    val crossedOut: Int = 0,
)

internal data class DrawingSummary(val operation: MathOperation, val places: List<ProofPlace>)

private val Digits.number: Int get() = hundreds * 100 + tens * 10 + ones

internal fun SubtractionDisplayState.numericalSummary(stage: Stage): NumericalSummary {
    val onesSubtracted = stage != Stage.Start && stage != Stage.UngroupOnes && stage != Stage.UngroupHundredsForOnes
    val ones = top.ones + if (ungroupedOnes) 10 else 0
    val tens = if (acrossZero) 9 else currentTens + if (ungroupedTens) 10 else 0
    val hundreds = top.hundreds - if (ungroupedTens) 1 else 0
    val difference = top.number - bottom.number
    val changes = buildList {
        if (acrossZero) {
            if (ungroupedTens) {
                add(DigitChange(MathPlace.Hundreds, top.hundreds, hundreds))
                add(DigitChange(MathPlace.Tens, top.tens, 10))
            }
            if (ungroupedOnes) {
                add(DigitChange(MathPlace.Tens, 10, 9))
                add(DigitChange(MathPlace.Ones, top.ones, ones))
            }
        } else {
            if (ungroupedOnes) {
                add(DigitChange(MathPlace.Tens, top.tens, currentTens))
                add(DigitChange(MathPlace.Ones, top.ones, ones))
            }
            if (ungroupedTens) {
                add(DigitChange(MathPlace.Hundreds, top.hundreds, hundreds))
                // The tens value above the original is crossed out when both trades occur.
                add(DigitChange(MathPlace.Tens, currentTens.takeIf { ungroupedOnes }, tens))
            }
        }
    }
    val columns = buildList {
        if (onesSubtracted) {
            add(PlaceCalculation(MathPlace.Ones, ones, bottom.ones, finalOnes))
        }
        if (showResult && difference >= 10) {
            add(PlaceCalculation(MathPlace.Tens, tens, bottom.tens, finalTens))
        }
        if (showResult && difference >= 100) {
            add(PlaceCalculation(MathPlace.Hundreds, hundreds, bottom.hundreds, finalHundreds))
        }
    }
    return NumericalSummary(
        MathOperation.Subtraction, top.number, bottom.number, changes, columns, difference.takeIf { showResult },
    )
}

internal fun AdditionDisplayState.numericalSummary(): NumericalSummary {
    val columns = buildList {
        if (onesAdded) {
            add(PlaceCalculation(MathPlace.Ones, top.ones, bottom.ones, top.ones + bottom.ones, carryOut = carryOnes))
        }
        if (tensAdded && sum >= 10) {
            add(PlaceCalculation(MathPlace.Tens, top.tens, bottom.tens, top.tens + bottom.tens + carryOnes, carryOnes, carryTens))
        }
        if (hundredsAdded && sum >= 100) {
            add(PlaceCalculation(MathPlace.Hundreds, top.hundreds, bottom.hundreds, top.hundreds + bottom.hundreds + carryTens, carryTens, carryHundreds))
        }
    }
    val allDigitsVisible = when {
        sum < 10 -> onesAdded
        sum < 100 -> tensAdded
        else -> hundredsAdded
    }
    return NumericalSummary(
        MathOperation.Addition, top.number, bottom.number, emptyList(), columns, sum.takeIf { allDigitsVisible },
    )
}

internal fun SubtractionDisplayState.drawingSummary(stage: Stage, range: DigitRange): DrawingSummary {
    val onesSubtracted = stage != Stage.Start && stage != Stage.UngroupOnes && stage != Stage.UngroupHundredsForOnes
    val places = buildList {
        if (range == DigitRange.Three) {
            add(
                ProofPlace(
                    MathPlace.Hundreds, top.hundreds,
                    tradedOut = if (ungroupedTens) 1 else 0,
                    crossedOut = if (showResult) bottom.hundreds else 0,
                ),
            )
        }
        if (range != DigitRange.One) {
            add(
                ProofPlace(
                    MathPlace.Tens, top.tens,
                    regroupedIn = if (ungroupedTens) 10 else 0,
                    tradedOut = if (ungroupedOnes) 1 else 0,
                    crossedOut = if (showResult) bottom.tens else 0,
                ),
            )
        }
        add(
            ProofPlace(
                MathPlace.Ones, top.ones,
                regroupedIn = if (ungroupedOnes) 10 else 0,
                crossedOut = if (onesSubtracted) bottom.ones else 0,
            ),
        )
    }
    return DrawingSummary(MathOperation.Subtraction, places)
}

internal fun AdditionDisplayState.drawingSummary(range: DigitRange): DrawingSummary {
    val hundreds = top.hundreds + bottom.hundreds
    val tens = top.tens + bottom.tens
    val places = buildList {
        if (carriedToThousands > 0) {
            add(ProofPlace(MathPlace.Thousands, 0, regroupedIn = carriedToThousands))
        }
        if (range == DigitRange.Three || hundreds + carriedToHundreds > 0) {
            add(ProofPlace(MathPlace.Hundreds, hundreds, regroupedIn = carriedToHundreds))
        }
        if (range != DigitRange.One || tens + carriedToTens > 0) {
            add(ProofPlace(MathPlace.Tens, tens, regroupedIn = carriedToTens))
        }
        add(ProofPlace(MathPlace.Ones, top.ones + bottom.ones))
    }
    return DrawingSummary(MathOperation.Addition, places)
}
