package com.happypuppy.mathx_ray.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class RandomProblemTest {

    private val seeds = 0 until 200

    @Test fun `subtraction problems stay inside every range`() {
        for (range in DigitRange.entries) for (seed in seeds) {
            val (t, b) = randomSubtractionProblem(range, Random(seed))
            assertTrue("$range seed $seed: $t", t in range.min..range.max)
            assertTrue("$range seed $seed: $t - $b", b in 0..t)
        }
    }

    @Test fun `subtraction problems are never trivial`() {
        for (range in DigitRange.entries) for (seed in seeds) {
            val (t, b) = randomSubtractionProblem(range, Random(seed))
            assertNotEquals("$range seed $seed produced $t - $t", t, b)
        }
    }

    @Test fun `one digit subtraction never subtracts zero`() {
        for (seed in seeds) {
            val (_, b) = randomSubtractionProblem(DigitRange.One, Random(seed))
            assertTrue("seed $seed", b > 0)
        }
    }

    @Test fun `multi digit subtraction usually needs a regroup`() {
        for (range in listOf(DigitRange.Two, DigitRange.Three)) {
            val regrouping = seeds.count { seed ->
                val (t, b) = randomSubtractionProblem(range, Random(seed))
                generateSteps(t, b, range).any { it.kind == StepKind.Regroup }
            }
            assertTrue("$range: only $regrouping of ${seeds.count()} regroup", regrouping > seeds.count() * 9 / 10)
        }
    }

    @Test fun `addition problems stay inside every range`() {
        for (range in DigitRange.entries) for (seed in seeds) {
            val (t, b) = randomAdditionProblem(range, Random(seed))
            assertTrue("$range seed $seed: $t", t in 1..range.max)
            assertTrue("$range seed $seed: $b", b in 1..range.max)
            assertTrue("$range seed $seed: neither addend in range", t >= range.min || b >= range.min)
        }
    }

    @Test fun `multi digit addition usually carries`() {
        for (range in listOf(DigitRange.Two, DigitRange.Three)) {
            val carrying = seeds.count { seed ->
                val (t, b) = randomAdditionProblem(range, Random(seed))
                generateAdditionSteps(t, b, range).any { it.kind == StepKind.Regroup }
            }
            assertTrue("$range: only $carrying of ${seeds.count()} carry", carrying > seeds.count() * 9 / 10)
        }
    }

    @Test fun `fit keeps a subtraction problem that already fits`() {
        assertEquals(423 to 156, fitSubtractionToRange(423, 156, DigitRange.Three, Random(1)))
        assertEquals(45 to 12, fitSubtractionToRange(45, 12, DigitRange.Two, Random(1)))
    }

    // Regression: switching to Easy used to clamp 423 - 156 down to 9 - 9.
    @Test fun `fit replaces an out of range subtraction with a fresh problem`() {
        for (seed in seeds) {
            val (t, b) = fitSubtractionToRange(423, 156, DigitRange.One, Random(seed))
            assertTrue("seed $seed: $t", t in 1..9)
            assertTrue("seed $seed: $t - $b", b in 1 until t)
        }
    }

    @Test fun `fit keeps an addition problem whose smaller addend is below min`() {
        assertEquals(256 to 7, fitAdditionToRange(256, 7, DigitRange.Three, Random(1)))
    }

    @Test fun `fit replaces an out of range addition with a fresh problem`() {
        for (seed in seeds) {
            val (t, b) = fitAdditionToRange(256, 378, DigitRange.Two, Random(seed))
            assertTrue("seed $seed: $t + $b", t in 1..99 && b in 1..99)
        }
    }

    @Test fun `subtraction NoRegroup challenge never regroups`() {
        for (range in DigitRange.entries) for (seed in seeds) {
            val (t, b) = challengeSubtractionProblem(SubtractionChallenge.NoRegroup, range, Random(seed))
            assertTrue("$range seed $seed: $t - $b", t in range.min..range.max && b in 1 until t)
            val regroups = generateSteps(t, b, range).count { it.kind == StepKind.Regroup }
            assertEquals("$range seed $seed: $t - $b", 0, regroups)
        }
    }

    @Test fun `subtraction BorrowOnce challenge regroups exactly once`() {
        for (range in listOf(DigitRange.Two, DigitRange.Three)) for (seed in seeds) {
            val (t, b) = challengeSubtractionProblem(SubtractionChallenge.BorrowOnce, range, Random(seed))
            assertTrue("$range seed $seed: $t - $b", t in range.min..range.max && b in 1 until t)
            val steps = generateSteps(t, b, range)
            assertEquals("$range seed $seed: $t - $b", 1, steps.count { it.kind == StepKind.Regroup })
            assertTrue("$range seed $seed: $t - $b should not be across zero", !subtractionDisplayState(t, b, Stage.Start).acrossZero)
        }
    }

    @Test fun `subtraction DoubleRegroup challenge regroups both ones and tens without zero tens`() {
        for (seed in seeds) {
            val (t, b) = challengeSubtractionProblem(SubtractionChallenge.DoubleRegroup, DigitRange.Three, Random(seed))
            assertTrue("seed $seed: $t - $b", t in 100..999 && b in 1 until t)
            val steps = generateSteps(t, b, DigitRange.Three)
            assertEquals("seed $seed: $t - $b", 2, steps.count { it.kind == StepKind.Regroup })
            assertTrue("seed $seed: $t should have non-zero tens", digits(t).tens > 0)
        }
    }

    @Test fun `subtraction AcrossZero challenge borrows across zero tens`() {
        for (seed in seeds) {
            val (t, b) = challengeSubtractionProblem(SubtractionChallenge.AcrossZero, DigitRange.Three, Random(seed))
            assertTrue("seed $seed: $t - $b", t in 100..999 && b in 1 until t)
            assertEquals("seed $seed: tens digit of $t", 0, digits(t).tens)
            assertTrue("seed $seed: $t - $b acrossZero", subtractionDisplayState(t, b, Stage.Start).acrossZero)
            assertTrue(
                "seed $seed: $t - $b should include UngroupHundredsForOnes",
                generateSteps(t, b, DigitRange.Three).any { it.stage == Stage.UngroupHundredsForOnes },
            )
        }
    }

    @Test fun `addition NoCarry challenge never carries`() {
        for (range in DigitRange.entries) for (seed in seeds) {
            val (t, b) = challengeAdditionProblem(AdditionChallenge.NoCarry, range, Random(seed))
            assertTrue("$range seed $seed: $t + $b", t in range.min..range.max && b in range.min..range.max)
            val carries = generateAdditionSteps(t, b, range).count { it.kind == StepKind.Regroup }
            assertEquals("$range seed $seed: $t + $b", 0, carries)
        }
    }

    @Test fun `addition CarryOnce challenge carries exactly once`() {
        for (range in DigitRange.entries) for (seed in seeds) {
            val (t, b) = challengeAdditionProblem(AdditionChallenge.CarryOnce, range, Random(seed))
            assertTrue("$range seed $seed: $t + $b", t in range.min..range.max && b in range.min..range.max)
            val carries = generateAdditionSteps(t, b, range).count { it.kind == StepKind.Regroup }
            assertEquals("$range seed $seed: $t + $b", 1, carries)
        }
    }

    @Test fun `addition DoubleCarry challenge carries at least twice`() {
        for (range in listOf(DigitRange.Two, DigitRange.Three)) for (seed in seeds) {
            val (t, b) = challengeAdditionProblem(AdditionChallenge.DoubleCarry, range, Random(seed))
            assertTrue("$range seed $seed: $t + $b", t in range.min..range.max && b in range.min..range.max)
            val carries = generateAdditionSteps(t, b, range).count { it.kind == StepKind.Regroup }
            assertTrue("$range seed $seed: $t + $b had $carries carries", carries >= 2)
        }
    }

    @Test fun `addition CarryToThousand challenge reaches 1000 or more`() {
        for (seed in seeds) {
            val (t, b) = challengeAdditionProblem(AdditionChallenge.CarryToThousand, DigitRange.Three, Random(seed))
            assertTrue("seed $seed: $t + $b", t in 100..999 && b in 100..999)
            assertTrue("seed $seed: $t + $b = ${t + b}", t + b >= 1000)
            assertTrue(
                "seed $seed: thousands carry",
                additionDisplayState(t, b, AdditionStage.Finish).finalThousands >= 1,
            )
        }
    }
}
