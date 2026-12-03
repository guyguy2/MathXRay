package com.happypuppy.mathx_ray.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizModelTest {

    @Test fun `subtraction start and finish steps have no quiz prompt`() {
        val steps = generateSteps(423, 156, DigitRange.Three)
        val startState = subtractionDisplayState(423, 156, steps.first().stage)
        val finishState = subtractionDisplayState(423, 156, steps.last().stage)

        assertNull(quizPromptFor(steps.first(), startState))
        assertNull(quizPromptFor(steps.last(), finishState))
    }

    @Test fun `subtraction regroup step offers Go Next Door as correct choice`() {
        val steps = generateSteps(423, 156, DigitRange.Three)
        val regroupOnesStep = steps[1]
        val state = subtractionDisplayState(423, 156, regroupOnesStep.stage)

        val prompt = quizPromptFor(regroupOnesStep, state)
        assertNotNull(prompt)
        val q = prompt!!.question as QuizQuestion.RegroupChoice
        assertEquals(MathPlace.Ones, q.place)
        assertTrue(q.needsRegroup)
        assertEquals(2, prompt.options.size)
        assertEquals(1, prompt.options.count { it.isCorrect })
        assertEquals(QuizOptionLabel.GoNextDoor, prompt.options.first { it.isCorrect }.choiceLabel)
    }

    @Test fun `subtraction ones compute step has 4 unique options with exact remainder`() {
        val steps = generateSteps(423, 156, DigitRange.Three)
        val subtractOnesStep = steps[2]
        val state = subtractionDisplayState(423, 156, subtractOnesStep.stage)

        val prompt = quizPromptFor(subtractOnesStep, state)!!
        val q = prompt.question as QuizQuestion.ColumnResult
        assertEquals(7, q.answerDigit)
        assertEquals(4, prompt.options.size)
        assertEquals(4, prompt.options.map { it.numericValue }.toSet().size)
        assertEquals(1, prompt.options.count { it.isCorrect })
        assertEquals(7, prompt.options.first { it.isCorrect }.numericValue)
    }

    @Test fun `addition column steps produce valid 4-option numeric quiz prompts`() {
        val steps = generateAdditionSteps(812, 888, DigitRange.Three)
        assertNull(quizPromptFor(steps.first()))
        assertNull(quizPromptFor(steps.last()))

        for (step in steps.drop(1).dropLast(1)) {
            val prompt = quizPromptFor(step)!!
            val q = prompt.question as QuizQuestion.ColumnResult
            assertEquals(4, prompt.options.size)
            assertEquals(4, prompt.options.map { it.numericValue }.toSet().size)
            assertEquals(q.answerDigit, prompt.options.first { it.isCorrect }.numericValue)
        }
    }
}
