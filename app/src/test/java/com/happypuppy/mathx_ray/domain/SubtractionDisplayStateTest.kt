package com.happypuppy.mathx_ray.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SubtractionDisplayStateTest {

    @Test fun `no regrouping at finish stage`() {
        val s = subtractionDisplayState(555, 111, Stage.Finish)
        assertFalse(s.needsUngroupOnes)
        assertFalse(s.needsUngroupTens)
        assertFalse(s.ungroupedOnes)
        assertFalse(s.ungroupedTens)
        assertTrue(s.showResult)
        assertEquals(4, s.finalOnes)
        assertEquals(4, s.finalTens)
        assertEquals(4, s.finalHundreds)
    }

    @Test fun `regroup ones only at finish`() {
        val s = subtractionDisplayState(423, 117, Stage.Finish)
        assertTrue(s.needsUngroupOnes)
        assertTrue(s.ungroupedOnes)
        assertFalse(s.needsUngroupTens)
        assertEquals(13 - 7, s.finalOnes)
        assertEquals(1 - 1, s.finalTens)
        assertEquals(4 - 1, s.finalHundreds)
    }

    @Test fun `regroup both at finish`() {
        val s = subtractionDisplayState(312, 194, Stage.Finish)
        assertTrue(s.needsUngroupOnes)
        assertTrue(s.needsUngroupTens)
        assertTrue(s.ungroupedOnes)
        assertTrue(s.ungroupedTens)
        assertEquals(312 - 194, s.finalHundreds * 100 + s.finalTens * 10 + s.finalOnes)
    }

    @Test fun `start stage hides result`() {
        val s = subtractionDisplayState(423, 156, Stage.Start)
        assertFalse(s.showResult)
        assertFalse(s.ungroupedOnes)
        assertFalse(s.ungroupedTens)
    }

    @Test fun `current tens decremented when ones regroup`() {
        val s = subtractionDisplayState(423, 117, Stage.Finish)
        assertEquals(1, s.currentTens)
    }
}
