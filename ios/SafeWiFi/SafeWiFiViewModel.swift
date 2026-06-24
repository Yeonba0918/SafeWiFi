import Foundation
import SwiftUI

@MainActor
final class SafeWiFiViewModel: ObservableObject {
    enum Destination: Hashable {
        case onboarding
        case home
        case scan
        case apList
        case detail(String)
        case officialDb
        case history
        case settings
    }

    @Published var path: [Destination] = []
    @Published var settings = BarrierFreeSettings()
    @Published var hasCompletedOnboarding: Bool
    @Published var isScanning = false
    @Published var scanStatus = "검사를 시작할 준비가 되었습니다."
    @Published var apRisks: [ApRisk] = []
    @Published var history: [RiskHistoryRecord] = []
    @Published var officialWifis: [OfficialWifi] = []
    @Published var selectedRisk: ApRisk?
    @Published var captivePortalReported = false
    @Published var sensitiveLoginRequested = false

    let permissionManager = PermissionManager()

    private let scanner = WifiScanner()
    private let officialRepository: OfficialWifiRepository = MockOfficialWifiRepository()
    private let analyzer = RiskAnalyzer()
    private let fingerprintBuilder = FingerprintBuilder()
    private let historyStore = HistoryStore()
    private let speaker = VoiceGuideSpeaker()

    init() {
        hasCompletedOnboarding = UserDefaults.standard.bool(forKey: "hasCompletedOnboarding")
        settings = Self.loadSettings()
        history = historyStore.load()
        officialWifis = officialRepository.all()
        if !hasCompletedOnboarding {
            path = [.onboarding]
        }
    }

    func completeOnboarding() {
        hasCompletedOnboarding = true
        UserDefaults.standard.set(true, forKey: "hasCompletedOnboarding")
        path = []
    }

    func requestPermission() {
        permissionManager.requestLocationPermission()
    }

    func startScan() {
        guard !isScanning else { return }
        isScanning = true
        scanStatus = "iOS에서 현재 연결 Wi‑Fi 정보를 확인하고 데모 주변 AP를 함께 분석합니다."
        if path.last != .scan {
            path.append(.scan)
        }

        Task {
            let sessionId = Int64(Date().timeIntervalSince1970 * 1000)
            var aps = DemoWifiCatalog.sampleAccessPoints(scannedAt: sessionId)
            if let current = await scanner.fetchCurrentNetwork() {
                aps.insert(current, at: 0)
            }

            try? await Task.sleep(nanoseconds: 800_000_000)

            let aggregated = fingerprintBuilder.aggregate(aps)
            let official = officialRepository.nearCurrentArea()
            let trusted = fingerprintBuilder.buildTrusted(
                from: DemoWifiCatalog.sampleAccessPoints(scannedAt: sessionId - 60_000).filter {
                    $0.bssid == "C0:25:A5:10:20:31" || $0.bssid == "24:6F:28:10:20:30"
                },
                createdAt: sessionId - 60_000
            )

            let risks = aggregated.map { ap in
                ApRisk(
                    ap: ap,
                    risk: analyzer.analyze(
                        RiskAnalysisInput(
                            ap: ap,
                            officialWifis: official,
                            fingerprints: trusted,
                            sessionAps: aps,
                            captivePortalReported: captivePortalReported,
                            sensitiveLoginRequested: sensitiveLoginRequested
                        )
                    )
                )
            }.sorted { $0.risk.score > $1.risk.score }

            apRisks = risks
            selectedRisk = risks.first
            scanStatus = "검사가 완료되었습니다. 결과는 공격 확정이 아니라 의심도 분석입니다."
            isScanning = false
            history = historyStore.append(
                risks.map {
                    RiskHistoryRecord(
                        scanSessionId: sessionId,
                        ssid: $0.ap.ssid,
                        bssid: $0.ap.bssid,
                        riskScore: $0.risk.score,
                        riskLevel: $0.risk.level,
                        reasons: $0.risk.reasons,
                        recommendations: $0.risk.recommendations,
                        checkedAt: sessionId
                    )
                }
            )

            if settings.voiceGuide, let first = risks.first {
                speaker.speak("\(first.ap.ssid). 의심도 \(first.risk.level.rawValue), \(first.risk.score)점입니다. 이 결과는 공격 확정이 아니라 의심도 분석입니다.")
            }

            if path.last == .scan {
                path.append(.apList)
            }
        }
    }

    func openRisk(_ risk: ApRisk) {
        selectedRisk = risk
        path.append(.detail(risk.id))
    }

    func openHistory(_ record: RiskHistoryRecord) {
        selectedRisk = ApRisk(
            ap: WifiAccessPoint(
                ssid: record.ssid,
                bssid: record.bssid,
                oui: OuiExtractor.extract(record.bssid),
                capabilities: "",
                securityType: .unknown,
                frequency: 0,
                rssi: 0,
                timestamp: record.checkedAt,
                informationElementHash: nil,
                scannedAt: record.checkedAt,
                channelWidth: nil,
                wifiStandard: nil,
                ftmSupported: nil,
                vendorOuiSummary: nil,
                isDemo: false
            ),
            risk: RiskResult(
                score: record.riskScore,
                level: record.riskLevel,
                reasons: record.reasons,
                recommendations: record.recommendations,
                mlProbability: min(0.98, Double(record.riskScore) / 115.0),
                mlLabel: "저장된 기록"
            )
        )
        path.append(.detail(record.id.uuidString))
    }

    func deleteHistorySession(_ sessionId: Int64) {
        history = historyStore.deleteSession(sessionId)
    }

    func deleteAllHistory() {
        history = historyStore.deleteAll()
    }

    func updateSettings(_ newSettings: BarrierFreeSettings) {
        settings = newSettings
        Self.saveSettings(newSettings)
    }

    private static func loadSettings() -> BarrierFreeSettings {
        guard let data = UserDefaults.standard.data(forKey: "barrierFreeSettings"),
              let settings = try? JSONDecoder().decode(BarrierFreeSettings.self, from: data) else {
            return BarrierFreeSettings()
        }
        return settings
    }

    private static func saveSettings(_ settings: BarrierFreeSettings) {
        guard let data = try? JSONEncoder().encode(settings) else { return }
        UserDefaults.standard.set(data, forKey: "barrierFreeSettings")
    }
}
