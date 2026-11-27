package com.happypuppy.mathx_ray.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class AdditionModelTest {

    @Test fun `addition is always five steps - no carry`() {
        val steps = generateAdditionSteps(111, 222)
        assertEquals(5, steps.size)
    }

    @Test fun `addition is always five steps - carry from ones`() {
        val steps = generateAdditionSteps(158, 27)
        assertEquals(5, steps.size)
    }

    @Test fun `addition is always five steps - carry from tens`() {
        val steps = generateAdditionSteps(90, 30)
        assertEquals(5, steps.size)
    }

    @Test fun `addition is always five steps - chain carry`() {
        val steps = generateAdditionSteps(999, 1)
        assertEquals(5, steps.size)
        assertEquals(AdditionInstruction.Column(AdditionInstruction.Column.Place.Ones, 9, 1), steps[1].instruction)
        assertEquals(AdditionInstruction.Column(AdditionInstruction.Column.Place.Tens, 9, 0, 1), steps[2].instruction)
        assertEquals(
            AdditionInstruction.Column(AdditionInstruction.Column.Place.Hundreds, 9, 0, 1), steps[3].instruction,
        )
        assertEquals(AdditionInstruction.Finish(999, 1), steps[4].instruction)
    }

    @Test fun `addition is always five steps - sum at or above 1000`() {
        val steps = generateAdditionSteps(800, 250)
        assertEquals(5, steps.size)
    }

    @Test fun `stages in order`() {
        val steps = generateAdditionSteps(123, 456)
        assertEquals(AdditionStage.Start, steps[0].stage)
        assertEquals(AdditionStage.AddOnes, steps[1].stage)
        assertEquals(AdditionStage.AddTens, steps[2].stage)
        assertEquals(AdditionStage.AddHundreds, steps[3].stage)
        assertEquals(AdditionStage.Finish, steps[4].stage)
    }

    @Test fun `single digit operands`() {
        val steps = generateAdditionSteps(7, 5)
        assertEquals(5, steps.size)
        assertEquals(AdditionStage.Finish, steps.last().stage)
    }

    @Test fun `zero plus zero`() {
        val steps = generateAdditionSteps(0, 0)
        assertEquals(5, steps.size)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `top above 999 throws`() {
        generateAdditionSteps(1000, 1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `bottom above 999 throws`() {
        generateAdditionSteps(1, 1000)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `negative operand throws`() {
        generateAdditionSteps(-5, 10)
    }
}
