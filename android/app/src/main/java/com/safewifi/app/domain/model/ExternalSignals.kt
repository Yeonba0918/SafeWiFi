package com.safewifi.app.domain.model

enum class WipsSeverity {
    LOW,
    MEDIUM,
    HIGH
}

data class RttObservation(
    val ssid: String,
    val bssid: String,
    val medianRttMillis: Double,
    val expectedRttMillis: Double?,
    val ftmResponderSupported: Boolean,
    val measuredAt: Long
)

data class WipsAlert(
    val ssid: String,
    val bssid: String?,
    val severity: WipsSeverity,
    val type: String,
    val message: String,
    val reportedAt: Long
)
