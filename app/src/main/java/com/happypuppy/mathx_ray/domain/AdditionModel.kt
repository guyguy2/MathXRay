package com.happypuppy.mathx_ray.domain

enum class AdditionStage { Start, AddOnes, AddTens, AddHundreds, Finish }

data class AdditionStep(
    val title: String,
    val text: String,
    val action: String,
    val stage: AdditionStage,
)

fun generateAdditionSteps(top: Int, bottom: Int): List<AdditionStep> {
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

    val steps = mutableListOf<AdditionStep>()

    steps += AdditionStep(
        title = "1. Start: $top + $bottom",
        text = "We stack the numbers and add column by column. We always start on the right with the Ones!",
        action = "Check the Ones",
        stage = AdditionStage.Start,
    )

    steps += AdditionStep(
        title = "2. Ones: ${a.ones} + ${b.ones} = $sumOnes",
        text = if (carryOnes > 0)
            "$sumOnes is too big for one digit. Write ${sumOnes % 10} in the Ones and carry $carryOnes to the Tens."
        else
            "$sumOnes fits in one digit. Write $sumOnes in the Ones. No carry needed!",
        action = "Check the Tens",
        stage = AdditionStage.AddOnes,
    )

    steps += AdditionStep(
        title = "3. Tens: ${a.tens} + ${b.tens}${if (carryOnes > 0) " + $carryOnes" else ""} = $sumTens",
        text = if (carryTens > 0)
            "$sumTens is too big for one digit. Write ${sumTens % 10} in the Tens and carry $carryTens to the Hundreds."
        else
            "$sumTens fits in one digit. Write $sumTens in the Tens. No carry needed!",
        action = "Check the Hundreds",
        stage = AdditionStage.AddTens,
    )

    steps += AdditionStep(
        title = "4. Hundreds: ${a.hundreds} + ${b.hundreds}${if (carryTens > 0) " + $carryTens" else ""} = $sumHundreds",
        text = if (carryHundreds > 0)
            "$sumHundreds is too big for one digit. Write ${sumHundreds % 10} in the Hundreds and carry $carryHundreds to the Thousands."
        else
            "$sumHundreds fits in one digit. Write $sumHundreds in the Hundreds. No carry needed!",
        action = "Finish Addition",
        stage = AdditionStage.AddHundreds,
    )

    steps += AdditionStep(
        title = "5. Done: $top + $bottom = ${top + bottom}",
        text = "Read the answer from left to right: ${top + bottom}.",
        action = "Start Over",
        stage = AdditionStage.Finish,
    )

    return steps
}
