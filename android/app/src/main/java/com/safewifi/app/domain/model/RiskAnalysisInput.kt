package com.safewifi.app.domain.model

data class RiskAnalysisInput(
    val ap: WifiAp,
    val officialWifis: List<OfficialWifi>,
    val fingerprints: List<ApFingerprint>,
    val sessionAps: List<WifiAp> = emptyList(),
    val rttObservations: List<RttObservation> = emptyList(),
    val wipsAlerts: List<WipsAlert> = emptyList(),
    val captivePortalSignal: CaptivePortalSignal? = null,
    val captivePortalReported: Boolean = false,
    val captivePortalDetected: Boolean = false,
    val sensitiveLoginRequested: Boolean = false
)
