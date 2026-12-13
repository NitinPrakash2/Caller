package com.smartcallid.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneNumberNormalizerTest {

    @Test
    fun `normalize strips +91 and formatting from 10-digit Indian number`() {
        assertEquals("9876543210", PhoneNumberNormalizer.normalize("+91 98765-43210"))
    }

    @Test
    fun `normalize strips leading 0 from 11-digit number`() {
        assertEquals("8061799600", PhoneNumberNormalizer.normalize("080-6179-9600"))
    }

    @Test
    fun `normalize preserves toll-free 1800 numbers`() {
        assertEquals("18002029898", PhoneNumberNormalizer.normalize("1800-202-9898"))
    }

    @Test
    fun `buildLookupCandidates includes canonical, 91, and 0 forms for 10-digit number`() {
        val candidates = PhoneNumberNormalizer.buildLookupCandidates("+91 9876543210")
        assertTrue(candidates.contains("9876543210"))
        assertTrue(candidates.contains("919876543210"))
        assertTrue(candidates.contains("09876543210"))
    }
}
