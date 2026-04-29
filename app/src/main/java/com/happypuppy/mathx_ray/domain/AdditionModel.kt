package com.happypuppy.mathx_ray.domain

enum class AdditionStage { Start, AddOnes, AddTens, AddHundreds, Finish }

data class AdditionStep(
    val title: String,
    val text: String,
    val action: String,
    val stage: AdditionStage,
    val kind: StepKind,
)

fun generateAdditionSteps(top: Int, bottom: Int, digitRange: DigitRange = DigitRange.Three): List<AdditionStep> {
    require(top in 0..999) { "top must be 0..999, was $top" }
    require(bottom in 0..999) { "bottom must be 0..999, was $bottom" }
    val a = digits(top)
    val b = digits(bottom)

    val sumOnes = a.ones + b.ones
    val carryOnes = sumOnes / 10
    val sumTens = a.tens + b.tens + carryOnes
    val carryTens = sumTens / 10
    val sumHundreds = a.hundreds + b.hundreds + carryTens
    val carryHundreds = sumHundreds / 10

    val showTens = digitRange != DigitRange.One || sumTens > 0
    val showHundreds = digitRange == DigitRange.Three || sumHundreds > 0

    val steps = mutableListOf<AdditionStep>()
    var n = 1

    steps += AdditionStep(
        title = "${n++}. Start: $top + $bottom",
        text = "We stack the numbers and add column by column. We always start on the right with the Ones!",
        action = "Check the Ones",
        stage = AdditionStage.Start,
        kind = StepKind.Start,
    )

    steps += AdditionStep(
        title = "${n++}. Ones: ${a.ones} + ${b.ones} = $sumOnes",
        text = if (carryOnes > 0)
            "$sumOnes is too big for one digit. Write ${sumOnes % 10} in the Ones and carry $carryOnes to the Tens."
        else
            "$sumOnes fits in one digit. Write $sumOnes in the Ones. No carry needed!",
        action = if (showTens) "Check the Tens" else "Finish Addition",
        stage = AdditionStage.AddOnes,
        kind = if (carryOnes > 0) StepKind.Regroup else StepKind.Compute,
    )

    if (showTens) {
        steps += AdditionStep(
            title = "${n++}. Tens: ${a.tens} + ${b.tens}${if (carryOnes > 0) " + $carryOnes" else ""} = $sumTens",
            text = if (carryTens > 0)
                "$sumTens is too big for one digit. Write ${sumTens % 10} in the Tens and carry $carryTens to the Hundreds."
            else
                "$sumTens fits in one digit. Write $sumTens in the Tens. No carry needed!",
            action = if (showHundreds) "Check the Hundreds" else "Finish Addition",
            stage = AdditionStage.AddTens,
            kind = if (carryTens > 0) StepKind.Regroup else StepKind.Compute,
        )
    }

    if (showHundreds) {
        steps += AdditionStep(
            title = "${n++}. Hundreds: ${a.hundreds} + ${b.hundreds}${if (carryTens > 0) " + $carryTens" else ""} = $sumHundreds",
            text = if (carryHundreds > 0)
                "$sumHundreds is too big for one digit. Write ${sumHundreds % 10} in the Hundreds and carry $carryHundreds to the Thousands."
            else
                "$sumHundreds fits in one digit. Write $sumHundreds in the Hundreds. No carry needed!",
            action = "Finish Addition",
            stage = AdditionStage.AddHundreds,
            kind = if (carryHundreds > 0) StepKind.Regroup else StepKind.Compute,
        )
    }

    steps += AdditionStep(
        title = "${n++}. Done: $top + $bottom = ${top + bottom}",
        text = "Read the answer from left to right: ${top + bottom}.",
        action = "Start Over",
        stage = AdditionStage.Finish,
        kind = StepKind.Finish,
    )

    return steps
}
