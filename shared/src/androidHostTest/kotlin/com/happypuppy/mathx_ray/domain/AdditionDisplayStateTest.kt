package com.happypuppy.mathx_ray.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdditionDisplayStateTest {

    @Test fun `no carries at finish`() {
        val s = additionDisplayState(111, 222, AdditionStage.Finish)
        assertEquals(0, s.carryOnes)
        assertEquals(0, s.carryTens)
        assertEquals(0, s.carryHundreds)
        assertEquals(3, s.finalOnes)
        assertEquals(3, s.finalTens)
        assertEquals(3, s.finalHundreds)
        assertEquals(0, s.finalThousands)
        assertTrue(s.showResult)
    }

    @Test fun `carry from ones`() {
        val s = additionDisplayState(158, 27, AdditionStage.Finish)
        assertEquals(1, s.carryOnes)
        assertTrue(s.showCarryToTens)
    }

    @Test fun `chain carry 999 plus 1`() {
        val s = additionDisplayState(999, 1, AdditionStage.Finish)
        assertEquals(1, s.carryOnes)
        assertEquals(1, s.carryTens)
        assertEquals(1, s.carryHundreds)
        assertEquals(0, s.finalOnes)
        assertEquals(0, s.finalTens)
        assertEquals(0, s.finalHundreds)
        assertEquals(1, s.finalThousands)
    }

    @Test fun `start hides additions`() {
        val s = additionDisplayState(123, 456, AdditionStage.Start)
        assertFalse(s.onesAdded)
        assertFalse(s.tensAdded)
        assertFalse(s.hundredsAdded)
        assertFalse(s.showResult)
    }

    @Test fun `addOnes shows ones only`() {
        val s = additionDisplayState(123, 456, AdditionStage.AddOnes)
        assertTrue(s.onesAdded)
        assertFalse(s.tensAdded)
        assertFalse(s.hundredsAdded)
    }

    @Test fun `sum derived correctly`() {
        val s = additionDisplayState(800, 250, AdditionStage.Finish)
        assertEquals(1050, s.sum)
    }
}
