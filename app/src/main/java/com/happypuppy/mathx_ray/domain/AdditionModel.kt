package com.happypuppy.mathx_ray.domain

enum class AdditionStage { Start, AddOnes, AddTens, AddHundreds, Finish }

sealed interface AdditionInstruction {
    data class Start(val top: Int, val bottom: Int) : AdditionInstruction

    data class Column(val place: Place, val left: Int, val right: Int, val carryIn: Int = 0) : AdditionInstruction {
        enum class Place { Ones, Tens, Hundreds }

        val total: Int get() = left + right + carryIn
        val carryOut: Int get() = total / 10
        val writtenDigit: Int get() = total % 10
    }

    data class Finish(val top: Int, val bottom: Int) : AdditionInstruction {
        val sum: Int get() = top + bottom
    }
}

data class AdditionStep(
    val instruction: AdditionInstruction,
    val action: LessonAction,
    val stage: AdditionStage,
    val kind: StepKind,
)

fun generateAdditionSteps(top: Int, bottom: Int, digitRange: DigitRange = DigitRange.Three): List<AdditionStep> {
    require(top in 0..999) { "top must be 0..999, was $top" }
    require(bottom in 0..999) { "bottom must be 0..999, was $bottom" }
    val a = digits(top)
    val b = digits(bottom)

    val ones = AdditionInstruction.Column(AdditionInstruction.Column.Place.Ones, a.ones, b.ones)
    val tens = AdditionInstruction.Column(AdditionInstruction.Column.Place.Tens, a.tens, b.tens, ones.carryOut)
    val hundreds = AdditionInstruction.Column(
        AdditionInstruction.Column.Place.Hundreds, a.hundreds, b.hundreds, tens.carryOut,
    )
    val showTens = digitRange != DigitRange.One || tens.total > 0
    val showHundreds = digitRange == DigitRange.Three || hundreds.total > 0

    return buildList {
        add(
            AdditionStep(
                instruction = AdditionInstruction.Start(top, bottom),
                action = LessonAction.CheckOnes,
                stage = AdditionStage.Start,
                kind = StepKind.Start,
            )
        )
        add(
            columnStep(
                ones,
                AdditionStage.AddOnes,
                if (showTens) LessonAction.CheckTens else LessonAction.FinishAddition,
            )
        )
        if (showTens) {
            add(
                columnStep(
                    tens,
                    AdditionStage.AddTens,
                    if (showHundreds) LessonAction.CheckHundreds else LessonAction.FinishAddition,
                )
            )
        }
        if (showHundreds) {
            add(columnStep(hundreds, AdditionStage.AddHundreds, LessonAction.FinishAddition))
        }
        add(
            AdditionStep(
                instruction = AdditionInstruction.Finish(top, bottom),
                action = LessonAction.StartOver,
                stage = AdditionStage.Finish,
                kind = StepKind.Finish,
            )
        )
    }
}

private fun columnStep(
    instruction: AdditionInstruction.Column,
    stage: AdditionStage,
    action: LessonAction,
): AdditionStep = AdditionStep(
    instruction = instruction,
    action = action,
    stage = stage,
    kind = if (instruction.carryOut > 0) StepKind.Regroup else StepKind.Compute,
)
