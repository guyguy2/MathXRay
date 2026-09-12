package com.happypuppy.mathx_ray.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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

    // Regression: titles were hardcoded "1." .. "5.", so a no-regroup lesson read 1, 2, 4.
    @Test fun `step titles are numbered sequentially`() {
        for ((top, bottom) in listOf(555 to 111, 423 to 117, 500 to 270, 312 to 194)) {
            val steps = generateSteps(top, bottom)
            steps.forEachIndexed { i, step ->
                assertTrue("$top-$bottom step $i: ${step.title}", step.title.startsWith("${i + 1}. "))
            }
        }
    }

    @Test fun `one digit lesson titles are numbered sequentially`() {
        val steps = generateSteps(9, 4, DigitRange.One)
        assertEquals(2, steps.size)
        assertTrue(steps[0].title.startsWith("1. "))
        assertTrue(steps[1].title.startsWith("2. "))
    }
}
