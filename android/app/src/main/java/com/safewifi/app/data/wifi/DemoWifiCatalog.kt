package com.safewifi.app.data.wifi

import com.safewifi.app.domain.model.AdvancedWifiFeatures
import com.safewifi.app.domain.model.WifiAp
import com.safewifi.app.domain.wifi.OuiExtractor

object DemoWifiCatalog {
    fun appendIfSparse(realResults: List<WifiAp>, scannedAt: Long): List<WifiAp> {
        val uniqueCount = realResults.distinctBy { it.ssid to it.bssid.uppercase() }.size
        if (uniqueCount >= 3) return realResults

        val existingKeys = realResults.map { it.ssid to it.bssid.uppercase() }.toSet()
        val demos = sampleAccessPoints(scannedAt).filterNot { it.ssid to it.bssid.uppercase() in existingKeys }
        return realResults + demos
    }

    private fun sampleAccessPoints(scannedAt: Long): List<WifiAp> {
        return listOf(
            sample(
                ssid = "Public WiFi Free",
                bssid = "02:11:22:33:44:55",
                capabilities = "[ESS]",
                frequency = 2412,
                rssi = -67,
                hash = "demo-official-open",
                advanced = AdvancedWifiFeatures(
                    channelWidth = 0,
                    centerFrequency0 = 2412,
                    wifiStandard = "legacy",
                    is80211mcResponder = false,
                    informationElementCount = 5,
                    informationElementIdSignature = "0-1-3-48-221",
                    vendorOuiSummary = "00:50:F2"
                ),
                scannedAt = scannedAt
            ),
            sample(
                ssid = "SEOUL_Secure",
                bssid = "24:6F:28:10:20:30",
                capabilities = "[WPA2-PSK-CCMP][RSN][ESS]",
                frequency = 5180,
                rssi = -58,
                hash = "demo-seoul-secure",
                advanced = AdvancedWifiFeatures(
                    channelWidth = 2,
                    centerFrequency0 = 5210,
                    wifiStandard = "802.11ax",
                    is80211mcResponder = true,
                    isPasspointNetwork = false,
                    informationElementCount = 9,
                    informationElementIdSignature = "0-1-3-5-7-45-48-191-221",
                    vendorOuiSummary = "00:17:F2, 50:6F:9A"
                ),
                scannedAt = scannedAt
            ),
            sample(
                ssid = "SEOUL_Secure",
                bssid = "24:6F:28:10:20:30",
                capabilities = "[WPA2-PSK-CCMP][RSN][ESS]",
                frequency = 2412,
                rssi = -29,
                hash = "demo-seoul-secure-lookalike",
                advanced = AdvancedWifiFeatures(
                    channelWidth = 0,
                    centerFrequency0 = 2412,
                    wifiStandard = "802.11n",
                    is80211mcResponder = false,
                    isPasspointNetwork = false,
                    informationElementCount = 6,
                    informationElementIdSignature = "0-1-3-48-50-221",
                    vendorOuiSummary = "00:50:F2"
                ),
                scannedAt = scannedAt + 1
            ),
            sample(
                ssid = "SEOUL Secure Login",
                bssid = "66:77:88:AA:BB:CC",
                capabilities = "[ESS]",
                frequency = 2412,
                rssi = -31,
                hash = "demo-evil-twin-open",
                advanced = AdvancedWifiFeatures(
                    channelWidth = 0,
                    centerFrequency0 = 2412,
                    wifiStandard = "802.11n",
                    is80211mcResponder = false,
                    informationElementCount = 4,
                    informationElementIdSignature = "0-1-3-221",
                    vendorOuiSummary = "00:50:F2"
                ),
                scannedAt = scannedAt
            ),
            sample(
                ssid = "Korea_Free_WiFi_Coupon",
                bssid = "7A:7B:7C:01:02:03",
                capabilities = "[ESS]",
                frequency = 2462,
                rssi = -43,
                hash = "demo-lure-coupon",
                advanced = AdvancedWifiFeatures(
                    channelWidth = 0,
                    centerFrequency0 = 2462,
                    wifiStandard = "802.11n",
                    is80211mcResponder = false,
                    informationElementCount = 4,
                    informationElementIdSignature = "0-1-3-221",
                    vendorOuiSummary = "00:50:F2"
                ),
                scannedAt = scannedAt
            ),
            sample(
                ssid = "Korea_Free_WiFi",
                bssid = "C0:25:A5:10:20:31",
                capabilities = "[ESS]",
                frequency = 2462,
                rssi = -54,
                hash = "demo-korea-free-official-fingerprint",
                advanced = AdvancedWifiFeatures(
                    channelWidth = 0,
                    centerFrequency0 = 2462,
                    wifiStandard = "802.11n",
                    is80211mcResponder = true,
                    isPasspointNetwork = false,
                    informationElementCount = 7,
                    informationElementIdSignature = "0-1-3-7-50-127-221",
                    vendorOuiSummary = "00:50:F2, 50:6F:9A"
                ),
                scannedAt = scannedAt
            ),
            sample(
                ssid = "Korea_Free_WiFi",
                bssid = "C0:25:A5:10:20:31",
                capabilities = "[ESS]",
                frequency = 2462,
                rssi = -41,
                hash = "demo-korea-free-stealth-twin-fingerprint",
                advanced = AdvancedWifiFeatures(
                    channelWidth = 0,
                    centerFrequency0 = 2462,
                    wifiStandard = "802.11n",
                    is80211mcResponder = false,
                    isPasspointNetwork = false,
                    informationElementCount = 7,
                    informationElementIdSignature = "0-1-3-50-7-127-221",
                    vendorOuiSummary = "00:50:F2, 50:6F:9A"
                ),
                scannedAt = scannedAt + 2
            ),
            sample(
                ssid = "Korea_Free_WiFi",
                bssid = "FA:4E:8D:10:20:32",
                capabilities = "[ESS]",
                frequency = 2412,
                rssi = -10,
                hash = "demo-korea-free-same-ssid-caution-fingerprint",
                advanced = AdvancedWifiFeatures(
                    channelWidth = 0,
                    centerFrequency0 = 2412,
                    wifiStandard = "802.11n",
                    is80211mcResponder = false,
                    isPasspointNetwork = false,
                    informationElementCount = 6,
                    informationElementIdSignature = "0-1-3-50-221-255",
                    vendorOuiSummary = "DA:A1:19"
                ),
                scannedAt = scannedAt + 3
            ),
            sample(
                ssid = "Daejeon_Free_WiFi",
                bssid = "A0:B1:C2:AA:BB:CC",
                capabilities = "[ESS]",
                frequency = 2437,
                rssi = -72,
                hash = "demo-daejeon-open",
                advanced = AdvancedWifiFeatures(
                    channelWidth = 0,
                    centerFrequency0 = 2437,
                    wifiStandard = "802.11n",
                    is80211mcResponder = false,
                    informationElementCount = 5,
                    informationElementIdSignature = "0-1-3-50-221",
                    vendorOuiSummary = "00:50:F2"
                ),
                scannedAt = scannedAt
            )
        )
    }

    private fun sample(
        ssid: String,
        bssid: String,
        capabilities: String,
        frequency: Int,
        rssi: Int,
        hash: String,
        advanced: AdvancedWifiFeatures = AdvancedWifiFeatures(),
        scannedAt: Long
    ): WifiAp {
        return WifiAp(
            ssid = ssid,
            bssid = bssid,
            oui = OuiExtractor.extract(bssid),
            capabilities = capabilities,
            frequency = frequency,
            rssi = rssi,
            timestamp = scannedAt * 1_000L,
            informationElementHash = hash,
            scannedAt = scannedAt,
            advanced = advanced
        )
    }
}
