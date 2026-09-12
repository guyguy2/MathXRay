package com.happypuppy.mathx_ray.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NumFieldInputTest {

    // Regression: in 3-digit mode (min = 100) deleting a digit used to snap the field back
    // to 100, after which nothing new could be typed. Values below min must stay editable.
    @Test fun `deleting below min keeps text and commits nothing`() {
        val edit = sanitizeNumFieldInput("42", min = 100, max = 999)
        assertEquals("42", edit.text)
        assertNull(edit.value)
        assertFalse(edit.clamped)
    }

    @Test fun `empty text is allowed while typing`() {
        val edit = sanitizeNumFieldInput("", min = 100, max = 999)
        assertEquals("", edit.text)
        assertNull(edit.value)
        assertFalse(edit.clamped)
    }

    @Test fun `in range value is committed`() {
        val edit = sanitizeNumFieldInput("456", min = 100, max = 999)
        assertEquals("456", edit.text)
        assertEquals(456, edit.value)
        assertFalse(edit.clamped)
    }

    @Test fun `above max clamps and flags`() {
        val edit = sanitizeNumFieldInput("56", min = 1, max = 9)
        assertEquals("9", edit.text)
        assertEquals(9, edit.value)
        assertTrue(edit.clamped)
    }

    @Test fun `non digits are stripped and length capped at three`() {
        val edit = sanitizeNumFieldInput("1a2b3c4", min = 0, max = 999)
        assertEquals("123", edit.text)
        assertEquals(123, edit.value)
    }

    @Test fun `zero is committed when min is zero`() {
        val edit = sanitizeNumFieldInput("0", min = 0, max = 423)
        assertEquals(0, edit.value)
    }

    @Test fun `commit raises below-min text to min`() {
        assertEquals(100, commitNumFieldInput("42", min = 100, max = 999, fallback = 423))
    }

    @Test fun `commit restores fallback for empty text`() {
        assertEquals(423, commitNumFieldInput("", min = 100, max = 999, fallback = 423))
    }

    @Test fun `commit keeps in-range text`() {
        assertEquals(456, commitNumFieldInput("456", min = 100, max = 999, fallback = 423))
    }

    @Test fun `commit clamps fallback into range when range shrank`() {
        assertEquals(9, commitNumFieldInput("", min = 1, max = 9, fallback = 423))
    }
}
