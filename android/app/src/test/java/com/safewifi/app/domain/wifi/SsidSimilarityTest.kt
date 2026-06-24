package com.safewifi.app.domain.wifi

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SsidSimilarityTest {
    @Test
    fun normalizationRemovesCommonSeparators() {
        assertEquals("publicwififree", SsidSimilarity.normalize("Public WiFi_Free."))
    }

    @Test
    fun exactMatchUsesNormalizedValue() {
        val result = SsidSimilarity.classify("SEOUL_Secure", "seoul secure")
        assertEquals(SsidSimilarityClass.EXACT, result.classification)
        assertEquals(1.0, result.ratio, 0.0)
    }

    @Test
    fun similarMatchUsesContainsAndLevenshtein() {
        val result = SsidSimilarity.classify("Korea_Free_WiFi_Login", "Korea_Free_WiFi")
        assertEquals(SsidSimilarityClass.SIMILAR, result.classification)
        assertTrue(result.ratio > 0.6)
    }

    @Test
    fun differentMatchStaysDifferent() {
        val result = SsidSimilarity.classify("CafeRouter", "SEOUL_Secure")
        assertEquals(SsidSimilarityClass.DIFFERENT, result.classification)
    }
}
