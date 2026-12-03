package com.happypuppy.mathx_ray.domain

import kotlin.random.Random

/**
 * Pure domain description of a "Try It!" quiz question for a lesson step.
 */
internal sealed interface QuizQuestion {
    /** Binary regroup question on a subtraction check/borrow step. */
    data class RegroupChoice(
        val place: MathPlace,
        val topDigit: Int,
        val bottomDigit: Int,
        val needsRegroup: Boolean,
    ) : QuizQuestion

    /** Numeric calculation question for a single column result. */
    data class ColumnResult(
        val operation: MathOperation,
        val place: MathPlace,
        val available: Int,
        val operand: Int,
        val carryIn: Int = 0,
        val answerDigit: Int,
        val isCarryOut: Boolean = false,
    ) : QuizQuestion
}

internal enum class QuizOptionLabel {
    GoNextDoor,
    PlentyHere,
}

internal data class QuizOption(
    val id: Int,
    val numericValue: Int? = null,
    val choiceLabel: QuizOptionLabel? = null,
    val isCorrect: Boolean,
)

internal data class QuizPrompt(
    val question: QuizQuestion,
    val options: List<QuizOption>,
)

internal fun quizPromptFor(
    step: SubtractionStep,
    state: SubtractionDisplayState,
    seed: Int = step.stage.ordinal * 31 + state.top.ones * 7 + state.bottom.ones,
): QuizPrompt? {
    return when (val instr = step.instruction) {
        is SubtractionInstruction.Start -> null
        is SubtractionInstruction.NeedOnes -> regroupPrompt(
            place = MathPlace.Ones,
            topDigit = instr.available,
            bottomDigit = instr.removed,
            needsRegroup = true,
        )
        is SubtractionInstruction.NeedOnesAcrossZero -> regroupPrompt(
            place = MathPlace.Ones,
            topDigit = instr.available,
            bottomDigit = instr.removed,
            needsRegroup = true,
        )
        is SubtractionInstruction.TradeHundredsForOnes -> regroupPrompt(
            place = MathPlace.Tens,
            topDigit = 0,
            bottomDigit = 1,
            needsRegroup = true,
        )
        is SubtractionInstruction.NeedTens -> regroupPrompt(
            place = MathPlace.Tens,
            topDigit = instr.available,
            bottomDigit = instr.removed,
            needsRegroup = true,
        )
        is SubtractionInstruction.SubtractOnes -> {
            if (step.stage == Stage.Finish) {
                null
            } else {
                numericPrompt(
                    question = QuizQuestion.ColumnResult(
                        operation = MathOperation.Subtraction,
                        place = MathPlace.Ones,
                        available = instr.available,
                        operand = instr.removed,
                        answerDigit = instr.remainder,
                    ),
                    correct = instr.remainder,
                    seed = seed,
                )
            }
        }
        is SubtractionInstruction.SubtractTens -> {
            if (step.stage == Stage.Finish) null else null
        }
    }
}

internal fun quizPromptFor(
    step: AdditionStep,
    seed: Int = step.stage.ordinal * 31,
): QuizPrompt? {
    return when (val instr = step.instruction) {
        is AdditionInstruction.Start,
        is AdditionInstruction.Finish -> null
        is AdditionInstruction.Column -> {
            val place = when (instr.place) {
                AdditionInstruction.Column.Place.Ones -> MathPlace.Ones
                AdditionInstruction.Column.Place.Tens -> MathPlace.Tens
                AdditionInstruction.Column.Place.Hundreds -> MathPlace.Hundreds
            }
            numericPrompt(
                question = QuizQuestion.ColumnResult(
                    operation = MathOperation.Addition,
                    place = place,
                    available = instr.left,
                    operand = instr.right,
                    carryIn = instr.carryIn,
                    answerDigit = instr.writtenDigit,
                    isCarryOut = instr.carryOut > 0,
                ),
                correct = instr.writtenDigit,
                seed = seed + instr.left * 13 + instr.right * 17 + instr.carryIn,
            )
        }
    }
}

private fun regroupPrompt(
    place: MathPlace,
    topDigit: Int,
    bottomDigit: Int,
    needsRegroup: Boolean,
): QuizPrompt {
    return QuizPrompt(
        question = QuizQuestion.RegroupChoice(
            place = place,
            topDigit = topDigit,
            bottomDigit = bottomDigit,
            needsRegroup = needsRegroup,
        ),
        options = listOf(
            QuizOption(id = 0, choiceLabel = QuizOptionLabel.GoNextDoor, isCorrect = needsRegroup),
            QuizOption(id = 1, choiceLabel = QuizOptionLabel.PlentyHere, isCorrect = !needsRegroup),
        ),
    )
}

private fun numericPrompt(
    question: QuizQuestion.ColumnResult,
    correct: Int,
    seed: Int,
): QuizPrompt {
    val safeCorrect = correct.coerceIn(0, 9)
    val candidates = linkedSetOf(safeCorrect)
    val rng = Random(seed)
    val offsets = listOf(-1, 1, -2, 2, 3, -3, 4, -4, 5)
    for (offset in offsets) {
        if (candidates.size >= 4) break
        val candidate = safeCorrect + offset
        if (candidate in 0..9) {
            candidates.add(candidate)
        }
    }
    var fallback = 0
    while (candidates.size < 4 && fallback <= 9) {
        candidates.add(fallback)
        fallback++
    }
    val ordered = candidates.toList().shuffled(rng)
    return QuizPrompt(
        question = question,
        options = ordered.mapIndexed { index, value ->
            QuizOption(
                id = index,
                numericValue = value,
                isCorrect = value == safeCorrect,
            )
        },
    )
}
