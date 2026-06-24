package com.safewifi.app.domain.ml

import com.safewifi.app.domain.model.ApFingerprint
import com.safewifi.app.domain.model.MlRiskAssessment
import com.safewifi.app.domain.model.RiskAnalysisInput
import com.safewifi.app.domain.model.SecurityType
import com.safewifi.app.domain.model.WifiAp
import com.safewifi.app.domain.model.WipsSeverity
import com.safewifi.app.domain.wifi.BssidInspector
import com.safewifi.app.domain.wifi.SecurityTypeParser
import com.safewifi.app.domain.wifi.SsidSimilarity
import com.safewifi.app.domain.wifi.SsidSimilarityClass
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.min

interface MlRiskClassifier {
    fun classify(input: RiskAnalysisInput, heuristicScore: Int): MlRiskAssessment
}

class OfflineMlRiskClassifier : MlRiskClassifier {
    override fun classify(input: RiskAnalysisInput, heuristicScore: Int): MlRiskAssessment {
        val features = extractFeatures(input, heuristicScore)
        val weightedSum = -2.35 + features.sumOf { it.value * it.weight }
        val probability = 1.0 / (1.0 + exp(-weightedSum))
        val label = when {
            probability >= 0.85 -> "ML 고위험 패턴"
            probability >= 0.65 -> "ML 주의 패턴"
            else -> "ML 낮은 의심 패턴"
        }
        val topSignals = features
            .filter { it.value > 0.0 }
            .sortedByDescending { it.value * it.weight }
            .take(4)
            .map { it.name }

        return MlRiskAssessment(
            label = label,
            probability = probability.coerceIn(0.0, 1.0),
            topSignals = topSignals
        )
    }

    private fun extractFeatures(input: RiskAnalysisInput, heuristicScore: Int): List<MlFeature> {
        val ap = input.ap
        val currentSecurity = SecurityTypeParser.parse(ap.capabilities)
        val exactOfficial = input.officialWifis.firstOrNull { SsidSimilarity.isExact(ap.ssid, it.ssid) }
        val similarOfficial = input.officialWifis.firstOrNull {
            SsidSimilarity.classify(ap.ssid, it.ssid).classification == SsidSimilarityClass.SIMILAR
        }
        val trustedFingerprints = input.fingerprints.filter { SsidSimilarity.isExact(ap.ssid, it.ssid) && it.trusted }
        val sameBssidTrusted = input.fingerprints.filter { it.trusted && it.bssid.equals(ap.bssid, ignoreCase = true) }
        val sessionAps = input.sessionAps.ifEmpty { listOf(ap) }
        val sameBssidSession = sessionAps.filter { it.bssid.equals(ap.bssid, ignoreCase = true) }
        val sameIdentitySession = sameBssidSession.filter { SsidSimilarity.isExact(it.ssid, ap.ssid) }
        val sameSsidSession = sessionAps.filter { SsidSimilarity.isExact(it.ssid, ap.ssid) }

        val officialSecureOpen = exactOfficial?.let {
            SecurityTypeParser.parseSecurityTypeName(it.securityType).isSecure && currentSecurity == SecurityType.OPEN
        } ?: false
        val trustedOuiMismatch = trustedFingerprints.isNotEmpty() &&
            trustedFingerprints.none { it.oui.equals(ap.oui, ignoreCase = true) }
        val trustedSecurityMismatch = trustedFingerprints.isNotEmpty() &&
            trustedFingerprints.none { it.securityType == currentSecurity.name }
        val trustedChannelMismatch = trustedFingerprints.any { isSignificantFrequencyDifference(it.frequency, ap.frequency) }
        val trustedHashMismatch = ap.informationElementHash != null &&
            trustedFingerprints.any { it.informationElementHash != null } &&
            trustedFingerprints.none { it.informationElementHash == ap.informationElementHash }
        val sameBssidTrustedMismatch = sameBssidTrusted.any { fingerprintMismatch(it, ap, currentSecurity) }
        val sameBssidMultiSsid = sameBssidSession.map { SsidSimilarity.normalize(it.ssid) }.distinct().size > 1
        val sameIdentityChannelSpread = hasSignificantFrequencySpread(sameIdentitySession)
        val sameIdentityHashSpread = sameIdentitySession.mapNotNull { it.informationElementHash }.distinct().size > 1
        val sameIdentityIeProfileSpread = sameIdentitySession
            .mapNotNull { it.advanced.informationElementIdSignature }
            .distinct()
            .size > 1
        val sameIdentityChannelWidthSpread = sameIdentitySession
            .mapNotNull { it.advanced.channelWidth }
            .distinct()
            .size > 1
        val sameIdentityWifiStandardSpread = sameIdentitySession
            .mapNotNull { it.advanced.wifiStandard }
            .distinct()
            .size > 1
        val sameIdentityFtmSpread = sameIdentitySession
            .mapNotNull { it.advanced.is80211mcResponder }
            .distinct()
            .size > 1
        val sameSsidSecurityTypes = sameSsidSession.map { SecurityTypeParser.parse(it.capabilities) }.distinct()
        val sameSsidMixedOpenSecure = currentSecurity == SecurityType.OPEN && sameSsidSecurityTypes.any { it.isSecure }
        val strongestSameSsidSecurity = sameSsidSecurityTypes.maxByOrNull { securityRank(it) }
        val sameSsidSecurityDowngrade = currentSecurity != SecurityType.OPEN &&
            strongestSameSsidSecurity != null &&
            securityRank(strongestSameSsidSecurity) - securityRank(currentSecurity) >= 2
        val sameSsidOuisMixed = (exactOfficial != null || trustedFingerprints.isNotEmpty()) &&
            sameSsidSession.map { it.oui.uppercase() }.distinct().size >= 3
        val strongestTrusted = trustedFingerprints.maxByOrNull { it.avgRssi }
        val rssiBoost = strongestTrusted?.let { (ap.rssi - it.avgRssi).coerceAtLeast(0.0) } ?: 0.0
        val rssiSpread = rssiSpreadAcrossBssids(sameSsidSession)
        val rttDelta = input.rttObservations
            .firstOrNull { it.bssid.equals(ap.bssid, ignoreCase = true) || SsidSimilarity.isExact(it.ssid, ap.ssid) }
            ?.let { observation -> observation.expectedRttMillis?.let { observation.medianRttMillis - it } }
            ?.coerceAtLeast(0.0) ?: 0.0
        val wipsSeverity = input.wipsAlerts
            .filter { it.bssid?.equals(ap.bssid, ignoreCase = true) == true || SsidSimilarity.isExact(it.ssid, ap.ssid) }
            .maxByOrNull { it.severity.ordinal }
            ?.severity
        val bssidLooksLocal = (exactOfficial != null || trustedFingerprints.isNotEmpty()) &&
            BssidInspector.isLocallyAdministered(ap.bssid)

        return listOf(
            MlFeature("공식 DB 미일치", if (exactOfficial == null) 1.0 else 0.0, 0.65),
            MlFeature("공식 SSID와 유사하지만 불일치", if (exactOfficial == null && similarOfficial != null) 1.0 else 0.0, 1.25),
            MlFeature("공식 보안 SSID의 OPEN 관찰", if (officialSecureOpen) 1.0 else 0.0, 1.75),
            MlFeature("신뢰 지문 OUI 불일치", if (trustedOuiMismatch) 1.0 else 0.0, 0.95),
            MlFeature("신뢰 지문 보안 방식 불일치", if (trustedSecurityMismatch) 1.0 else 0.0, 1.05),
            MlFeature("신뢰 지문 채널 불일치", if (trustedChannelMismatch) 1.0 else 0.0, 0.70),
            MlFeature("신뢰 지문 IE 해시 불일치", if (trustedHashMismatch) 1.0 else 0.0, 1.40),
            MlFeature("동일 BSSID 지문 불일치", if (sameBssidTrustedMismatch) 1.0 else 0.0, 1.70),
            MlFeature("동일 BSSID 다중 SSID 관찰", if (sameBssidMultiSsid) 1.0 else 0.0, 1.55),
            MlFeature("동일 SSID+BSSID 채널 흔들림", if (sameIdentityChannelSpread) 1.0 else 0.0, 1.05),
            MlFeature("동일 SSID+BSSID IE 해시 흔들림", if (sameIdentityHashSpread) 1.0 else 0.0, 1.35),
            MlFeature("동일 SSID+BSSID IE 구조 흔들림", if (sameIdentityIeProfileSpread) 1.0 else 0.0, 1.10),
            MlFeature("동일 SSID+BSSID 채널 폭 흔들림", if (sameIdentityChannelWidthSpread) 1.0 else 0.0, 0.70),
            MlFeature("동일 SSID+BSSID Wi-Fi 표준 흔들림", if (sameIdentityWifiStandardSpread) 1.0 else 0.0, 0.55),
            MlFeature("동일 SSID+BSSID FTM 지원 상태 흔들림", if (sameIdentityFtmSpread) 1.0 else 0.0, 0.80),
            MlFeature("동일 SSID에서 OPEN/보안 혼재", if (sameSsidMixedOpenSecure) 1.0 else 0.0, 1.20),
            MlFeature("동일 SSID 보안 다운그레이드", if (sameSsidSecurityDowngrade) 1.0 else 0.0, 0.95),
            MlFeature("동일 SSID OUI 다양성", if (sameSsidOuisMixed) 1.0 else 0.0, 0.40),
            MlFeature("RSSI 급차이", min(rssiSpread / 45.0, 1.0), 0.90),
            MlFeature("신뢰 평균보다 강한 RSSI", min(rssiBoost / 25.0, 1.0), 0.80),
            MlFeature("RTT 기준 이탈", min(rttDelta / 20.0, 1.0), 1.10),
            MlFeature("WIPS 외부 경보", wipsSeverityValue(wipsSeverity), 1.80),
            MlFeature("캡티브 포털 상태", if (input.captivePortalReported || input.captivePortalDetected || input.captivePortalSignal?.detected == true) 1.0 else 0.0, 0.75),
            MlFeature("민감정보 입력 요구", if (input.sensitiveLoginRequested) 1.0 else 0.0, 1.55),
            MlFeature("유인성 SSID 단어", if (containsLureWord(ap.ssid)) 1.0 else 0.0, 0.35),
            MlFeature("로컬 관리 BSSID", if (bssidLooksLocal) 1.0 else 0.0, 0.55),
            MlFeature("휴리스틱 점수", min(heuristicScore / 100.0, 1.0), 1.10)
        )
    }

    private fun fingerprintMismatch(fingerprint: ApFingerprint, ap: WifiAp, currentSecurity: SecurityType): Boolean {
        return fingerprint.securityType != currentSecurity.name ||
            isSignificantFrequencyDifference(fingerprint.frequency, ap.frequency) ||
            (fingerprint.informationElementHash != null &&
                ap.informationElementHash != null &&
                fingerprint.informationElementHash != ap.informationElementHash)
    }

    private fun isSignificantFrequencyDifference(first: Int, second: Int): Boolean {
        val differentBand = (first < 3000 && second >= 4900) || (second < 3000 && first >= 4900)
        return differentBand || abs(first - second) >= 80
    }

    private fun hasSignificantFrequencySpread(aps: List<WifiAp>): Boolean {
        val frequencies = aps.map { it.frequency }.distinct()
        return frequencies.indices.any { left ->
            frequencies.indices.any { right ->
                left < right && isSignificantFrequencyDifference(frequencies[left], frequencies[right])
            }
        }
    }

    private fun rssiSpreadAcrossBssids(aps: List<WifiAp>): Int {
        val strongestPerBssid = aps
            .groupBy { it.bssid.uppercase() }
            .map { (_, values) -> values.maxOf { it.rssi } }
        if (strongestPerBssid.size < 2) return 0
        return strongestPerBssid.max() - strongestPerBssid.min()
    }

    private fun wipsSeverityValue(severity: WipsSeverity?): Double {
        return when (severity) {
            WipsSeverity.HIGH -> 1.0
            WipsSeverity.MEDIUM -> 0.7
            WipsSeverity.LOW -> 0.4
            null -> 0.0
        }
    }

    private fun securityRank(type: SecurityType): Int {
        return when (type) {
            SecurityType.UNKNOWN -> 0
            SecurityType.OPEN -> 1
            SecurityType.WEP -> 2
            SecurityType.WPA -> 3
            SecurityType.WPA2 -> 4
            SecurityType.WPA3 -> 5
            SecurityType.ENTERPRISE -> 5
        }
    }

    private fun containsLureWord(ssid: String): Boolean {
        val lower = ssid.lowercase()
        val words = listOf("free", "gift", "event", "coupon", "login", "무료", "이벤트", "쿠폰", "공짜")
        return words.any { lower.contains(it) }
    }
}

private data class MlFeature(
    val name: String,
    val value: Double,
    val weight: Double
)
