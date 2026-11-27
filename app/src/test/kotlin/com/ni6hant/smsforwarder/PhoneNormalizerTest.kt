package com.ni6hant.smsforwarder

import com.ni6hant.smsforwarder.domain.PhoneNormalizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PhoneNormalizerTest {
    @Test
    fun normalizeStripsFormatting() {
        assertEquals("+1234567890", PhoneNormalizer.normalize("+1 (234) 567-890"))
        assertEquals("1234567890", PhoneNormalizer.normalize("123-456-7890"))
    }

    @Test
    fun equalsNormalizedHandlesVariations() {
        assertTrue(PhoneNormalizer.equalsNormalized("+1-234-567-890", "234567890"))
        assertTrue(PhoneNormalizer.equalsNormalized("1234567890", "1234567890"))
    }

    @Test
    fun blankNotEqual() {
        org.junit.Assert.assertFalse(PhoneNormalizer.equalsNormalized("", "123"))
    }
}