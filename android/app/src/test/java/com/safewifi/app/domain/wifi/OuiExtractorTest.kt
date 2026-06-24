package com.safewifi.app.domain.wifi

import org.junit.Assert.assertEquals
import org.junit.Test

class OuiExtractorTest {
    @Test
    fun extractsFirstThreeBytes() {
        assertEquals("AA:BB:CC", OuiExtractor.extract("AA:BB:CC:11:22:33"))
    }

    @Test
    fun normalizesLowercase() {
        assertEquals("AA:BB:CC", OuiExtractor.extract("aa:bb:cc:11:22:33"))
    }

    @Test
    fun invalidBssidReturnsUnknown() {
        assertEquals("UNKNOWN", OuiExtractor.extract("not-a-bssid"))
    }
}
