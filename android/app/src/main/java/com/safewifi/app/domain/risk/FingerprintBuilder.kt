package com.safewifi.app.domain.risk

import com.safewifi.app.domain.model.ApFingerprint
import com.safewifi.app.domain.model.WifiAp
import com.safewifi.app.domain.wifi.InformationElementHasher
import com.safewifi.app.domain.wifi.SecurityTypeParser
import kotlin.math.pow

class FingerprintBuilder {
    fun aggregateAccessPoints(results: List<WifiAp>): List<WifiAp> {
        return results
            .groupBy { it.ssid to it.bssid.uppercase() }
            .map { (_, aps) ->
                val newest = aps.maxBy { it.scannedAt }
                val avgRssi = aps.map { it.rssi }.average().takeIf { !it.isNaN() } ?: newest.rssi.toDouble()
                val commonCapabilities = aps.groupingBy { it.capabilities }.eachCount().maxBy { it.value }.key

                newest.copy(
                    capabilities = commonCapabilities,
                    frequency = newest.frequency,
                    rssi = avgRssi.toInt(),
                    informationElementHash = aps.lastOrNull { it.informationElementHash != null }?.informationElementHash
                )
            }
            .sortedByDescending { it.rssi }
    }

    fun buildFromScanResults(
        results: List<WifiAp>,
        trusted: Boolean = false,
        locationGroup: String? = null,
        createdAt: Long = System.currentTimeMillis()
    ): List<ApFingerprint> {
        return results
            .groupBy { it.ssid to it.bssid.uppercase() }
            .map { (_, aps) ->
                val avg = aps.map { it.rssi }.average()
                val variance = aps.map { (it.rssi - avg).pow(2) }.average().takeIf { !it.isNaN() } ?: 0.0
                val newest = aps.maxBy { it.scannedAt }
                val commonCapabilities = aps.groupingBy { it.capabilities }.eachCount().maxBy { it.value }.key

                ApFingerprint(
                    ssid = newest.ssid,
                    bssid = newest.bssid.uppercase(),
                    oui = newest.oui,
                    securityType = SecurityTypeParser.parse(commonCapabilities).name,
                    frequency = newest.frequency,
                    avgRssi = avg,
                    rssiVariance = variance,
                    informationElementHash = aps.lastOrNull { it.informationElementHash != null }?.informationElementHash,
                    locationGroup = locationGroup,
                    trusted = trusted,
                    createdAt = createdAt
                )
            }
    }

    fun hashInformationElementsOrNull(elements: List<ByteArray>?): String? {
        return InformationElementHasher.hash(elements)
    }
}
