package com.happypuppy.mathx_ray.domain

enum class Stage { Start, UngroupOnes, SubtractOnes, UngroupTens, Finish }

data class SubtractionStep(
    val title: String,
    val text: String,
    val action: String,
    val stage: Stage,
)

data class Digits(val hundreds: Int, val tens: Int, val ones: Int)

fun digits(n: Int): Digits = Digits(
    hundreds = n / 100,
    tens = (n % 100) / 10,
    ones = n % 10,
)

fun generateSteps(top: Int, bottom: Int): List<SubtractionStep> {
    require(top in 0..999) { "top must be 0..999, was $top" }
    require(bottom in 0..top) { "bottom must be 0..top ($top), was $bottom" }
    val t = digits(top)
    val b = digits(bottom)
    val steps = mutableListOf(
        SubtractionStep(
            title = "1. Start: $top - $bottom",
            text = "We draw the top number: ${t.hundreds} Hundreds, ${t.tens} Tens, and ${t.ones} Ones. We always start on the right with the Ones!",
            action = "Check the Ones",
            stage = Stage.Start,
        )
    )
    var currentT = t.tens
    if (t.ones < b.ones) {
        steps += SubtractionStep(
            title = "2. Ones: More on the Floor!",
            text = "${t.ones} is smaller than ${b.ones}. We need to go 'next door' to the Tens and ungroup one stick.",
            action = "Ungroup Tens",
            stage = Stage.UngroupOnes,
        )
        steps += SubtractionStep(
            title = "3. Trade Tens for Ones",
            text = "Cross out 1 Ten and add 10 dots to the Ones. Now you have ${t.ones + 10} dots. ${t.ones + 10} - ${b.ones} = ${t.ones + 10 - b.ones}.",
            action = "Check the Tens",
            stage = Stage.SubtractOnes,
        )
        currentT -= 1
    } else {
        steps += SubtractionStep(
            title = "2. Ones: Plenty of Pieces",
            text = "We have ${t.ones} ones and only need to take away ${b.ones}. ${t.ones} - ${b.ones} = ${t.ones - b.ones}. No ungrouping needed!",
            action = "Check the Tens",
            stage = Stage.SubtractOnes,
        )
    }
    if (currentT < b.tens) {
        steps += SubtractionStep(
            title = "4. Tens: More on the Floor?",
            text = "$currentT tens is not enough to take away ${b.tens}. Go to the Hundreds!",
            action = "Ungroup Hundreds",
            stage = Stage.UngroupTens,
        )
        steps += SubtractionStep(
            title = "5. Trade Hundreds for Tens",
            text = "Cross out 1 Hundred and add 10 sticks to the Tens place. Now you have ${currentT + 10} tens. ${currentT + 10} - ${b.tens} = ${currentT + 10 - b.tens}.",
            action = "Finish Subtraction",
            stage = Stage.Finish,
        )
    } else {
        steps += SubtractionStep(
            title = "4. Tens: Plenty of Pieces",
            text = "We have enough tens to subtract ${b.tens}. $currentT - ${b.tens} = ${currentT - b.tens}.",
            action = "Finish Subtraction",
            stage = Stage.Finish,
        )
    }
    return steps
}
