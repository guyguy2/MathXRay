package com.happypuppy.mathx_ray.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class SubtractionModelTest {

    @Test fun `digits splits 423`() {
        assertEquals(Digits(4, 2, 3), digits(423))
    }

    @Test fun `digits splits 0`() {
        assertEquals(Digits(0, 0, 0), digits(0))
    }

    @Test fun `digits splits 999`() {
        assertEquals(Digits(9, 9, 9), digits(999))
    }

    @Test fun `digits splits 7`() {
        assertEquals(Digits(0, 0, 7), digits(7))
    }

    @Test fun `no regrouping produces three steps`() {
        val steps = generateSteps(555, 111)
        assertEquals(3, steps.size)
        assertEquals(Stage.Start, steps[0].stage)
        assertEquals(Stage.SubtractOnes, steps[1].stage)
        assertEquals(Stage.Finish, steps[2].stage)
    }

    @Test fun `regroup ones only produces four steps`() {
        // 423 - 117: ones 3<7 regroup; tens after borrow = 1, b.tens = 1, no regroup
        val steps = generateSteps(423, 117)
        assertEquals(4, steps.size)
        assertEquals(Stage.Start, steps[0].stage)
        assertEquals(Stage.UngroupOnes, steps[1].stage)
        assertEquals(Stage.SubtractOnes, steps[2].stage)
        assertEquals(Stage.Finish, steps[3].stage)
    }

    @Test fun `regroup both for 423-156`() {
        // 423 - 156: ones 3<6 regroup; tens after borrow = 1, b.tens = 5, regroup
        val steps = generateSteps(423, 156)
        assertEquals(5, steps.size)
        assertEquals(Stage.UngroupOnes, steps[1].stage)
        assertEquals(Stage.UngroupTens, steps[3].stage)
    }

    @Test fun `regroup tens only produces four steps`() {
        // 500 - 270: ones 0-0 (no regroup), tens 0<7 (regroup)
        val steps = generateSteps(500, 270)
        assertEquals(4, steps.size)
        assertEquals(Stage.Start, steps[0].stage)
        assertEquals(Stage.SubtractOnes, steps[1].stage)
        assertEquals(Stage.UngroupTens, steps[2].stage)
        assertEquals(Stage.Finish, steps[3].stage)
    }

    @Test fun `regroup both produces five steps`() {
        // 312 - 194: ones 2<4 (regroup), then borrowed-tens 0<9 (regroup)
        val steps = generateSteps(312, 194)
        assertEquals(5, steps.size)
        assertEquals(Stage.Start, steps[0].stage)
        assertEquals(Stage.UngroupOnes, steps[1].stage)
        assertEquals(Stage.SubtractOnes, steps[2].stage)
        assertEquals(Stage.UngroupTens, steps[3].stage)
        assertEquals(Stage.Finish, steps[4].stage)
    }

    @Test fun `bottom with zero digits no regrouping`() {
        val steps = generateSteps(423, 100)
        assertEquals(3, steps.size)
    }

    @Test fun `boundary 100 minus 10`() {
        // ones 0-0 ok; tens 0<1 -> regroup tens
        val steps = generateSteps(100, 10)
        assertEquals(4, steps.size)
    }

    @Test fun `boundary 999 minus 1`() {
        val steps = generateSteps(999, 1)
        assertEquals(3, steps.size)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `top above 999 throws`() {
        generateSteps(1000, 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `negative top throws`() {
        generateSteps(-1, 0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `bottom larger than top throws`() {
        generateSteps(100, 200)
    }

    @Test fun `start step always first`() {
        val steps = generateSteps(423, 156)
        assertEquals(Stage.Start, steps.first().stage)
    }

    @Test fun `finish step always last`() {
        val steps = generateSteps(423, 156)
        assertEquals(Stage.Finish, steps.last().stage)
    }

    @Test fun `regrouped instructions contain the available and removed values`() {
        val steps = generateSteps(423, 156)
        assertEquals(SubtractionInstruction.NeedOnes(3, 6), steps[1].instruction)
        assertEquals(SubtractionInstruction.SubtractOnes(13, 6, regrouped = true), steps[2].instruction)
        assertEquals(SubtractionInstruction.NeedTens(1, 5), steps[3].instruction)
        assertEquals(SubtractionInstruction.SubtractTens(11, 5, regrouped = true), steps[4].instruction)
    }

    @Test fun `one digit lesson finishes with the ones instruction`() {
        val steps = generateSteps(9, 4, DigitRange.One)
        assertEquals(2, steps.size)
        assertEquals(SubtractionInstruction.Start(9, 4, DigitRange.One), steps[0].instruction)
        assertEquals(SubtractionInstruction.SubtractOnes(9, 4, regrouped = false), steps[1].instruction)
        assertEquals(Stage.Finish, steps[1].stage)
    }

    @Test fun `subtraction across zero regroups hundreds then tens without negative values`() {
        val steps = generateSteps(403, 156)
        assertEquals(5, steps.size)
        assertEquals(Stage.Start, steps[0].stage)
        assertEquals(Stage.UngroupOnes, steps[1].stage)
        assertEquals(SubtractionInstruction.NeedOnesAcrossZero(3, 6), steps[1].instruction)
        assertEquals(LessonAction.UngroupHundreds, steps[1].action)

        assertEquals(Stage.UngroupHundredsForOnes, steps[2].stage)
        assertEquals(SubtractionInstruction.TradeHundredsForOnes, steps[2].instruction)
        assertEquals(LessonAction.UngroupTens, steps[2].action)

        assertEquals(Stage.SubtractOnes, steps[3].stage)
        assertEquals(SubtractionInstruction.SubtractOnes(13, 6, regrouped = true), steps[3].instruction)
        assertEquals(LessonAction.CheckTens, steps[3].action)

        assertEquals(Stage.Finish, steps[4].stage)
        assertEquals(SubtractionInstruction.SubtractTens(9, 5, regrouped = false), steps[4].instruction)
        assertEquals(LessonAction.FinishSubtraction, steps[4].action)
    }

    @Test fun `subtraction across zero works for 100 minus 1 and 300 minus 199`() {
        for ((top, bottom) in listOf(100 to 1, 300 to 199, 502 to 208)) {
            val steps = generateSteps(top, bottom)
            assertEquals("$top - $bottom step count", 5, steps.size)
            assertEquals(Stage.UngroupHundredsForOnes, steps[2].stage)
            assertEquals(
                SubtractionInstruction.SubtractTens(9, digits(bottom).tens, regrouped = false),
                steps[4].instruction,
            )
        }
    }
}
