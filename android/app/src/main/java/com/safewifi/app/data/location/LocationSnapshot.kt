package com.safewifi.app.data.location

data class LocationSnapshot(
    val latitude: Double?,
    val longitude: Double?,
    val accuracyMeters: Float?,
    val provider: String?,
    val collectedAt: Long,
    val message: String
) {
    val hasCoordinate: Boolean = latitude != null && longitude != null
}
