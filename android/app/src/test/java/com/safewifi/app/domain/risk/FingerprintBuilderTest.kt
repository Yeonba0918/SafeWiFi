package com.safewifi.app.domain.risk

import com.safewifi.app.domain.model.WifiAp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class FingerprintBuilderTest {
    private val builder = FingerprintBuilder()

    @Test
    fun informationElementHashFallbackReturnsNull() {
        assertNull(builder.hashInformationElementsOrNull(null))
        assertNull(builder.hashInformationElementsOrNull(emptyList()))
    }

    @Test
    fun informationElementHashIsStable() {
        val first = builder.hashInformationElementsOrNull(listOf(byteArrayOf(1, 2, 3), byteArrayOf(4)))
        val second = builder.hashInformationElementsOrNull(listOf(byteArrayOf(1, 2, 3), byteArrayOf(4)))
        assertNotNull(first)
        assertEquals(first, second)
    }

    @Test
    fun aggregationComputesAverageRssi() {
        val aps = listOf(
            sampleAp(rssi = -50, scannedAt = 1),
            sampleAp(rssi = -60, scannedAt = 2)
        )
        val aggregated = builder.aggregateAccessPoints(aps)
        assertEquals(1, aggregated.size)
        assertEquals(-55, aggregated.first().rssi)
    }

    private fun sampleAp(rssi: Int, scannedAt: Long): WifiAp = WifiAp(
        ssid = "Public WiFi Free",
        bssid = "AA:BB:CC:11:22:33",
        oui = "AA:BB:CC",
        capabilities = "[ESS]",
        frequency = 2412,
        rssi = rssi,
        timestamp = scannedAt,
        informationElementHash = null,
        scannedAt = scannedAt
    )
}
