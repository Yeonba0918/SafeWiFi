package com.safewifi.app.core.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.safewifi.app.domain.model.CaptivePortalSignal
import com.safewifi.app.domain.model.CaptivePortalState

class CaptivePortalDetector(private val context: Context) {
    fun checkStatus(): CaptivePortalSignal {
        val checkedAt = System.currentTimeMillis()
        return runCatching {
            val manager = context.getSystemService(ConnectivityManager::class.java)
                ?: return@runCatching CaptivePortalSignal(
                    state = CaptivePortalState.UNKNOWN,
                    detected = false,
                    validated = false,
                    checkedAt = checkedAt,
                    message = "네트워크 상태를 확인할 수 없습니다."
                )
            val network = manager.activeNetwork
                ?: return@runCatching CaptivePortalSignal(
                    state = CaptivePortalState.NO_ACTIVE_NETWORK,
                    detected = false,
                    validated = false,
                    checkedAt = checkedAt,
                    message = "현재 활성 네트워크가 없습니다."
                )
            val capabilities = manager.getNetworkCapabilities(network)
                ?: return@runCatching CaptivePortalSignal(
                    state = CaptivePortalState.UNKNOWN,
                    detected = false,
                    validated = false,
                    checkedAt = checkedAt,
                    message = "활성 네트워크의 세부 상태를 확인할 수 없습니다."
                )

            val captivePortal = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_CAPTIVE_PORTAL)
            val validated = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            val wifiTransport = capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)

            when {
                captivePortal -> CaptivePortalSignal(
                    state = CaptivePortalState.DETECTED,
                    detected = true,
                    validated = false,
                    checkedAt = checkedAt,
                    message = "Android가 캡티브 포털 또는 로그인 네트워크 가능성을 보고했습니다."
                )
                validated -> CaptivePortalSignal(
                    state = CaptivePortalState.VALIDATED_INTERNET,
                    detected = false,
                    validated = true,
                    checkedAt = checkedAt,
                    message = "현재 네트워크는 Android 인터넷 연결 검증을 통과했습니다."
                )
                wifiTransport -> CaptivePortalSignal(
                    state = CaptivePortalState.WIFI_NOT_VALIDATED,
                    detected = false,
                    validated = false,
                    checkedAt = checkedAt,
                    message = "현재 Wi-Fi가 인터넷 검증을 통과하지 못했습니다. 포털, 차단망, 오프라인 AP일 수 있습니다."
                )
                else -> CaptivePortalSignal(
                    state = CaptivePortalState.UNKNOWN,
                    detected = false,
                    validated = false,
                    checkedAt = checkedAt,
                    message = "현재 활성 네트워크가 Wi-Fi인지 명확하지 않습니다."
                )
            }
        }.getOrElse {
            CaptivePortalSignal(
                state = CaptivePortalState.UNKNOWN,
                detected = false,
                validated = false,
                checkedAt = checkedAt,
                message = "네트워크 상태 확인 중 오류가 발생했습니다."
            )
        }
    }

    fun isCaptivePortalLikely(): Boolean {
        return checkStatus().detected
    }
}
