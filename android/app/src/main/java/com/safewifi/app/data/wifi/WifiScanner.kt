package com.safewifi.app.data.wifi

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.wifi.ScanResult
import android.net.wifi.WifiManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.safewifi.app.domain.model.AdvancedWifiFeatures
import com.safewifi.app.core.permissions.PermissionManager
import com.safewifi.app.domain.model.WifiAp
import com.safewifi.app.domain.wifi.InformationElementHasher
import com.safewifi.app.domain.wifi.OuiExtractor
import java.nio.ByteBuffer
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

class WifiScanner(
    private val context: Context,
    private val permissionManager: PermissionManager
) {
    private val wifiManager: WifiManager? = context.applicationContext.getSystemService(WifiManager::class.java)

    fun runLimitedScanSession(
        scanCount: Int = 3,
        intervalMillis: Long = 10_000L
    ): Flow<WifiScannerEvent> = flow {
        if (!permissionManager.hasScanPermissions()) {
            emit(WifiScannerEvent.Failed("Wi-Fi 검사를 위한 권한이 아직 허용되지 않았습니다."))
            return@flow
        }
        if (!permissionManager.isLocationServiceEnabled()) {
            emit(WifiScannerEvent.Failed("Android 정책상 주변 Wi-Fi 스캔에는 위치 서비스가 켜져 있어야 합니다."))
            return@flow
        }
        if (wifiManager == null) {
            emit(WifiScannerEvent.Failed("이 기기에서 Wi-Fi 관리자를 사용할 수 없습니다."))
            return@flow
        }

        val attempts = mutableListOf<WifiScanAttempt>()
        repeat(scanCount) { index ->
            val attempt = performSingleScan(index + 1)
            attempts += attempt
            emit(WifiScannerEvent.AttemptFinished(attempt, scanCount))
            if (index < scanCount - 1) delay(intervalMillis)
        }
        emit(WifiScannerEvent.Finished(attempts))
    }

    @SuppressLint("MissingPermission")
    private suspend fun performSingleScan(attempt: Int): WifiScanAttempt = withContext(Dispatchers.Main.immediate) {
        val manager = wifiManager ?: return@withContext WifiScanAttempt(
            attempt = attempt,
            success = false,
            message = "Wi-Fi 관리자를 사용할 수 없습니다.",
            results = emptyList()
        )

        val deferred = CompletableDeferred<Boolean>()
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                val updated = intent.getBooleanExtra(WifiManager.EXTRA_RESULTS_UPDATED, false)
                if (!deferred.isCompleted) deferred.complete(updated)
            }
        }

        var registered = false
        try {
            ContextCompat.registerReceiver(
                context,
                receiver,
                IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            registered = true

            @Suppress("DEPRECATION")
            val startAccepted = manager.startScan()
            if (!startAccepted) {
                val cached = readScanResults(manager)
                return@withContext WifiScanAttempt(
                    attempt = attempt,
                    success = cached.isNotEmpty(),
                    message = "Android 스캔 제한 또는 기기 상태 때문에 새 스캔 요청이 거부되었습니다. 저장된 결과를 사용합니다.",
                    results = cached
                )
            }

            val updated = withTimeoutOrNull(12_000L) { deferred.await() }
            val results = readScanResults(manager)
            val message = when {
                updated == true -> "스캔 결과를 수신했습니다."
                updated == false -> "스캔 알림은 받았지만 새 결과가 없을 수 있습니다."
                else -> "스캔 응답 시간이 초과되었습니다. 사용 가능한 결과만 표시합니다."
            }
            WifiScanAttempt(
                attempt = attempt,
                success = updated == true || results.isNotEmpty(),
                message = message,
                results = results
            )
        } catch (securityException: SecurityException) {
            WifiScanAttempt(
                attempt = attempt,
                success = false,
                message = "권한 문제로 스캔할 수 없습니다: ${securityException.message.orEmpty()}",
                results = emptyList()
            )
        } finally {
            if (registered) {
                runCatching { context.unregisterReceiver(receiver) }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun readScanResults(manager: WifiManager): List<WifiAp> {
        return runCatching { manager.scanResults.orEmpty().mapNotNull { it.toWifiAp() } }.getOrElse { emptyList() }
    }

    private fun ScanResult.toWifiAp(): WifiAp? {
        val normalizedSsid = safeSsid().takeIf { it.isNotBlank() && it != "<unknown ssid>" } ?: return null
        val normalizedBssid = BSSID?.uppercase() ?: return null
        val now = System.currentTimeMillis()
        val informationElements = informationElementSnapshots()
        return WifiAp(
            ssid = normalizedSsid,
            bssid = normalizedBssid,
            oui = OuiExtractor.extract(normalizedBssid),
            capabilities = capabilities.orEmpty(),
            frequency = frequency,
            rssi = level,
            timestamp = timestamp,
            informationElementHash = InformationElementHasher.hash(informationElements.map { it.bytes }),
            scannedAt = now,
            advanced = advancedFeatures(informationElements)
        )
    }

    private fun ScanResult.safeSsid(): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            wifiSsid?.toString()?.trim('"') ?: SSID.orEmpty()
        } else {
            @Suppress("DEPRECATION")
            SSID.orEmpty()
        }
    }

    private fun ScanResult.informationElementSnapshots(): List<InformationElementSnapshot> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return emptyList()
        val method = javaClass.methods.firstOrNull { it.name == "getInformationElements" && it.parameterTypes.isEmpty() }
            ?: return emptyList()
        val rawElements = runCatching { method.invoke(this) }.getOrNull() ?: return emptyList()
        val iterable = when (rawElements) {
            is Iterable<*> -> rawElements
            is Array<*> -> rawElements.asIterable()
            else -> return emptyList()
        }
        return iterable.mapNotNull { element ->
            element ?: return@mapNotNull null
            val bytes = element.readBytes() ?: return@mapNotNull null
            InformationElementSnapshot(
                id = element.readInt("getId", "id"),
                idExt = element.readInt("getIdExt", "idExt"),
                bytes = bytes
            )
        }
    }

    private fun ScanResult.advancedFeatures(elements: List<InformationElementSnapshot>): AdvancedWifiFeatures {
        return AdvancedWifiFeatures(
            channelWidth = channelWidth.takeIf { it >= 0 },
            centerFrequency0 = centerFreq0.takeIf { it > 0 },
            centerFrequency1 = centerFreq1.takeIf { it > 0 },
            wifiStandard = wifiStandardLabel(readInt("getWifiStandard", "wifiStandard")),
            is80211mcResponder = readBoolean("is80211mcResponder", "is80211mcResponder"),
            isPasspointNetwork = readBoolean("isPasspointNetwork", "isPasspointNetwork"),
            informationElementCount = elements.size.takeIf { it > 0 },
            informationElementIdSignature = elements.idSignature(),
            vendorOuiSummary = elements.vendorOuiSummary()
        )
    }

    private fun List<InformationElementSnapshot>.idSignature(): String? {
        if (isEmpty()) return null
        return joinToString("-") { element ->
            val id = element.id?.toString() ?: "?"
            val idExt = element.idExt?.let { ".$it" }.orEmpty()
            "$id$idExt"
        }
    }

    private fun List<InformationElementSnapshot>.vendorOuiSummary(): String? {
        val ouis = filter { it.id == VENDOR_SPECIFIC_IE_ID && it.bytes.size >= 3 }
            .map { it.bytes.take(3).joinToString(":") { byte -> "%02X".format(byte) } }
            .distinct()
        return ouis.takeIf { it.isNotEmpty() }?.joinToString(", ")
    }

    private fun Any.readBytes(): ByteArray? {
        val getBytes = javaClass.methods.firstOrNull { it.name == "getBytes" && it.parameterTypes.isEmpty() }
        val fromMethod = runCatching { getBytes?.invoke(this) }.getOrNull()
        return when (fromMethod) {
            is ByteArray -> fromMethod
            is ByteBuffer -> fromMethod.toByteArray()
            else -> runCatching {
                javaClass.fields.firstOrNull { it.name == "bytes" }?.get(this) as? ByteArray
            }.getOrNull()
        }
    }

    private fun ByteBuffer.toByteArray(): ByteArray {
        val copy = asReadOnlyBuffer()
        val bytes = ByteArray(copy.remaining())
        copy.get(bytes)
        return bytes
    }

    private fun Any.readInt(methodName: String, fieldName: String): Int? {
        val fromMethod = runCatching {
            javaClass.methods.firstOrNull { it.name == methodName && it.parameterTypes.isEmpty() }?.invoke(this) as? Int
        }.getOrNull()
        if (fromMethod != null) return fromMethod
        return runCatching { javaClass.fields.firstOrNull { it.name == fieldName }?.get(this) as? Int }.getOrNull()
    }

    private fun Any.readBoolean(methodName: String, fieldName: String): Boolean? {
        val fromMethod = runCatching {
            javaClass.methods.firstOrNull { it.name == methodName && it.parameterTypes.isEmpty() }?.invoke(this) as? Boolean
        }.getOrNull()
        if (fromMethod != null) return fromMethod
        return runCatching { javaClass.fields.firstOrNull { it.name == fieldName }?.get(this) as? Boolean }.getOrNull()
    }

    private fun wifiStandardLabel(code: Int?): String? {
        if (code == null || code == 0) return null
        val matchedName = ScanResult::class.java.fields
            .firstOrNull { field ->
                field.name.startsWith("WIFI_STANDARD_") &&
                    runCatching { field.getInt(null) == code }.getOrDefault(false)
            }
            ?.name
            ?.removePrefix("WIFI_STANDARD_")
            ?.lowercase()
            ?.replace("11", "802.11")
            ?.replace("legacy", "legacy")
        return matchedName ?: "Wi-Fi 표준 코드 $code"
    }

    private data class InformationElementSnapshot(
        val id: Int?,
        val idExt: Int?,
        val bytes: ByteArray
    )

    private companion object {
        private const val VENDOR_SPECIFIC_IE_ID = 221
    }
}
