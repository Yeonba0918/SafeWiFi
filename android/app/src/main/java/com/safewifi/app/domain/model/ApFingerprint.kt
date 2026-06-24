package com.safewifi.app.domain.model

data class ApFingerprint(
    val id: Long = 0,
    val ssid: String,
    val bssid: String,
    val oui: String,
    val securityType: String,
    val frequency: Int,
    val avgRssi: Double,
    val rssiVariance: Double,
    val informationElementHash: String?,
    val locationGroup: String?,
    val trusted: Boolean,
    val createdAt: Long
)
