import AVFoundation
import Combine
import CoreLocation
import Foundation
import NetworkExtension

protocol OfficialWifiRepository {
    func all() -> [OfficialWifi]
    func nearCurrentArea() -> [OfficialWifi]
}

final class MockOfficialWifiRepository: OfficialWifiRepository {
    private let records: [OfficialWifi] = [
        OfficialWifi(
            id: 1,
            ssid: "Public WiFi Free",
            locationName: "공공장소 샘플",
            address: "서울시 공공장소",
            provider: "Mock Public Wi-Fi",
            latitude: 37.5665,
            longitude: 126.9780,
            securityType: .open,
            dataDate: "2026-06-18"
        ),
        OfficialWifi(
            id: 2,
            ssid: "SEOUL_Secure",
            locationName: "서울 보안 Wi-Fi 샘플",
            address: "서울특별시",
            provider: "Seoul Mock",
            latitude: 37.5665,
            longitude: 126.9780,
            securityType: .wpa2,
            dataDate: "2026-06-18"
        ),
        OfficialWifi(
            id: 3,
            ssid: "Daejeon_Free_WiFi",
            locationName: "대전 공공 Wi-Fi 샘플",
            address: "대전광역시",
            provider: "Daejeon Mock",
            latitude: 36.3504,
            longitude: 127.3845,
            securityType: .open,
            dataDate: "2026-06-18"
        ),
        OfficialWifi(
            id: 4,
            ssid: "Korea_Free_WiFi",
            locationName: "전국 공공 Wi-Fi 샘플",
            address: "전국",
            provider: "Korea Mock",
            latitude: nil,
            longitude: nil,
            securityType: .open,
            dataDate: "2026-06-18"
        )
    ]

    func all() -> [OfficialWifi] { records }
    func nearCurrentArea() -> [OfficialWifi] { records }
}

final class PermissionManager: NSObject, ObservableObject, CLLocationManagerDelegate {
    @Published var locationStatus: CLAuthorizationStatus
    private let locationManager = CLLocationManager()

    override init() {
        locationStatus = locationManager.authorizationStatus
        super.init()
        locationManager.delegate = self
    }

    var hasLocationPermission: Bool {
        locationStatus == .authorizedWhenInUse || locationStatus == .authorizedAlways
    }

    func requestLocationPermission() {
        locationManager.requestWhenInUseAuthorization()
    }

    func locationManagerDidChangeAuthorization(_ manager: CLLocationManager) {
        locationStatus = manager.authorizationStatus
    }
}

struct WifiScanner {
    enum ScannerError: Error {
        case unavailable
    }

    func fetchCurrentNetwork() async -> WifiAccessPoint? {
        await withCheckedContinuation { continuation in
            NEHotspotNetwork.fetchCurrent { network in
                guard let network else {
                    continuation.resume(returning: nil)
                    return
                }
                let now = Int64(Date().timeIntervalSince1970 * 1000)
                let bssid = network.bssid.isEmpty ? "00:00:00:00:00:00" : network.bssid
                let security = securityType(from: network)
                continuation.resume(
                    returning: WifiAccessPoint(
                        ssid: network.ssid,
                        bssid: bssid,
                        oui: OuiExtractor.extract(bssid),
                        capabilities: security == .open ? "[ESS]" : "[\(security.rawValue)][ESS]",
                        securityType: security,
                        frequency: 0,
                        rssi: -50,
                        timestamp: now,
                        informationElementHash: nil,
                        scannedAt: now,
                        channelWidth: nil,
                        wifiStandard: nil,
                        ftmSupported: nil,
                        vendorOuiSummary: nil,
                        isDemo: false
                    )
                )
            }
        }
    }

    private func securityType(from network: NEHotspotNetwork) -> SecurityType {
        if #available(iOS 15.0, *) {
            switch network.securityType {
            case .open: return .open
            case .WEP: return .wep
            case .WPA: return .wpa
            case .WPA2: return .wpa2
            case .WPA3: return .wpa3
            case .enterprise: return .enterprise
            @unknown default: return .unknown
            }
        }
        return .unknown
    }
}

struct DemoWifiCatalog {
    static func sampleAccessPoints(scannedAt: Int64 = Int64(Date().timeIntervalSince1970 * 1000)) -> [WifiAccessPoint] {
        [
            sample(
                ssid: "Public WiFi Free",
                bssid: "02:11:22:33:44:55",
                security: .open,
                capabilities: "[ESS]",
                frequency: 2412,
                rssi: -67,
                hash: "ios-demo-public-open",
                channelWidth: "20 MHz",
                wifiStandard: "legacy",
                ftmSupported: false,
                vendorOuiSummary: "00:50:F2",
                scannedAt: scannedAt
            ),
            sample(
                ssid: "SEOUL_Secure",
                bssid: "24:6F:28:10:20:30",
                security: .wpa2,
                capabilities: "[WPA2-PSK-CCMP][RSN][ESS]",
                frequency: 5180,
                rssi: -58,
                hash: "ios-demo-seoul-secure",
                channelWidth: "80 MHz",
                wifiStandard: "802.11ax",
                ftmSupported: true,
                vendorOuiSummary: "00:17:F2, 50:6F:9A",
                scannedAt: scannedAt
            ),
            sample(
                ssid: "SEOUL Secure Login",
                bssid: "66:77:88:AA:BB:CC",
                security: .open,
                capabilities: "[ESS]",
                frequency: 2412,
                rssi: -31,
                hash: "ios-demo-seoul-open-login",
                channelWidth: "20 MHz",
                wifiStandard: "802.11n",
                ftmSupported: false,
                vendorOuiSummary: "00:50:F2",
                scannedAt: scannedAt + 1
            ),
            sample(
                ssid: "Korea_Free_WiFi",
                bssid: "C0:25:A5:10:20:31",
                security: .open,
                capabilities: "[ESS]",
                frequency: 2462,
                rssi: -54,
                hash: "ios-demo-korea-official",
                channelWidth: "20 MHz",
                wifiStandard: "802.11n",
                ftmSupported: true,
                vendorOuiSummary: "00:50:F2, 50:6F:9A",
                scannedAt: scannedAt
            ),
            sample(
                ssid: "Korea_Free_WiFi",
                bssid: "A4:8D:3B:10:20:32",
                security: .open,
                capabilities: "[ESS]",
                frequency: 2462,
                rssi: -50,
                hash: "ios-demo-korea-official",
                channelWidth: "20 MHz",
                wifiStandard: "802.11n",
                ftmSupported: false,
                vendorOuiSummary: "A4:8D:3B",
                scannedAt: scannedAt + 2
            ),
            sample(
                ssid: "Korea_Free_WiFi_Coupon",
                bssid: "7A:7B:7C:01:02:03",
                security: .open,
                capabilities: "[ESS]",
                frequency: 2462,
                rssi: -43,
                hash: "ios-demo-lure-coupon",
                channelWidth: "20 MHz",
                wifiStandard: "802.11n",
                ftmSupported: false,
                vendorOuiSummary: "00:50:F2",
                scannedAt: scannedAt + 3
            ),
            sample(
                ssid: "Daejeon_Free_WiFi",
                bssid: "A0:B1:C2:AA:BB:CC",
                security: .open,
                capabilities: "[ESS]",
                frequency: 2437,
                rssi: -72,
                hash: "ios-demo-daejeon-open",
                channelWidth: "20 MHz",
                wifiStandard: "802.11n",
                ftmSupported: false,
                vendorOuiSummary: "00:50:F2",
                scannedAt: scannedAt
            )
        ]
    }

    private static func sample(
        ssid: String,
        bssid: String,
        security: SecurityType,
        capabilities: String,
        frequency: Int,
        rssi: Int,
        hash: String,
        channelWidth: String,
        wifiStandard: String,
        ftmSupported: Bool,
        vendorOuiSummary: String,
        scannedAt: Int64
    ) -> WifiAccessPoint {
        WifiAccessPoint(
            ssid: ssid,
            bssid: bssid,
            oui: OuiExtractor.extract(bssid),
            capabilities: capabilities,
            securityType: security,
            frequency: frequency,
            rssi: rssi,
            timestamp: scannedAt,
            informationElementHash: hash,
            scannedAt: scannedAt,
            channelWidth: channelWidth,
            wifiStandard: wifiStandard,
            ftmSupported: ftmSupported,
            vendorOuiSummary: vendorOuiSummary,
            isDemo: true
        )
    }
}

final class HistoryStore {
    private let url: URL

    init(filename: String = "risk-history.json") {
        let base = FileManager.default.urls(for: .applicationSupportDirectory, in: .userDomainMask).first!
        let folder = base.appendingPathComponent("SafeWiFi", isDirectory: true)
        try? FileManager.default.createDirectory(at: folder, withIntermediateDirectories: true)
        url = folder.appendingPathComponent(filename)
    }

    func load() -> [RiskHistoryRecord] {
        guard let data = try? Data(contentsOf: url) else { return [] }
        return (try? JSONDecoder().decode([RiskHistoryRecord].self, from: data)) ?? []
    }

    func save(_ records: [RiskHistoryRecord]) {
        guard let data = try? JSONEncoder().encode(records) else { return }
        try? data.write(to: url, options: [.atomic])
    }

    func append(_ records: [RiskHistoryRecord]) -> [RiskHistoryRecord] {
        let merged = records + load()
        save(merged)
        return merged
    }

    func deleteSession(_ sessionId: Int64) -> [RiskHistoryRecord] {
        let updated = load().filter { $0.scanSessionId != sessionId }
        save(updated)
        return updated
    }

    func deleteAll() -> [RiskHistoryRecord] {
        save([])
        return []
    }
}

final class VoiceGuideSpeaker {
    private let synthesizer = AVSpeechSynthesizer()

    func speak(_ text: String) {
        let utterance = AVSpeechUtterance(string: text)
        utterance.voice = AVSpeechSynthesisVoice(language: "ko-KR")
        utterance.rate = 0.45
        synthesizer.speak(utterance)
    }
}
