package com.happypuppy.mathx_ray.domain

enum class Stage { Start, UngroupOnes, SubtractOnes, UngroupTens, Finish }

data class SubtractionStep(
    val title: String,
    val text: String,
    val action: String,
    val stage: Stage,
    val kind: StepKind,
)

data class Digits(val hundreds: Int, val tens: Int, val ones: Int)

fun digits(n: Int): Digits = Digits(
    hundreds = n / 100,
    tens = (n % 100) / 10,
    ones = n % 10,
)

private fun describeTopNumber(t: Digits, range: DigitRange): String {
    val parts = mutableListOf<String>()
    if (range == DigitRange.Three) parts += "${t.hundreds} Hundreds"
    if (range != DigitRange.One) parts += "${t.tens} Tens"
    parts += "${t.ones} Ones"
    return when (parts.size) {
        1 -> parts[0]
        2 -> "${parts[0]} and ${parts[1]}"
        else -> "${parts[0]}, ${parts[1]}, and ${parts[2]}"
    }
}

fun generateSteps(top: Int, bottom: Int, digitRange: DigitRange = DigitRange.Three): List<SubtractionStep> {
    require(top in 0..999) { "top must be 0..999, was $top" }
    require(bottom in 0..top) { "bottom must be 0..top ($top), was $bottom" }
    val t = digits(top)
    val b = digits(bottom)
    var n = 1
    val steps = mutableListOf(
        SubtractionStep(
            title = "${n++}. Start: $top - $bottom",
            text = "We draw the top number: ${describeTopNumber(t, digitRange)}. We always start on the right with the Ones!",
            action = "Check the Ones",
            stage = Stage.Start,
            kind = StepKind.Start,
        )
    )
    var currentT = t.tens
    if (t.ones < b.ones) {
        steps += SubtractionStep(
            title = "${n++}. Ones: More on the Floor!",
            text = "${t.ones} is smaller than ${b.ones}. We need to go 'next door' to the Tens and ungroup one stick.",
            action = "Ungroup Tens",
            stage = Stage.UngroupOnes,
            kind = StepKind.Regroup,
        )
        steps += SubtractionStep(
            title = "${n++}. Trade Tens for Ones",
            text = "Cross out 1 Ten and add 10 dots to the Ones. Now you have ${t.ones + 10} dots. ${t.ones + 10} - ${b.ones} = ${t.ones + 10 - b.ones}.",
            action = "Check the Tens",
            stage = Stage.SubtractOnes,
            kind = StepKind.Compute,
        )
        currentT -= 1
    } else {
        steps += SubtractionStep(
            title = "${n++}. Ones: Plenty of Pieces",
            text = "We have ${t.ones} ones and only need to take away ${b.ones}. ${t.ones} - ${b.ones} = ${t.ones - b.ones}. No ungrouping needed!",
            action = "Check the Tens",
            stage = Stage.SubtractOnes,
            kind = StepKind.Compute,
        )
    }
    if (digitRange == DigitRange.One) {
        steps[steps.lastIndex] = steps.last().copy(action = "Finish Subtraction", stage = Stage.Finish, kind = StepKind.Finish)
        return steps
    }
    if (currentT < b.tens) {
        steps += SubtractionStep(
            title = "${n++}. Tens: More on the Floor?",
            text = "$currentT tens is not enough to take away ${b.tens}. Go to the Hundreds!",
            action = "Ungroup Hundreds",
            stage = Stage.UngroupTens,
            kind = StepKind.Regroup,
        )
        steps += SubtractionStep(
            title = "${n++}. Trade Hundreds for Tens",
            text = "Cross out 1 Hundred and add 10 sticks to the Tens place. Now you have ${currentT + 10} tens. ${currentT + 10} - ${b.tens} = ${currentT + 10 - b.tens}.",
            action = "Finish Subtraction",
            stage = Stage.Finish,
            kind = StepKind.Finish,
        )
    } else {
        steps += SubtractionStep(
            title = "${n++}. Tens: Plenty of Pieces",
            text = "We have enough tens to subtract ${b.tens}. $currentT - ${b.tens} = ${currentT - b.tens}.",
            action = "Finish Subtraction",
            stage = Stage.Finish,
            kind = StepKind.Finish,
        )
    }
    return steps
}
