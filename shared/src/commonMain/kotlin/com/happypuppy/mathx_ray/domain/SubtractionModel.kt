package com.happypuppy.mathx_ray.domain

enum class Stage { Start, UngroupOnes, UngroupHundredsForOnes, SubtractOnes, UngroupTens, Finish }

sealed interface SubtractionInstruction {
    data class Start(val top: Int, val bottom: Int, val range: DigitRange) : SubtractionInstruction {
        val topDigits: Digits get() = digits(top)
    }

    data class NeedOnes(val available: Int, val removed: Int) : SubtractionInstruction
    data class NeedOnesAcrossZero(val available: Int, val removed: Int) : SubtractionInstruction
    data object TradeHundredsForOnes : SubtractionInstruction
    data class NeedTens(val available: Int, val removed: Int) : SubtractionInstruction

    data class SubtractOnes(val available: Int, val removed: Int, val regrouped: Boolean) : SubtractionInstruction {
        val remainder: Int get() = available - removed
    }

    data class SubtractTens(val available: Int, val removed: Int, val regrouped: Boolean) : SubtractionInstruction {
        val remainder: Int get() = available - removed
    }
}

data class SubtractionStep(
    val instruction: SubtractionInstruction,
    val action: LessonAction,
    val stage: Stage,
    val kind: StepKind,
)

data class Digits(val hundreds: Int, val tens: Int, val ones: Int)

fun digits(n: Int): Digits = Digits(
    hundreds = n / 100,
    tens = (n % 100) / 10,
    ones = n % 10,
)

fun generateSteps(top: Int, bottom: Int, digitRange: DigitRange = DigitRange.Three): List<SubtractionStep> {
    require(top in 0..999) { "top must be 0..999, was $top" }
    require(bottom in 0..top) { "bottom must be 0..top ($top), was $bottom" }
    val t = digits(top)
    val b = digits(bottom)
    val steps = mutableListOf(
        SubtractionStep(
            instruction = SubtractionInstruction.Start(top, bottom, digitRange),
            action = LessonAction.CheckOnes,
            stage = Stage.Start,
            kind = StepKind.Start,
        )
    )
    val regroupOnes = t.ones < b.ones
    val acrossZero = regroupOnes && t.tens == 0
    if (acrossZero) {
        steps += SubtractionStep(
            instruction = SubtractionInstruction.NeedOnesAcrossZero(t.ones, b.ones),
            action = LessonAction.UngroupHundreds,
            stage = Stage.UngroupOnes,
            kind = StepKind.Regroup,
        )
        steps += SubtractionStep(
            instruction = SubtractionInstruction.TradeHundredsForOnes,
            action = LessonAction.UngroupTens,
            stage = Stage.UngroupHundredsForOnes,
            kind = StepKind.Regroup,
        )
        steps += SubtractionStep(
            instruction = SubtractionInstruction.SubtractOnes(t.ones + 10, b.ones, regrouped = true),
            action = LessonAction.CheckTens,
            stage = Stage.SubtractOnes,
            kind = StepKind.Compute,
        )
        steps += SubtractionStep(
            instruction = SubtractionInstruction.SubtractTens(9, b.tens, regrouped = false),
            action = LessonAction.FinishSubtraction,
            stage = Stage.Finish,
            kind = StepKind.Finish,
        )
        return steps
    }
    if (regroupOnes) {
        steps += SubtractionStep(
            instruction = SubtractionInstruction.NeedOnes(t.ones, b.ones),
            action = LessonAction.UngroupTens,
            stage = Stage.UngroupOnes,
            kind = StepKind.Regroup,
        )
    }
    val availableOnes = t.ones + if (regroupOnes) 10 else 0
    val onesOnly = digitRange == DigitRange.One
    steps += SubtractionStep(
        instruction = SubtractionInstruction.SubtractOnes(availableOnes, b.ones, regroupOnes),
        action = if (onesOnly) LessonAction.FinishSubtraction else LessonAction.CheckTens,
        stage = if (onesOnly) Stage.Finish else Stage.SubtractOnes,
        kind = if (onesOnly) StepKind.Finish else StepKind.Compute,
    )
    if (onesOnly) return steps

    val currentT = t.tens - if (regroupOnes) 1 else 0
    val regroupTens = currentT < b.tens
    if (regroupTens) {
        steps += SubtractionStep(
            instruction = SubtractionInstruction.NeedTens(currentT, b.tens),
            action = LessonAction.UngroupHundreds,
            stage = Stage.UngroupTens,
            kind = StepKind.Regroup,
        )
    }
    val availableTens = currentT + if (regroupTens) 10 else 0
    steps += SubtractionStep(
        instruction = SubtractionInstruction.SubtractTens(availableTens, b.tens, regroupTens),
        action = LessonAction.FinishSubtraction,
        stage = Stage.Finish,
        kind = StepKind.Finish,
    )
    return steps
}
