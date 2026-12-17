package com.happypuppy.mathx_ray.domain

data class AdditionDisplayState(
    val top: Digits,
    val bottom: Digits,
    val carryOnes: Int,
    val carryTens: Int,
    val carryHundreds: Int,
    val finalOnes: Int,
    val finalTens: Int,
    val finalHundreds: Int,
    val finalThousands: Int,
    val onesAdded: Boolean,
    val tensAdded: Boolean,
    val hundredsAdded: Boolean,
    val showResult: Boolean,
) {
    val showCarryToTens: Boolean get() = onesAdded && carryOnes > 0
    val showCarryToHundreds: Boolean get() = tensAdded && carryTens > 0
    val showCarryToThousands: Boolean get() = hundredsAdded && carryHundreds > 0
    val carriedToTens: Int get() = if (onesAdded) carryOnes else 0
    val carriedToHundreds: Int get() = if (tensAdded) carryTens else 0
    val carriedToThousands: Int get() = if (hundredsAdded) carryHundreds else 0
    val sum: Int get() = (top.hundreds * 100 + top.tens * 10 + top.ones) +
        (bottom.hundreds * 100 + bottom.tens * 10 + bottom.ones)
}

fun additionDisplayState(top: Int, bottom: Int, stage: AdditionStage): AdditionDisplayState {
    val a = digits(top)
    val b = digits(bottom)
    val sumOnes = a.ones + b.ones
    val carryOnes = sumOnes / 10
    val sumTens = a.tens + b.tens + carryOnes
    val carryTens = sumTens / 10
    val sumHundreds = a.hundreds + b.hundreds + carryTens
    val carryHundreds = sumHundreds / 10
    return AdditionDisplayState(
        top = a,
        bottom = b,
        carryOnes = carryOnes,
        carryTens = carryTens,
        carryHundreds = carryHundreds,
        finalOnes = sumOnes % 10,
        finalTens = sumTens % 10,
        finalHundreds = sumHundreds % 10,
        finalThousands = carryHundreds,
        onesAdded = stage != AdditionStage.Start,
        tensAdded = stage == AdditionStage.AddTens || stage == AdditionStage.AddHundreds || stage == AdditionStage.Finish,
        hundredsAdded = stage == AdditionStage.AddHundreds || stage == AdditionStage.Finish,
        showResult = stage == AdditionStage.Finish,
    )
}
