package com.safewifi.app.domain.risk

import com.safewifi.app.domain.model.ApFingerprint
import com.safewifi.app.domain.ml.MlRiskClassifier
import com.safewifi.app.domain.ml.OfflineMlRiskClassifier
import com.safewifi.app.domain.model.RiskAnalysisInput
import com.safewifi.app.domain.model.RiskResult
import com.safewifi.app.domain.model.SecurityType
import com.safewifi.app.domain.model.WipsSeverity
import com.safewifi.app.domain.model.WifiAp
import com.safewifi.app.domain.wifi.BssidInspector
import com.safewifi.app.domain.wifi.SecurityTypeParser
import com.safewifi.app.domain.wifi.SsidSimilarity
import com.safewifi.app.domain.wifi.SsidSimilarityClass
import kotlin.math.abs

class RiskAnalyzer(
    private val mlRiskClassifier: MlRiskClassifier = OfflineMlRiskClassifier()
) {
    fun analyze(input: RiskAnalysisInput): RiskResult {
        val ap = input.ap
        val reasons = mutableListOf<String>()
        var score = 0

        fun add(points: Int, reason: String) {
            score += points
            reasons += "+$points $reason"
        }

        val exactOfficial = input.officialWifis.firstOrNull { SsidSimilarity.isExact(ap.ssid, it.ssid) }
        val similarOfficial = input.officialWifis.firstOrNull {
            val similarity = SsidSimilarity.classify(ap.ssid, it.ssid)
            similarity.classification == SsidSimilarityClass.SIMILAR
        }
        val sameSsidFingerprints = input.fingerprints.filter { SsidSimilarity.isExact(ap.ssid, it.ssid) }
        val trustedFingerprints = sameSsidFingerprints.filter { it.trusted }
        val sameBssidTrustedFingerprints = input.fingerprints.filter { sameBssid(it.bssid, ap.bssid) && it.trusted }
        val currentSecurity = SecurityTypeParser.parse(ap.capabilities)
        val sessionAps = input.sessionAps.ifEmpty { listOf(ap) }
        val sameBssidSessionAps = sessionAps.filter { sameBssid(it.bssid, ap.bssid) }
        val sameIdentitySessionAps = sameBssidSessionAps.filter { SsidSimilarity.isExact(it.ssid, ap.ssid) }
        val sameSsidSessionAps = sessionAps.filter { SsidSimilarity.isExact(it.ssid, ap.ssid) }

        if (exactOfficial == null) {
            add(20, "현재 지역의 공식 공공 Wi-Fi 목록에서 같은 SSID를 찾지 못했습니다.")
        }

        if (exactOfficial == null && similarOfficial != null) {
            add(30, "공식 SSID '${similarOfficial.ssid}'와 매우 비슷하지만 정확히 같지는 않습니다.")
        }

        if (sameSsidFingerprints.isNotEmpty() && sameSsidFingerprints.none { sameBssid(it.bssid, ap.bssid) }) {
            add(10, "같은 SSID에서 이전에 보지 못한 BSSID가 나타났습니다.")
        }

        if (BssidInspector.isMulticastOrGroupAddress(ap.bssid)) {
            add(25, "AP BSSID가 일반 AP에서 쓰기 어려운 그룹/멀티캐스트 주소 형태입니다.")
        } else if ((exactOfficial != null || trustedFingerprints.isNotEmpty()) && BssidInspector.isLocallyAdministered(ap.bssid)) {
            add(15, "공식/신뢰 SSID처럼 보이지만 BSSID가 로컬 관리 MAC 형태입니다.")
        }

        if (trustedFingerprints.isNotEmpty() && trustedFingerprints.none { it.oui.equals(ap.oui, ignoreCase = true) }) {
            add(20, "신뢰한 지문과 제조사 OUI가 다릅니다.")
        }

        if (exactOfficial != null) {
            val officialSecurity = SecurityTypeParser.parseSecurityTypeName(exactOfficial.securityType)
            if (officialSecurity.isSecure && currentSecurity == SecurityType.OPEN) {
                add(50, "공식 보안 Wi-Fi로 알려진 SSID가 OPEN으로 관찰되었습니다.")
            }
        }

        if (trustedFingerprints.isNotEmpty() && trustedFingerprints.none { it.securityType == currentSecurity.name }) {
            add(25, "신뢰한 지문과 보안 방식이 다릅니다.")
        }

        if (sameBssidTrustedFingerprints.isNotEmpty()) {
            val sameBssidMismatch = sameBssidTrustedFingerprints.any {
                it.securityType != currentSecurity.name ||
                    isSignificantFrequencyDifference(it.frequency, ap.frequency) ||
                    (it.informationElementHash != null && ap.informationElementHash != null && it.informationElementHash != ap.informationElementHash)
            }
            if (sameBssidMismatch) {
                add(45, "BSSID는 신뢰 지문과 같지만 보안/채널/정보 요소가 달라 BSSID 복제 가능성이 있습니다.")
            }
        }

        val sameBssidSsidCount = sameBssidSessionAps.map { SsidSimilarity.normalize(it.ssid) }.distinct().size
        if (sameBssidSsidCount > 1) {
            add(45, "같은 BSSID가 서로 다른 SSID로 관찰되었습니다. BSSID 충돌 또는 위장 가능성이 있습니다.")
        }

        val sameIdentitySecurityTypes = sameIdentitySessionAps.map { SecurityTypeParser.parse(it.capabilities) }.distinct()
        if (sameIdentitySecurityTypes.size > 1) {
            add(30, "같은 SSID+BSSID에서 보안 방식이 스캔 사이에 바뀌었습니다.")
        }

        if (hasSignificantFrequencySpread(sameIdentitySessionAps)) {
            add(25, "같은 SSID+BSSID가 서로 다른 채널/대역에서 관찰되었습니다.")
        }

        val sameIdentityHashes = sameIdentitySessionAps.mapNotNull { it.informationElementHash }.distinct()
        if (sameIdentityHashes.size > 1) {
            add(35, "같은 SSID+BSSID인데 Wi-Fi 정보 요소 해시가 스캔 사이에 달라졌습니다.")
        }

        val sameIdentityIeProfiles = sameIdentitySessionAps
            .mapNotNull { it.advanced.informationElementIdSignature }
            .distinct()
        if (sameIdentityIeProfiles.size > 1) {
            add(25, "같은 SSID+BSSID인데 Beacon IE 구조가 스캔 사이에 달라졌습니다.")
        }

        val sameIdentityChannelWidths = sameIdentitySessionAps
            .mapNotNull { it.advanced.channelWidth }
            .distinct()
        if (sameIdentityChannelWidths.size > 1) {
            add(15, "같은 SSID+BSSID에서 채널 폭이 바뀌었습니다.")
        }

        val sameIdentityWifiStandards = sameIdentitySessionAps
            .mapNotNull { it.advanced.wifiStandard }
            .distinct()
        if (sameIdentityWifiStandards.size > 1) {
            add(10, "같은 SSID+BSSID에서 Wi-Fi 표준 정보가 달라졌습니다.")
        }

        val sameIdentityFtmStates = sameIdentitySessionAps
            .mapNotNull { it.advanced.is80211mcResponder }
            .distinct()
        if (sameIdentityFtmStates.size > 1) {
            add(15, "같은 SSID+BSSID에서 Wi-Fi RTT/FTM 지원 여부가 달라졌습니다.")
        }

        if (rssiVariance(sameIdentitySessionAps) >= 100.0) {
            add(10, "같은 SSID+BSSID의 신호 세기 변동이 커서 이동/중계/복제 환경일 가능성이 있습니다.")
        }

        val sameSsidRssiSpread = rssiSpreadAcrossBssids(sameSsidSessionAps)
        when {
            sameSsidRssiSpread >= 45 -> add(35, "같은 SSID의 AP들 사이 RSSI 차이가 45 dBm 이상으로 매우 큽니다.")
            sameSsidRssiSpread >= 30 -> add(20, "같은 SSID의 AP들 사이 RSSI 차이가 30 dBm 이상입니다.")
        }

        val sameSsidSecurityTypes = sameSsidSessionAps.map { SecurityTypeParser.parse(it.capabilities) }.distinct()
        if (currentSecurity == SecurityType.OPEN && sameSsidSecurityTypes.any { it.isSecure }) {
            add(35, "같은 SSID에서 보안 AP와 OPEN AP가 동시에 관찰되었습니다.")
        }

        val strongestSameSsidSecurity = sameSsidSecurityTypes.maxByOrNull { securityRank(it) }
        if (
            currentSecurity != SecurityType.OPEN &&
            strongestSameSsidSecurity != null &&
            securityRank(strongestSameSsidSecurity) - securityRank(currentSecurity) >= 2
        ) {
            add(20, "같은 SSID에서 더 강한 보안 방식과 약한 보안 방식이 함께 관찰되었습니다.")
        }

        val sameSsidOuis = sameSsidSessionAps.map { it.oui.uppercase() }.distinct()
        if ((exactOfficial != null || trustedFingerprints.isNotEmpty()) && sameSsidOuis.size >= 3) {
            add(10, "공식/신뢰 SSID에서 제조사 OUI가 여러 종류로 크게 섞여 있습니다.")
        }

        val matchingRtt = input.rttObservations.firstOrNull {
            sameBssid(it.bssid, ap.bssid) || SsidSimilarity.isExact(it.ssid, ap.ssid)
        }
        if (matchingRtt?.expectedRttMillis != null) {
            val delta = matchingRtt.medianRttMillis - matchingRtt.expectedRttMillis
            when {
                delta >= 20.0 -> add(30, "RTT가 기준값보다 20 ms 이상 커 위치/중계 경로가 다를 가능성이 있습니다.")
                delta >= 10.0 -> add(15, "RTT가 기준값보다 10 ms 이상 큽니다.")
            }
        }

        input.wipsAlerts
            .filter { alert ->
                (alert.bssid != null && sameBssid(alert.bssid, ap.bssid)) ||
                    SsidSimilarity.isExact(alert.ssid, ap.ssid)
            }
            .maxByOrNull { it.severity.ordinal }
            ?.let { alert ->
                val points = when (alert.severity) {
                    WipsSeverity.HIGH -> 80
                    WipsSeverity.MEDIUM -> 50
                    WipsSeverity.LOW -> 25
                }
                add(points, "WIPS 경보(${alert.type}): ${alert.message}")
            }

        val closestTrusted = trustedFingerprints.minByOrNull { abs(it.frequency - ap.frequency) }
        if (closestTrusted != null && isSignificantFrequencyDifference(closestTrusted.frequency, ap.frequency)) {
            add(15, "신뢰한 지문과 주파수/채널 차이가 큽니다.")
        }

        val strongestTrusted = trustedFingerprints.maxByOrNull { it.avgRssi }
        if (strongestTrusted != null) {
            val strongerBy = ap.rssi - strongestTrusted.avgRssi
            when {
                strongerBy >= 25.0 -> add(35, "신규 AP 신호가 신뢰한 평균보다 25 dBm 이상 강합니다.")
                strongerBy >= 15.0 -> add(20, "신규 AP 신호가 신뢰한 평균보다 15 dBm 이상 강합니다.")
            }
        }

        if (
            ap.informationElementHash != null &&
            trustedFingerprints.any { it.informationElementHash != null } &&
            trustedFingerprints.none { it.informationElementHash == ap.informationElementHash }
        ) {
            add(35, "신뢰한 지문과 Wi-Fi 정보 요소 해시가 다릅니다.")
        }

        val captivePortalDetected = input.captivePortalReported ||
            input.captivePortalDetected ||
            input.captivePortalSignal?.detected == true
        if (captivePortalDetected) {
            val message = input.captivePortalSignal?.message ?: "캡티브 포털 또는 로그인 화면이 보고되었습니다."
            add(15, message)
        }

        if (input.sensitiveLoginRequested) {
            add(40, "로그인 페이지가 계정/비밀번호/인증번호/결제 정보를 요구한다고 표시했습니다.")
        }

        if (containsLureWord(ap.ssid)) {
            add(10, "SSID에 무료/이벤트/쿠폰 등 유인성 표현이 포함되어 있습니다.")
        }

        val mlAssessment = mlRiskClassifier.classify(input, score)

        return RiskResult(
            score = score,
            level = levelForScore(score),
            reasons = if (reasons.isEmpty()) listOf("큰 이상 신호는 발견되지 않았습니다.") else reasons,
            recommendations = recommendationsFor(score),
            mlAssessment = mlAssessment
        )
    }

    fun levelForScore(score: Int): String = when {
        score <= 29 -> "정상 가능성 높음"
        score <= 59 -> "주의"
        score <= 89 -> "Evil Twin 의심"
        else -> "고위험 Evil Twin 의심"
    }

    private fun recommendationsFor(score: Int): List<String> {
        if (score >= 60) {
            return listOf(
                "해당 Wi-Fi에 연결하지 마세요.",
                "이미 연결했다면 즉시 연결을 해제하세요.",
                "자동 연결 기능을 해제하세요.",
                "공식 안내문에 적힌 SSID를 확인하세요.",
                "공공 Wi-Fi에서 금융 서비스나 개인정보 입력을 피하세요.",
                "가능하면 모바일 데이터를 사용하세요."
            )
        }
        if (score >= 30) {
            return listOf(
                "연결 전 공식 안내문이나 장소 관리자에게 SSID를 확인하세요.",
                "개인정보 입력이 필요한 페이지는 열지 마세요.",
                "자동 연결된 네트워크라면 연결 정보를 다시 확인하세요."
            )
        }
        return listOf(
            "현재 결과는 낮은 의심도로 보입니다.",
            "그래도 공공 Wi-Fi에서는 금융 서비스와 개인정보 입력을 피하세요."
        )
    }

    private fun sameBssid(first: String, second: String): Boolean {
        return first.equals(second, ignoreCase = true)
    }

    private fun isSignificantFrequencyDifference(trusted: Int, current: Int): Boolean {
        val differentBand = (trusted < 3000 && current >= 4900) || (current < 3000 && trusted >= 4900)
        return differentBand || abs(trusted - current) >= 80
    }

    private fun hasSignificantFrequencySpread(aps: List<WifiAp>): Boolean {
        val frequencies = aps.map { it.frequency }.distinct()
        return frequencies.indices.any { left ->
            frequencies.indices.any { right ->
                left < right && isSignificantFrequencyDifference(frequencies[left], frequencies[right])
            }
        }
    }

    private fun rssiVariance(aps: List<WifiAp>): Double {
        if (aps.size < 3) return 0.0
        val average = aps.map { it.rssi }.average()
        return aps.map { (it.rssi - average) * (it.rssi - average) }.average()
    }

    private fun rssiSpreadAcrossBssids(aps: List<WifiAp>): Int {
        val strongestPerBssid = aps
            .groupBy { it.bssid.uppercase() }
            .map { (_, values) -> values.maxOf { it.rssi } }
        if (strongestPerBssid.size < 2) return 0
        return strongestPerBssid.max() - strongestPerBssid.min()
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
