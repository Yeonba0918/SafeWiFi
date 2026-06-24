package com.safewifi.app.data.security

import com.safewifi.app.domain.model.RttObservation
import com.safewifi.app.domain.model.WipsAlert
import com.safewifi.app.domain.model.WipsSeverity

class MockExternalSignalRepository(
    private val demoEnabled: Boolean
) : ExternalSignalRepository {
    override suspend fun getRttObservations(): List<RttObservation> {
        if (!demoEnabled) return emptyList()
        val now = System.currentTimeMillis()
        return listOf(
            RttObservation(
                ssid = "SEOUL_Secure",
                bssid = "24:6F:28:10:20:30",
                medianRttMillis = 28.0,
                expectedRttMillis = 4.0,
                ftmResponderSupported = true,
                measuredAt = now
            )
        )
    }

    override suspend fun getWipsAlerts(): List<WipsAlert> {
        if (!demoEnabled) return emptyList()
        val now = System.currentTimeMillis()
        return listOf(
            WipsAlert(
                ssid = "SEOUL_Secure",
                bssid = "24:6F:28:10:20:30",
                severity = WipsSeverity.MEDIUM,
                type = "BSSID_SPOOF_SUSPECTED",
                message = "데모 WIPS: 같은 BSSID의 채널/정보 요소 불일치가 보고되었습니다.",
                reportedAt = now
            )
        )
    }
}
