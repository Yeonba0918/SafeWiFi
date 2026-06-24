package com.safewifi.app.domain.model

data class OfficialWifi(
    val id: Long = 0,
    val ssid: String,
    val locationName: String,
    val address: String,
    val provider: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val securityType: String? = null,
    val dataDate: String? = null
)
