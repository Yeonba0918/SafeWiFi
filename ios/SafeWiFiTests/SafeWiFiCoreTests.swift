import XCTest
@testable import SafeWiFi

final class SafeWiFiCoreTests: XCTestCase {
    func testSsidSimilarityNormalizationAndClassification() {
        XCTAssertEqual(SsidSimilarity.normalize("SEOUL_Secure-Wi.Fi"), "seoulsecurewifi")
        XCTAssertEqual(SsidSimilarity.classify("SEOUL Secure", "SEOUL_Secure"), .exact)
        XCTAssertEqual(SsidSimilarity.classify("SEOUL Secure Login", "SEOUL_Secure"), .similar)
        XCTAssertEqual(SsidSimilarity.classify("CoffeeShop", "SEOUL_Secure"), .different)
    }

    func testSecurityTypeParser() {
        XCTAssertEqual(SecurityTypeParser.parse(capabilities: "[ESS]"), .open)
        XCTAssertEqual(SecurityTypeParser.parse(capabilities: "[WPA2-PSK-CCMP][RSN][ESS]"), .wpa2)
        XCTAssertEqual(SecurityTypeParser.parse(capabilities: "[SAE][ESS]"), .wpa3)
        XCTAssertEqual(SecurityTypeParser.parse(capabilities: "[EAP][RSN][ESS]"), .enterprise)
        XCTAssertEqual(SecurityTypeParser.parse(capabilities: "[WEP][ESS]"), .wep)
    }

    func testOuiExtraction() {
        XCTAssertEqual(OuiExtractor.extract("aa:bb:cc:11:22:33"), "AA:BB:CC")
        XCTAssertEqual(OuiExtractor.extract("AA:BB"), "UNKNOWN")
    }

    func testRiskLevelThresholds() {
        let analyzer = RiskAnalyzer()
        XCTAssertEqual(analyzer.levelForScore(0), .normal)
        XCTAssertEqual(analyzer.levelForScore(29), .normal)
        XCTAssertEqual(analyzer.levelForScore(30), .caution)
        XCTAssertEqual(analyzer.levelForScore(59), .caution)
        XCTAssertEqual(analyzer.levelForScore(60), .suspicious)
        XCTAssertEqual(analyzer.levelForScore(89), .suspicious)
        XCTAssertEqual(analyzer.levelForScore(90), .high)
    }

    func testFingerprintBuilderKeepsAvailableInformationElementHash() {
        let now: Int64 = 1_800_000_000_000
        let first = makeAccessPoint(
            ssid: "Korea_Free_WiFi",
            bssid: "C0:25:A5:10:20:31",
            rssi: -60,
            informationElementHash: nil,
            scannedAt: now
        )
        let second = makeAccessPoint(
            ssid: "Korea_Free_WiFi",
            bssid: "C0:25:A5:10:20:31",
            rssi: -54,
            informationElementHash: "stable-ie-hash",
            scannedAt: now + 1
        )

        let aggregate = FingerprintBuilder().aggregate([first, second])

        XCTAssertEqual(aggregate.count, 1)
        XCTAssertEqual(aggregate[0].rssi, -57)
        XCTAssertEqual(aggregate[0].informationElementHash, "stable-ie-hash")
    }

    func testSameNameDifferentBssidDemoStaysAtCautionLevel() throws {
        let now: Int64 = 1_800_000_000_000
        let aps = DemoWifiCatalog.sampleAccessPoints(scannedAt: now)
        let target = try XCTUnwrap(aps.first { $0.bssid == "A4:8D:3B:10:20:32" })
        let trusted = FingerprintBuilder().buildTrusted(
            from: aps.filter { $0.bssid == "C0:25:A5:10:20:31" || $0.bssid == "24:6F:28:10:20:30" },
            createdAt: now - 60_000
        )

        let risk = RiskAnalyzer().analyze(
            RiskAnalysisInput(
                ap: target,
                officialWifis: MockOfficialWifiRepository().nearCurrentArea(),
                fingerprints: trusted,
                sessionAps: aps,
                captivePortalReported: false,
                sensitiveLoginRequested: false
            )
        )

        XCTAssertEqual(risk.level, .caution)
        XCTAssertTrue((30...59).contains(risk.score), "score was \(risk.score), reasons: \(risk.reasons)")
    }

    func testRiskAnalyzerScoresObviousSecureNetworkDowngradeAsHighRisk() {
        let now: Int64 = 1_800_000_000_000
        let trusted = ApFingerprint(
            ssid: "SEOUL_Secure",
            bssid: "24:6F:28:10:20:30",
            oui: "24:6F:28",
            securityType: .wpa2,
            frequency: 5180,
            avgRssi: -58,
            rssiVariance: 4,
            informationElementHash: "trusted-ie",
            locationGroup: "seoul",
            trusted: true,
            createdAt: now - 60_000
        )
        let suspicious = makeAccessPoint(
            ssid: "SEOUL_Secure",
            bssid: "A4:8D:3B:10:20:30",
            securityType: .open,
            capabilities: "[ESS]",
            frequency: 2412,
            rssi: -25,
            informationElementHash: "changed-ie",
            scannedAt: now
        )

        let risk = RiskAnalyzer().analyze(
            RiskAnalysisInput(
                ap: suspicious,
                officialWifis: MockOfficialWifiRepository().nearCurrentArea(),
                fingerprints: [trusted],
                sessionAps: [suspicious],
                captivePortalReported: true,
                sensitiveLoginRequested: true
            )
        )

        XCTAssertEqual(risk.level, .high)
        XCTAssertGreaterThanOrEqual(risk.score, 90)
    }

    private func makeAccessPoint(
        ssid: String,
        bssid: String,
        securityType: SecurityType = .open,
        capabilities: String = "[ESS]",
        frequency: Int = 2462,
        rssi: Int,
        informationElementHash: String?,
        scannedAt: Int64
    ) -> WifiAccessPoint {
        WifiAccessPoint(
            ssid: ssid,
            bssid: bssid,
            oui: OuiExtractor.extract(bssid),
            capabilities: capabilities,
            securityType: securityType,
            frequency: frequency,
            rssi: rssi,
            timestamp: scannedAt,
            informationElementHash: informationElementHash,
            scannedAt: scannedAt,
            channelWidth: "20 MHz",
            wifiStandard: "802.11n",
            ftmSupported: false,
            vendorOuiSummary: OuiExtractor.extract(bssid),
            isDemo: true
        )
    }
}
