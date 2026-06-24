package com.safewifi.app.data.wifi

import com.safewifi.app.domain.model.RiskResult
import com.safewifi.app.domain.model.WifiAp

data class WifiScanAttempt(
    val attempt: Int,
    val success: Boolean,
    val message: String,
    val results: List<WifiAp>
)

sealed interface WifiScannerEvent {
    data class AttemptFinished(val attempt: WifiScanAttempt, val totalAttempts: Int) : WifiScannerEvent
    data class Finished(val attempts: List<WifiScanAttempt>) : WifiScannerEvent
    data class Failed(val message: String) : WifiScannerEvent
}

data class ApRisk(
    val ap: WifiAp,
    val risk: RiskResult
)

sealed interface ScanProgress {
    data object Started : ScanProgress
    data class Step(val attempt: Int, val totalAttempts: Int, val message: String, val resultCount: Int) : ScanProgress
    data class Finished(
        val scanSessionId: Long,
        val apRisks: List<ApRisk>,
        val messages: List<String>
    ) : ScanProgress
    data class Failed(val message: String) : ScanProgress
}
