package com.safewifi.app.domain.model

data class WifiAp(
    val ssid: String,
    val bssid: String,
    val oui: String,
    val capabilities: String,
    val frequency: Int,
    val rssi: Int,
    val timestamp: Long,
    val informationElementHash: String?,
    val scannedAt: Long,
    val advanced: AdvancedWifiFeatures = AdvancedWifiFeatures()
)
