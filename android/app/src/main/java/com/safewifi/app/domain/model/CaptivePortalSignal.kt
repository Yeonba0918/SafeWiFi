package com.safewifi.app.domain.model

enum class CaptivePortalState {
    DETECTED,
    VALIDATED_INTERNET,
    WIFI_NOT_VALIDATED,
    NO_ACTIVE_NETWORK,
    UNKNOWN
}

data class CaptivePortalSignal(
    val state: CaptivePortalState,
    val detected: Boolean,
    val validated: Boolean,
    val checkedAt: Long,
    val message: String
)
