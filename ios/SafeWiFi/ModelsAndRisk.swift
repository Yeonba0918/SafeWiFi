import Foundation

enum RiskLevel: String, Codable {
    case normal = "정상 가능성 높음"
    case caution = "주의"
    case suspicious = "Evil Twin 의심"
    case high = "고위험 Evil Twin 의심"

    static func from(score: Int) -> RiskLevel {
        switch score {
        case 0...29: return .normal
        case 30...59: return .caution
        case 60...89: return .suspicious
        default: return .high
        }
    }
}

enum SecurityType: String, Codable, CaseIterable {
    case open = "OPEN"
    case wep = "WEP"
    case wpa = "WPA"
    case wpa2 = "WPA2"
    case wpa3 = "WPA3"
    case enterprise = "EAP/Enterprise"
    case unknown = "UNKNOWN"

    var isSecure: Bool {
        switch self {
        case .open, .unknown: return false
        default: return true
        }
    }
}

struct OfficialWifi: Identifiable, Codable, Equatable {
    var id: Int64 = 0
    var ssid: String
    var locationName: String
    var address: String
    var provider: String
    var latitude: Double?
    var longitude: Double?
    var securityType: SecurityType?
    var dataDate: String?
}

struct WifiAccessPoint: Identifiable, Codable, Equatable {
    var id: String { "\(ssid)-\(bssid)-\(scannedAt)" }
    var ssid: String
    var bssid: String
    var oui: String
    var capabilities: String
    var securityType: SecurityType
    var frequency: Int
    var rssi: Int
    var timestamp: Int64
    var informationElementHash: String?
    var scannedAt: Int64
    var channelWidth: String?
    var wifiStandard: String?
    var ftmSupported: Bool?
    var vendorOuiSummary: String?
    var isDemo: Bool

    var radioSummary: String {
        [
            channelWidth,
            frequency > 0 ? "\(frequency) MHz" : nil,
            wifiStandard,
            ftmSupported.map { $0 ? "RTT/FTM 지원" : "RTT/FTM 미지원" }
        ].compactMap { $0 }.joined(separator: " · ")
    }
}

struct ApFingerprint: Codable, Equatable {
    var ssid: String
    var bssid: String
    var oui: String
    var securityType: SecurityType
    var frequency: Int
    var avgRssi: Double
    var rssiVariance: Double
    var informationElementHash: String?
    var locationGroup: String?
    var trusted: Bool
    var createdAt: Int64
}

struct RiskResult: Codable, Equatable {
    var score: Int
    var level: RiskLevel
    var reasons: [String]
    var recommendations: [String]
    var mlProbability: Double
    var mlLabel: String
}

struct ApRisk: Identifiable, Codable, Equatable {
    var id: String { ap.id }
    var ap: WifiAccessPoint
    var risk: RiskResult
}

struct RiskHistoryRecord: Identifiable, Codable, Equatable {
    var id: UUID = UUID()
    var scanSessionId: Int64
    var ssid: String
    var bssid: String
    var riskScore: Int
    var riskLevel: RiskLevel
    var reasons: [String]
    var recommendations: [String]
    var checkedAt: Int64
}

struct BarrierFreeSettings: Codable, Equatable {
    var largeText: Bool = false
    var easyExplanation: Bool = false
    var highContrast: Bool = false
    var voiceGuide: Bool = false
}

struct RiskAnalysisInput {
    var ap: WifiAccessPoint
    var officialWifis: [OfficialWifi]
    var fingerprints: [ApFingerprint]
    var sessionAps: [WifiAccessPoint]
    var captivePortalReported: Bool
    var sensitiveLoginRequested: Bool
}

enum SsidSimilarityClass: Equatable {
    case exact
    case similar
    case different
}

struct SsidSimilarity {
    static func normalize(_ value: String) -> String {
        value.lowercased()
            .replacingOccurrences(of: " ", with: "")
            .replacingOccurrences(of: "_", with: "")
            .replacingOccurrences(of: "-", with: "")
            .replacingOccurrences(of: ".", with: "")
    }

    static func isExact(_ first: String, _ second: String) -> Bool {
        normalize(first) == normalize(second)
    }

    static func classify(_ first: String, _ second: String) -> SsidSimilarityClass {
        let a = normalize(first)
        let b = normalize(second)
        if a == b { return .exact }
        if a.contains(b) || b.contains(a) { return .similar }
        return similarityRatio(a, b) >= 0.78 ? .similar : .different
    }

    static func levenshtein(_ first: String, _ second: String) -> Int {
        let a = Array(first)
        let b = Array(second)
        if a.isEmpty { return b.count }
        if b.isEmpty { return a.count }
        var previous = Array(0...b.count)
        var current = Array(repeating: 0, count: b.count + 1)
        for i in 1...a.count {
            current[0] = i
            for j in 1...b.count {
                let cost = a[i - 1] == b[j - 1] ? 0 : 1
                current[j] = min(previous[j] + 1, current[j - 1] + 1, previous[j - 1] + cost)
            }
            previous = current
        }
        return previous[b.count]
    }

    static func similarityRatio(_ first: String, _ second: String) -> Double {
        let maxLength = max(first.count, second.count)
        guard maxLength > 0 else { return 1.0 }
        let distance = levenshtein(first, second)
        return 1.0 - Double(distance) / Double(maxLength)
    }
}

struct OuiExtractor {
    static func extract(_ bssid: String) -> String {
        let parts = bssid.split(separator: ":").map(String.init)
        guard parts.count >= 3 else { return "UNKNOWN" }
        return parts.prefix(3).joined(separator: ":").uppercased()
    }
}

struct SecurityTypeParser {
    static func parse(capabilities: String?) -> SecurityType {
        let caps = (capabilities ?? "").uppercased()
        if caps.isEmpty || caps == "[ESS]" { return .open }
        if caps.contains("WPA3") || caps.contains("SAE") { return .wpa3 }
        if caps.contains("EAP") || caps.contains("802.1X") { return .enterprise }
        if caps.contains("WPA2") || caps.contains("RSN") { return .wpa2 }
        if caps.contains("WPA") { return .wpa }
        if caps.contains("WEP") { return .wep }
        return .unknown
    }
}

struct BssidInspector {
    static func isLocallyAdministered(_ bssid: String) -> Bool {
        guard let first = firstOctet(bssid) else { return false }
        return first & 0x02 != 0
    }

    static func isMulticastOrGroupAddress(_ bssid: String) -> Bool {
        guard let first = firstOctet(bssid) else { return false }
        return first & 0x01 != 0
    }

    private static func firstOctet(_ bssid: String) -> Int? {
        let first = bssid.split(separator: ":").first.map(String.init)
        guard let first else { return nil }
        return Int(first, radix: 16)
    }
}

struct FingerprintBuilder {
    func aggregate(_ aps: [WifiAccessPoint]) -> [WifiAccessPoint] {
        let grouped = Dictionary(grouping: aps) { "\($0.ssid)|\($0.bssid.uppercased())" }
        return grouped.values.map { values in
            let newest = values.max(by: { $0.scannedAt < $1.scannedAt }) ?? values[0]
            let avgRssi = values.map(\.rssi).reduce(0, +) / max(values.count, 1)
            return WifiAccessPoint(
                ssid: newest.ssid,
                bssid: newest.bssid,
                oui: newest.oui,
                capabilities: newest.capabilities,
                securityType: newest.securityType,
                frequency: newest.frequency,
                rssi: avgRssi,
                timestamp: newest.timestamp,
                informationElementHash: values.last(where: { $0.informationElementHash != nil })?.informationElementHash,
                scannedAt: newest.scannedAt,
                channelWidth: newest.channelWidth,
                wifiStandard: newest.wifiStandard,
                ftmSupported: newest.ftmSupported,
                vendorOuiSummary: newest.vendorOuiSummary,
                isDemo: newest.isDemo
            )
        }.sorted { $0.rssi > $1.rssi }
    }

    func buildTrusted(from aps: [WifiAccessPoint], createdAt: Int64) -> [ApFingerprint] {
        Dictionary(grouping: aps) { "\($0.ssid)|\($0.bssid.uppercased())" }.values.map { values in
            let newest = values.max(by: { $0.scannedAt < $1.scannedAt }) ?? values[0]
            let average = values.map { Double($0.rssi) }.reduce(0, +) / Double(max(values.count, 1))
            let variance = values.map { pow(Double($0.rssi) - average, 2) }.reduce(0, +) / Double(max(values.count, 1))
            return ApFingerprint(
                ssid: newest.ssid,
                bssid: newest.bssid.uppercased(),
                oui: newest.oui,
                securityType: newest.securityType,
                frequency: newest.frequency,
                avgRssi: average,
                rssiVariance: variance,
                informationElementHash: newest.informationElementHash,
                locationGroup: nil,
                trusted: true,
                createdAt: createdAt
            )
        }
    }
}

struct RiskAnalyzer {
    func analyze(_ input: RiskAnalysisInput) -> RiskResult {
        let ap = input.ap
        var score = 0
        var reasons: [String] = []

        func add(_ points: Int, _ reason: String) {
            score += points
            reasons.append("+\(points) \(reason)")
        }

        let exactOfficial = input.officialWifis.first { SsidSimilarity.isExact(ap.ssid, $0.ssid) }
        let similarOfficial = input.officialWifis.first {
            SsidSimilarity.classify(ap.ssid, $0.ssid) == .similar
        }
        let sameSsidFingerprints = input.fingerprints.filter { SsidSimilarity.isExact(ap.ssid, $0.ssid) }
        let trustedFingerprints = sameSsidFingerprints.filter(\.trusted)
        let sessionAps = input.sessionAps.isEmpty ? [ap] : input.sessionAps
        let sameSsidSession = sessionAps.filter { SsidSimilarity.isExact(ap.ssid, $0.ssid) }
        let sameIdentitySession = sessionAps.filter {
            SsidSimilarity.isExact(ap.ssid, $0.ssid) && $0.bssid.caseInsensitiveCompare(ap.bssid) == .orderedSame
        }

        if exactOfficial == nil {
            add(20, "현재 지역의 공식 공공 Wi-Fi 목록에서 같은 SSID를 찾지 못했습니다.")
        }
        if exactOfficial == nil, let similarOfficial {
            add(30, "공식 SSID '\(similarOfficial.ssid)'와 매우 비슷하지만 정확히 같지 않습니다.")
        }
        if !sameSsidFingerprints.isEmpty && sameSsidFingerprints.allSatisfy({ $0.bssid.caseInsensitiveCompare(ap.bssid) != .orderedSame }) {
            add(10, "같은 SSID에서 이전에 보지 못한 BSSID가 나타났습니다.")
        }
        if BssidInspector.isMulticastOrGroupAddress(ap.bssid) {
            add(25, "BSSID가 일반 AP에서 보기 어려운 그룹/멀티캐스트 주소 형태입니다.")
        } else if exactOfficial != nil && BssidInspector.isLocallyAdministered(ap.bssid) {
            add(15, "공식 SSID처럼 보이지만 BSSID가 로컬 관리 MAC 형태입니다.")
        }
        if !trustedFingerprints.isEmpty && trustedFingerprints.allSatisfy({ $0.oui.caseInsensitiveCompare(ap.oui) != .orderedSame }) {
            add(20, "신뢰한 지문과 제조사 OUI가 다릅니다.")
        }
        if let officialSecurity = exactOfficial?.securityType, officialSecurity.isSecure && ap.securityType == .open {
            add(50, "공식 보안 Wi-Fi로 알려진 SSID가 OPEN으로 관찰되었습니다.")
        }
        if !trustedFingerprints.isEmpty && trustedFingerprints.allSatisfy({ $0.securityType != ap.securityType }) {
            add(25, "신뢰한 지문과 보안 방식이 다릅니다.")
        }
        if hasSignificantFrequencySpread(sameIdentitySession) {
            add(25, "같은 SSID+BSSID가 서로 다른 채널/대역에서 관찰되었습니다.")
        }
        if Set(sameIdentitySession.compactMap(\.informationElementHash)).count > 1 {
            add(35, "같은 SSID+BSSID인데 Wi-Fi 정보 요소 해시가 스캔 사이에 달라졌습니다.")
        }
        let sameSsidRssiSpread = rssiSpreadAcrossBssids(sameSsidSession)
        if sameSsidRssiSpread >= 45 {
            add(35, "같은 SSID의 AP들 사이 RSSI 차이가 45 dBm 이상으로 매우 큽니다.")
        } else if sameSsidRssiSpread >= 30 {
            add(20, "같은 SSID의 AP들 사이 RSSI 차이가 30 dBm 이상입니다.")
        }
        if let trusted = trustedFingerprints.min(by: { abs($0.frequency - ap.frequency) < abs($1.frequency - ap.frequency) }),
           isSignificantFrequencyDifference(trusted.frequency, ap.frequency) {
            add(15, "신뢰한 지문과 주파수/채널 차이가 큽니다.")
        }
        if let strongest = trustedFingerprints.max(by: { $0.avgRssi < $1.avgRssi }) {
            let strongerBy = Double(ap.rssi) - strongest.avgRssi
            if strongerBy >= 25 {
                add(35, "새 AP 신호가 신뢰 평균보다 25 dBm 이상 강합니다.")
            } else if strongerBy >= 15 {
                add(20, "새 AP 신호가 신뢰 평균보다 15 dBm 이상 강합니다.")
            }
        }
        if ap.informationElementHash != nil,
           trustedFingerprints.contains(where: { $0.informationElementHash != nil }),
           trustedFingerprints.allSatisfy({ $0.informationElementHash != ap.informationElementHash }) {
            add(35, "신뢰한 지문과 Beacon IE hash가 다릅니다.")
        }
        if input.captivePortalReported {
            add(15, "사용자가 캡티브 포털 또는 로그인 화면을 보고했습니다.")
        }
        if input.sensitiveLoginRequested {
            add(40, "로그인 페이지가 계정/비밀번호/인증번호/결제 정보를 요구했다고 표시했습니다.")
        }
        if containsLureWord(ap.ssid) {
            add(10, "SSID에 무료/이벤트/쿠폰 등 유인성 표현이 포함되어 있습니다.")
        }

        let level = RiskLevel.from(score: score)
        let probability = min(0.98, max(0.05, Double(score) / 115.0))
        let mlLabel: String = probability >= 0.65 ? "ML 높은 의심 패턴" : probability >= 0.35 ? "ML 낮은 의심 패턴" : "ML 정상 가능성 패턴"

        return RiskResult(
            score: score,
            level: level,
            reasons: reasons.isEmpty ? ["특별한 의심 신호가 발견되지 않았습니다."] : reasons,
            recommendations: recommendations(for: score),
            mlProbability: probability,
            mlLabel: mlLabel
        )
    }

    func levelForScore(_ score: Int) -> RiskLevel {
        RiskLevel.from(score: score)
    }

    private func recommendations(for score: Int) -> [String] {
        if score >= 60 {
            return [
                "해당 Wi-Fi에 연결하지 마세요.",
                "이미 연결했다면 즉시 연결을 해제하세요.",
                "자동 연결 기능을 해제하세요.",
                "공식 안내문에 적힌 SSID를 확인하세요.",
                "공공 Wi-Fi에서 금융 서비스나 개인정보 입력을 피하세요.",
                "가능하면 모바일 데이터를 사용하세요."
            ]
        }
        if score >= 30 {
            return [
                "연결 전 공식 안내문이나 장소 관리자에게 SSID를 확인하세요.",
                "개인정보 입력이 필요한 페이지는 열지 마세요.",
                "자동 연결된 네트워크라면 저장된 Wi-Fi 정보를 다시 확인하세요."
            ]
        }
        return [
            "현재 결과만으로는 낮은 의심도로 보입니다.",
            "공공 Wi-Fi에서는 금융 서비스나 개인정보 입력을 피하는 것이 안전합니다."
        ]
    }

    private func isSignificantFrequencyDifference(_ first: Int, _ second: Int) -> Bool {
        let differentBand = (first < 3000 && second >= 4900) || (second < 3000 && first >= 4900)
        return differentBand || abs(first - second) >= 80
    }

    private func hasSignificantFrequencySpread(_ aps: [WifiAccessPoint]) -> Bool {
        let values = Array(Set(aps.map(\.frequency)))
        for left in values {
            for right in values where left < right && isSignificantFrequencyDifference(left, right) {
                return true
            }
        }
        return false
    }

    private func rssiSpreadAcrossBssids(_ aps: [WifiAccessPoint]) -> Int {
        let strongest = Dictionary(grouping: aps) { $0.bssid.uppercased() }
            .values
            .compactMap { $0.map(\.rssi).max() }
        guard let minValue = strongest.min(), let maxValue = strongest.max(), strongest.count >= 2 else {
            return 0
        }
        return maxValue - minValue
    }

    private func containsLureWord(_ ssid: String) -> Bool {
        let lower = ssid.lowercased()
        return ["free", "gift", "event", "coupon", "login", "무료", "이벤트", "쿠폰", "공짜"].contains { lower.contains($0) }
    }
}
