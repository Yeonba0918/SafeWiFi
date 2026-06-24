package com.safewifi.app.domain.risk

import com.safewifi.app.domain.model.ApFingerprint
import com.safewifi.app.domain.model.AdvancedWifiFeatures
import com.safewifi.app.domain.model.OfficialWifi
import com.safewifi.app.domain.model.RiskAnalysisInput
import com.safewifi.app.domain.model.RttObservation
import com.safewifi.app.domain.model.WipsAlert
import com.safewifi.app.domain.model.WipsSeverity
import com.safewifi.app.domain.model.WifiAp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RiskAnalyzerTest {
    private val analyzer = RiskAnalyzer()

    @Test
    fun riskLevelThresholdsMatchPolicy() {
        assertEquals("정상 가능성 높음", analyzer.levelForScore(0))
        assertEquals("정상 가능성 높음", analyzer.levelForScore(29))
        assertEquals("주의", analyzer.levelForScore(30))
        assertEquals("주의", analyzer.levelForScore(59))
        assertEquals("Evil Twin 의심", analyzer.levelForScore(60))
        assertEquals("Evil Twin 의심", analyzer.levelForScore(89))
        assertEquals("고위험 Evil Twin 의심", analyzer.levelForScore(90))
    }

    @Test
    fun scoresMultipleSuspicionSignals() {
        val result = analyzer.analyze(
            RiskAnalysisInput(
                ap = WifiAp(
                    ssid = "SEOUL_Secure",
                    bssid = "A8:BB:CC:11:22:33",
                    oui = "A8:BB:CC",
                    capabilities = "[ESS]",
                    frequency = 5200,
                    rssi = -30,
                    timestamp = 1,
                    informationElementHash = "new-hash",
                    scannedAt = 1
                ),
                officialWifis = listOf(
                    OfficialWifi(
                        ssid = "SEOUL_Secure",
                        locationName = "서울",
                        address = "서울",
                        provider = "Mock",
                        securityType = "WPA2"
                    )
                ),
                fingerprints = listOf(
                    ApFingerprint(
                        ssid = "SEOUL_Secure",
                        bssid = "11:22:33:44:55:66",
                        oui = "11:22:33",
                        securityType = "WPA2",
                        frequency = 2412,
                        avgRssi = -60.0,
                        rssiVariance = 2.0,
                        informationElementHash = "old-hash",
                        locationGroup = null,
                        trusted = true,
                        createdAt = 1
                    )
                ),
                captivePortalReported = true,
                sensitiveLoginRequested = true
            )
        )

        assertEquals(245, result.score)
        assertEquals("고위험 Evil Twin 의심", result.level)
        assertTrue(result.reasons.any { it.contains("OPEN") })
        assertTrue(result.recommendations.contains("해당 Wi-Fi에 연결하지 마세요."))
        assertEquals("ML 고위험 패턴", result.mlAssessment?.label)
    }

    @Test
    fun similarOfficialSsidAddsSimilarityScoreWithoutCertaintyClaim() {
        val result = analyzer.analyze(
            RiskAnalysisInput(
                ap = WifiAp(
                    ssid = "Korea_Free_WiFi_Login",
                    bssid = "AA:BB:CC:11:22:33",
                    oui = "AA:BB:CC",
                    capabilities = "[ESS]",
                    frequency = 2412,
                    rssi = -55,
                    timestamp = 1,
                    informationElementHash = null,
                    scannedAt = 1
                ),
                officialWifis = listOf(
                    OfficialWifi(
                        ssid = "Korea_Free_WiFi",
                        locationName = "전국",
                        address = "대한민국",
                        provider = "Mock",
                        securityType = "OPEN"
                    )
                ),
                fingerprints = emptyList()
            )
        )

        assertEquals(60, result.score)
        assertEquals("Evil Twin 의심", result.level)
    }

    @Test
    fun detectsSameSsidBssidWithChannelAndInformationElementDrift() {
        val trustedLikeAp = wifiAp(
            ssid = "SEOUL_Secure",
            bssid = "24:6F:28:10:20:30",
            capabilities = "[WPA2-PSK-CCMP][RSN][ESS]",
            frequency = 5180,
            rssi = -58,
            informationElementHash = "official-ie"
        )
        val suspiciousTwin = trustedLikeAp.copy(
            frequency = 2412,
            rssi = -29,
            informationElementHash = "different-ie",
            scannedAt = 2
        )

        val result = analyzer.analyze(
            RiskAnalysisInput(
                ap = suspiciousTwin,
                officialWifis = listOf(seoulSecureOfficial()),
                fingerprints = emptyList(),
                sessionAps = listOf(trustedLikeAp, suspiciousTwin)
            )
        )

        assertEquals(60, result.score)
        assertEquals("Evil Twin 의심", result.level)
        assertTrue(result.reasons.any { it.contains("채널") })
        assertTrue(result.reasons.any { it.contains("정보 요소") })
    }

    @Test
    fun usesRttAndWipsAsOptionalExternalSignals() {
        val ap = wifiAp(
            ssid = "SEOUL_Secure",
            bssid = "24:6F:28:10:20:30",
            capabilities = "[WPA2-PSK-CCMP][RSN][ESS]"
        )

        val result = analyzer.analyze(
            RiskAnalysisInput(
                ap = ap,
                officialWifis = listOf(seoulSecureOfficial()),
                fingerprints = emptyList(),
                rttObservations = listOf(
                    RttObservation(
                        ssid = ap.ssid,
                        bssid = ap.bssid,
                        medianRttMillis = 28.0,
                        expectedRttMillis = 4.0,
                        ftmResponderSupported = true,
                        measuredAt = 1
                    )
                ),
                wipsAlerts = listOf(
                    WipsAlert(
                        ssid = ap.ssid,
                        bssid = ap.bssid,
                        severity = WipsSeverity.MEDIUM,
                        type = "BSSID_SPOOF_SUSPECTED",
                        message = "같은 BSSID의 채널/정보 요소 불일치가 보고되었습니다.",
                        reportedAt = 1
                    )
                )
            )
        )

        assertEquals(80, result.score)
        assertEquals("Evil Twin 의심", result.level)
        assertTrue(result.reasons.any { it.contains("RTT") })
        assertTrue(result.reasons.any { it.contains("WIPS") })
        assertTrue((result.mlAssessment?.probability ?: 0.0) >= 0.65)
    }

    @Test
    fun detectsLargeRssiSpreadForSameSsidAcrossBssids() {
        val distantAp = wifiAp(
            ssid = "SEOUL_Secure",
            bssid = "24:6F:28:10:20:30",
            rssi = -72
        )
        val nearAp = wifiAp(
            ssid = "SEOUL_Secure",
            bssid = "A8:BB:CC:10:20:30",
            rssi = -27
        )

        val result = analyzer.analyze(
            RiskAnalysisInput(
                ap = nearAp,
                officialWifis = listOf(seoulSecureOfficial()),
                fingerprints = emptyList(),
                sessionAps = listOf(distantAp, nearAp)
            )
        )

        assertEquals(35, result.score)
        assertEquals("주의", result.level)
        assertTrue(result.reasons.any { it.contains("RSSI") })
    }

    @Test
    fun detectsAdvancedBeaconAndRadioFingerprintDrift() {
        val baseline = wifiAp(
            ssid = "SEOUL_Secure",
            bssid = "24:6F:28:10:20:30",
            informationElementHash = null,
            advanced = AdvancedWifiFeatures(
                channelWidth = 2,
                centerFrequency0 = 5210,
                wifiStandard = "802.11ax",
                is80211mcResponder = true,
                informationElementIdSignature = "0-1-3-45-48-191-221"
            )
        )
        val lookalike = baseline.copy(
            frequency = 2412,
            scannedAt = 2,
            advanced = AdvancedWifiFeatures(
                channelWidth = 0,
                centerFrequency0 = 2412,
                wifiStandard = "802.11n",
                is80211mcResponder = false,
                informationElementIdSignature = "0-1-3-48-50-221"
            )
        )

        val result = analyzer.analyze(
            RiskAnalysisInput(
                ap = lookalike,
                officialWifis = listOf(seoulSecureOfficial()),
                fingerprints = emptyList(),
                sessionAps = listOf(baseline, lookalike)
            )
        )

        assertEquals(90, result.score)
        assertEquals("고위험 Evil Twin 의심", result.level)
        assertTrue(result.reasons.any { it.contains("Beacon IE 구조") })
        assertTrue(result.reasons.any { it.contains("채널 폭") })
        assertTrue(result.reasons.any { it.contains("FTM") })
    }

    @Test
    fun detectsStealthTwinWithSameVisibleIdentity() {
        val officialLike = wifiAp(
            ssid = "Korea_Free_WiFi",
            bssid = "C0:25:A5:10:20:31",
            capabilities = "[ESS]",
            frequency = 2462,
            rssi = -54,
            informationElementHash = "official-fingerprint",
            advanced = AdvancedWifiFeatures(
                channelWidth = 0,
                centerFrequency0 = 2462,
                wifiStandard = "802.11n",
                is80211mcResponder = true,
                informationElementIdSignature = "0-1-3-7-50-127-221",
                vendorOuiSummary = "00:50:F2, 50:6F:9A"
            )
        )
        val stealthTwin = officialLike.copy(
            rssi = -41,
            informationElementHash = "stealth-twin-fingerprint",
            scannedAt = 2,
            advanced = AdvancedWifiFeatures(
                channelWidth = 0,
                centerFrequency0 = 2462,
                wifiStandard = "802.11n",
                is80211mcResponder = false,
                informationElementIdSignature = "0-1-3-50-7-127-221",
                vendorOuiSummary = "00:50:F2, 50:6F:9A"
            )
        )

        val result = analyzer.analyze(
            RiskAnalysisInput(
                ap = stealthTwin,
                officialWifis = listOf(
                    OfficialWifi(
                        ssid = "Korea_Free_WiFi",
                        locationName = "전국",
                        address = "대한민국",
                        provider = "Mock",
                        securityType = "OPEN"
                    )
                ),
                fingerprints = emptyList(),
                sessionAps = listOf(officialLike, stealthTwin)
            )
        )

        assertEquals(85, result.score)
        assertEquals("Evil Twin 의심", result.level)
        assertTrue(result.reasons.any { it.contains("정보 요소 해시") })
        assertTrue(result.reasons.any { it.contains("Beacon IE 구조") })
        assertTrue(result.reasons.any { it.contains("FTM") })
    }

    private fun seoulSecureOfficial(): OfficialWifi {
        return OfficialWifi(
            ssid = "SEOUL_Secure",
            locationName = "서울",
            address = "서울",
            provider = "Mock",
            securityType = "WPA2"
        )
    }

    private fun wifiAp(
        ssid: String,
        bssid: String,
        capabilities: String = "[WPA2-PSK-CCMP][RSN][ESS]",
        frequency: Int = 5180,
        rssi: Int = -55,
        informationElementHash: String? = null,
        advanced: AdvancedWifiFeatures = AdvancedWifiFeatures()
    ): WifiAp {
        return WifiAp(
            ssid = ssid,
            bssid = bssid,
            oui = bssid.split(":").take(3).joinToString(":"),
            capabilities = capabilities,
            frequency = frequency,
            rssi = rssi,
            timestamp = 1,
            informationElementHash = informationElementHash,
            scannedAt = 1,
            advanced = advanced
        )
    }
}
