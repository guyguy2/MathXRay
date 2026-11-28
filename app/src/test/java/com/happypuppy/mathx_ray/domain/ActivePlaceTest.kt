package com.happypuppy.mathx_ray.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ActivePlaceTest {

    @Test fun `subtraction active columns spotlight active and donor places`() {
        assertEquals(ActiveColumns(), Stage.Start.activeColumns())
        assertEquals(ActiveColumns(MathPlace.Ones, MathPlace.Tens), Stage.UngroupOnes.activeColumns(acrossZero = false))
        assertEquals(ActiveColumns(MathPlace.Ones, MathPlace.Hundreds), Stage.UngroupOnes.activeColumns(acrossZero = true))
        assertEquals(ActiveColumns(MathPlace.Tens, MathPlace.Hundreds), Stage.UngroupHundredsForOnes.activeColumns(acrossZero = true))
        assertEquals(ActiveColumns(MathPlace.Ones, null), Stage.SubtractOnes.activeColumns())
        assertEquals(ActiveColumns(MathPlace.Tens, MathPlace.Hundreds), Stage.UngroupTens.activeColumns())
        assertEquals(ActiveColumns(), Stage.Finish.activeColumns())
    }

    @Test fun `addition active columns spotlight active column and carry target`() {
        val noCarry = additionDisplayState(123, 234, AdditionStage.AddOnes)
        assertEquals(ActiveColumns(MathPlace.Ones, null), AdditionStage.AddOnes.activeColumns(noCarry))

        val carryOnes = additionDisplayState(256, 378, AdditionStage.AddOnes)
        assertEquals(ActiveColumns(MathPlace.Ones, MathPlace.Tens), AdditionStage.AddOnes.activeColumns(carryOnes))

        val carryTens = additionDisplayState(256, 378, AdditionStage.AddTens)
        assertEquals(ActiveColumns(MathPlace.Tens, MathPlace.Hundreds), AdditionStage.AddTens.activeColumns(carryTens))

        val carryHundreds = additionDisplayState(956, 378, AdditionStage.AddHundreds)
        assertEquals(ActiveColumns(MathPlace.Hundreds, MathPlace.Thousands), AdditionStage.AddHundreds.activeColumns(carryHundreds))

        assertEquals(ActiveColumns(), AdditionStage.Start.activeColumns(carryOnes))
        assertEquals(ActiveColumns(), AdditionStage.Finish.activeColumns(carryHundreds))
    }
}
