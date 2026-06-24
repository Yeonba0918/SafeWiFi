import SwiftUI

struct RootView: View {
    @EnvironmentObject private var viewModel: SafeWiFiViewModel

    var body: some View {
        NavigationStack(path: $viewModel.path) {
            HomeScreen()
                .navigationDestination(for: SafeWiFiViewModel.Destination.self) { destination in
                    switch destination {
                    case .onboarding:
                        OnboardingScreen()
                    case .home:
                        HomeScreen()
                    case .scan:
                        ScanScreen()
                    case .apList:
                        ApListScreen()
                    case .detail:
                        RiskResultScreen()
                    case .officialDb:
                        OfficialWifiScreen()
                    case .history:
                        HistoryScreen()
                    case .settings:
                        SettingsScreen()
                    }
                }
        }
        .tint(AppColors.primary)
    }
}

enum AppColors {
    static let primary = Color(red: 0.04, green: 0.37, blue: 0.91)
    static let success = Color(red: 0.07, green: 0.53, blue: 0.29)
    static let warning = Color(red: 0.94, green: 0.54, blue: 0.00)
    static let danger = Color(red: 0.83, green: 0.18, blue: 0.18)
    static let background = Color(red: 0.96, green: 0.98, blue: 1.00)
    static let text = Color(red: 0.09, green: 0.13, blue: 0.20)
    static let secondaryText = Color(red: 0.36, green: 0.40, blue: 0.48)
}

struct SafeCard<Content: View>: View {
    var tint: Color = .white
    var border: Color = Color.gray.opacity(0.18)
    @ViewBuilder var content: Content

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            content
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(tint)
        .clipShape(RoundedRectangle(cornerRadius: 8, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 8, style: .continuous)
                .stroke(border, lineWidth: 1)
        )
        .shadow(color: .black.opacity(0.05), radius: 8, x: 0, y: 3)
    }
}

struct IconCircle: View {
    var systemName: String
    var color: Color = AppColors.primary
    var size: CGFloat = 48

    var body: some View {
        Image(systemName: systemName)
            .font(.system(size: size * 0.43, weight: .bold))
            .foregroundStyle(color)
            .frame(width: size, height: size)
            .background(color.opacity(0.12))
            .clipShape(Circle())
            .overlay(Circle().stroke(color.opacity(0.20), lineWidth: 1))
    }
}

struct AppHeader: View {
    var title: String
    var subtitle: String?
    var showLogo = false

    var body: some View {
        HStack(spacing: 12) {
            if showLogo {
                IconCircle(systemName: "shield.lefthalf.filled", size: 52)
            }
            VStack(alignment: .leading, spacing: 2) {
                Text(title)
                    .font(.title.bold())
                    .foregroundStyle(AppColors.text)
                if let subtitle {
                    Text(subtitle)
                        .font(.callout)
                        .foregroundStyle(AppColors.secondaryText)
                }
            }
            Spacer()
        }
        .padding(.horizontal, 20)
        .padding(.top, 10)
    }
}

struct PrimaryButton: View {
    var title: String
    var systemName: String
    var disabled = false
    var action: () -> Void

    var body: some View {
        Button(action: action) {
            Label(title, systemImage: systemName)
                .font(.title3.bold())
                .frame(maxWidth: .infinity)
                .padding(.vertical, 18)
        }
        .buttonStyle(.borderedProminent)
        .tint(AppColors.primary)
        .disabled(disabled)
    }
}

struct SignalChip: View {
    var title: String
    var systemName: String?
    var color: Color = AppColors.primary

    var body: some View {
        HStack(spacing: 6) {
            if let systemName {
                Image(systemName: systemName)
            }
            Text(title)
                .lineLimit(1)
        }
        .font(.subheadline.bold())
        .foregroundStyle(color)
        .padding(.horizontal, 10)
        .padding(.vertical, 7)
        .background(color.opacity(0.10))
        .clipShape(RoundedRectangle(cornerRadius: 8, style: .continuous))
        .overlay(RoundedRectangle(cornerRadius: 8).stroke(color.opacity(0.22), lineWidth: 1))
    }
}

struct RiskBadge: View {
    var result: RiskResult

    var body: some View {
        SignalChip(
            title: "\(result.level.rawValue) / \(result.score)",
            systemName: riskIcon(score: result.score),
            color: riskColor(score: result.score)
        )
    }
}

func riskColor(score: Int) -> Color {
    if score >= 90 { return AppColors.danger }
    if score >= 60 { return Color.red }
    if score >= 30 { return AppColors.warning }
    return AppColors.success
}

func riskIcon(score: Int) -> String {
    if score >= 60 { return "exclamationmark.triangle.fill" }
    if score >= 30 { return "info.circle.fill" }
    return "checkmark.circle.fill"
}

struct BottomBar: View {
    @EnvironmentObject private var viewModel: SafeWiFiViewModel
    var selected: String

    var body: some View {
        HStack {
            bottomItem("홈", "house.fill", selected == "home") { viewModel.path = [] }
            bottomItem("검사", "magnifyingglass", selected == "scan") { viewModel.path.append(.scan) }
            bottomItem("기록", "clock.arrow.circlepath", selected == "history") { viewModel.path.append(.history) }
            bottomItem("설정", "gearshape.fill", selected == "settings") { viewModel.path.append(.settings) }
        }
        .padding(.horizontal, 18)
        .padding(.vertical, 10)
        .background(Color.white)
    }

    private func bottomItem(_ title: String, _ icon: String, _ active: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            VStack(spacing: 4) {
                Image(systemName: icon)
                    .font(.title2.bold())
                Text(title)
                    .font(.caption.bold())
            }
            .frame(maxWidth: .infinity)
            .foregroundStyle(active ? AppColors.primary : AppColors.secondaryText)
        }
    }
}

struct HomeScreen: View {
    @EnvironmentObject private var viewModel: SafeWiFiViewModel

    var body: some View {
        VStack(spacing: 0) {
            AppHeader(title: "SafeWiFi", subtitle: "iOS 공공 Wi‑Fi 의심도 분석", showLogo: true)
            ScrollView {
                VStack(spacing: 14) {
                    SafeCard(tint: AppColors.primary.opacity(0.10), border: AppColors.primary.opacity(0.18)) {
                        HStack(alignment: .center, spacing: 16) {
                            VStack(alignment: .leading, spacing: 10) {
                                SignalChip(title: "iOS 제약 대응", systemName: "iphone", color: AppColors.success)
                                Text("공공 Wi‑Fi 안전 검사")
                                    .font(.title.bold())
                                    .foregroundStyle(AppColors.text)
                                Text("현재 연결 Wi‑Fi와 데모 주변 AP를 로컬에서 분석하고 Evil Twin 의심 신호를 점수로 보여줍니다.")
                                    .foregroundStyle(AppColors.secondaryText)
                            }
                            Spacer()
                            IconCircle(systemName: "shield.lefthalf.filled", size: 74)
                        }
                        PrimaryButton(title: "검사 시작", systemName: "magnifyingglass") {
                            viewModel.startScan()
                        }
                    }

                    SafeCard {
                        HStack {
                            Text("안전 분석 원칙")
                                .font(.headline)
                            Spacer()
                            SignalChip(title: "데모 포함", systemName: "testtube.2", color: AppColors.warning)
                        }
                        infoRow("checkmark.circle.fill", "로컬 분석", "스캔/진단 결과는 외부 서버로 전송하지 않습니다.", AppColors.success)
                        infoRow("lock.shield.fill", "개인정보 보호", "계정, 비밀번호, 결제 정보는 수집하지 않습니다.", AppColors.primary)
                        infoRow("info.circle.fill", "의심도 분석", "결과는 공격 확정이 아니라 여러 단서 기반 추정입니다.", AppColors.warning)
                    }

                    LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 10) {
                        quickAction("주변 AP 목록", "최근 분석 결과", "list.bullet") { viewModel.path.append(.apList) }
                        quickAction("공식 공공 Wi‑Fi DB", "샘플/향후 API", "wifi") { viewModel.path.append(.officialDb) }
                        quickAction("검사 기록", "로컬 히스토리", "clock.arrow.circlepath") { viewModel.path.append(.history) }
                        quickAction("배리어프리 설정", "큰 글씨/음성", "accessibility") { viewModel.path.append(.settings) }
                    }

                    SafeCard(tint: AppColors.success.opacity(0.10), border: AppColors.success.opacity(0.18)) {
                        Text("배리어프리 지원")
                            .font(.headline)
                        HStack {
                            feature("textformat.size", "큰 글씨")
                            feature("book.fill", "쉬운 설명")
                            feature("circle.lefthalf.filled", "고대비")
                            feature("speaker.wave.2.fill", "음성 안내")
                        }
                    }
                }
                .padding(20)
            }
            BottomBar(selected: "home")
        }
        .background(AppColors.background.ignoresSafeArea())
        .navigationBarBackButtonHidden(true)
    }

    private func infoRow(_ icon: String, _ title: String, _ body: String, _ color: Color) -> some View {
        HStack(spacing: 12) {
            IconCircle(systemName: icon, color: color, size: 38)
            VStack(alignment: .leading) {
                Text(title).font(.headline)
                Text(body).font(.subheadline).foregroundStyle(AppColors.secondaryText)
            }
        }
    }

    private func quickAction(_ title: String, _ subtitle: String, _ icon: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            SafeCard {
                IconCircle(systemName: icon, size: 42)
                Text(title)
                    .font(.headline)
                    .foregroundStyle(AppColors.text)
                    .frame(maxWidth: .infinity, alignment: .leading)
                Text(subtitle)
                    .font(.subheadline)
                    .foregroundStyle(AppColors.secondaryText)
                    .frame(maxWidth: .infinity, alignment: .leading)
            }
        }
        .buttonStyle(.plain)
    }

    private func feature(_ icon: String, _ title: String) -> some View {
        VStack(spacing: 5) {
            Image(systemName: icon).foregroundStyle(AppColors.success)
            Text(title).font(.caption.bold())
        }
        .frame(maxWidth: .infinity)
    }
}

struct OnboardingScreen: View {
    @EnvironmentObject private var viewModel: SafeWiFiViewModel

    var body: some View {
        VStack(spacing: 0) {
            AppHeader(title: "SafeWiFi", subtitle: "권한 안내 1/3", showLogo: true)
            ProgressView(value: 0.34)
                .padding(.horizontal, 20)
            ScrollView {
                VStack(spacing: 14) {
                    SafeCard(tint: AppColors.primary.opacity(0.10), border: AppColors.primary.opacity(0.18)) {
                        Text("앱 권한 안내")
                            .font(.title.bold())
                        Text("iOS에서는 주변 AP 전체 스캔이 제한됩니다. 현재 연결 Wi‑Fi 확인에는 Access WiFi Information 권한과 위치 권한이 필요할 수 있습니다.")
                            .foregroundStyle(AppColors.secondaryText)
                    }
                    permissionCard("location.fill", "위치 권한", "현재 연결된 Wi‑Fi 정보를 확인하기 위해 필요할 수 있습니다. 위치 정보는 외부 서버로 전송하지 않습니다.", AppColors.primary)
                    permissionCard("wifi", "Access WiFi Information", "Apple Developer 계정에서 앱 식별자에 Wi‑Fi 정보 접근 capability를 켜야 합니다.", AppColors.success)
                    permissionCard("hand.raised.fill", "비공격 기능 보장", "가짜 AP 생성, 접속 해제 공격, 패킷 주입, 트래픽 가로채기는 구현하지 않습니다.", AppColors.warning)
                }
                .padding(20)
            }
            VStack(spacing: 10) {
                PrimaryButton(title: "권한 허용하고 시작", systemName: "checkmark.shield.fill") {
                    viewModel.requestPermission()
                    viewModel.completeOnboarding()
                }
                Button("나중에 설정하기") {
                    viewModel.completeOnboarding()
                }
                .buttonStyle(.bordered)
            }
            .padding(20)
        }
        .background(AppColors.background.ignoresSafeArea())
    }

    private func permissionCard(_ icon: String, _ title: String, _ body: String, _ color: Color) -> some View {
        SafeCard {
            HStack(spacing: 12) {
                IconCircle(systemName: icon, color: color)
                VStack(alignment: .leading, spacing: 5) {
                    Text(title).font(.headline)
                    Text(body).foregroundStyle(AppColors.secondaryText)
                }
            }
        }
    }
}

struct ScanScreen: View {
    @EnvironmentObject private var viewModel: SafeWiFiViewModel

    var body: some View {
        VStack(spacing: 0) {
            ScrollView {
                VStack(spacing: 14) {
                    SafeCard(tint: AppColors.primary.opacity(0.10), border: AppColors.primary.opacity(0.18)) {
                        HStack(spacing: 16) {
                            IconCircle(systemName: "wifi.circle.fill", size: 76)
                            VStack(alignment: .leading, spacing: 8) {
                                Text(viewModel.isScanning ? "Wi‑Fi 검사 중" : "Wi‑Fi 검사")
                                    .font(.title.bold())
                                Text("iOS는 주변 AP 스캔을 제한하므로 현재 연결 Wi‑Fi와 데모 AP를 로컬에서 분석합니다.")
                                    .foregroundStyle(AppColors.secondaryText)
                            }
                        }
                    }
                    SafeCard {
                        Text("검사 단계").font(.headline)
                        step("wifi", "현재 연결 Wi‑Fi 확인", "NEHotspotNetwork.fetchCurrent 사용")
                        step("doc.text.magnifyingglass", "공식 DB 비교", "샘플 카탈로그와 향후 공공 API 교체 구조")
                        step("chart.bar.xaxis", "의심도 분석", "규칙 점수와 온디바이스 ML 힌트")
                    }
                    SafeCard {
                        Toggle("로그인 또는 동의 화면이 보였어요", isOn: $viewModel.captivePortalReported)
                        Toggle("계정/비밀번호/인증번호/결제 정보를 요구했어요", isOn: $viewModel.sensitiveLoginRequested)
                    }
                    PrimaryButton(
                        title: viewModel.isScanning ? "검사 진행 중" : "검사 시작",
                        systemName: viewModel.isScanning ? "hourglass" : "magnifyingglass",
                        disabled: viewModel.isScanning
                    ) {
                        viewModel.startScan()
                    }
                    SafeCard {
                        HStack {
                            VStack(alignment: .leading) {
                                Text("발견/분석 AP")
                                    .font(.subheadline)
                                    .foregroundStyle(AppColors.secondaryText)
                                Text("\(viewModel.apRisks.count)개")
                                    .font(.largeTitle.bold())
                            }
                            Spacer()
                            if viewModel.isScanning {
                                ProgressView()
                            }
                        }
                        Text(viewModel.scanStatus)
                            .foregroundStyle(AppColors.secondaryText)
                    }
                }
                .padding(20)
            }
        }
        .navigationTitle("Wi‑Fi 검사")
        .background(AppColors.background.ignoresSafeArea())
    }

    private func step(_ icon: String, _ title: String, _ body: String) -> some View {
        HStack(spacing: 12) {
            IconCircle(systemName: icon, size: 38)
            VStack(alignment: .leading) {
                Text(title).font(.headline)
                Text(body).font(.subheadline).foregroundStyle(AppColors.secondaryText)
            }
        }
    }
}

struct ApListScreen: View {
    @EnvironmentObject private var viewModel: SafeWiFiViewModel
    @State private var filter: RiskLevel?

    var filtered: [ApRisk] {
        guard let filter else { return viewModel.apRisks }
        return viewModel.apRisks.filter { $0.risk.level == filter }
    }

    var body: some View {
        VStack(spacing: 0) {
            ScrollView {
                VStack(spacing: 12) {
                    SafeCard(tint: AppColors.primary.opacity(0.10), border: AppColors.primary.opacity(0.18)) {
                        HStack {
                            IconCircle(systemName: "location.fill")
                            VStack(alignment: .leading) {
                                Text("현재 주변 네트워크")
                                    .font(.headline)
                                Text("총 \(viewModel.apRisks.count)개 AP 분석")
                                    .foregroundStyle(AppColors.secondaryText)
                            }
                            Spacer()
                            SignalChip(title: "로컬 분석", systemName: "lock.shield.fill")
                        }
                    }
                    ScrollView(.horizontal, showsIndicators: false) {
                        HStack {
                            filterButton("전체", nil)
                            filterButton("고위험", .high)
                            filterButton("의심", .suspicious)
                            filterButton("주의", .caution)
                            filterButton("정상", .normal)
                        }
                    }
                    Text("색상, 아이콘, 텍스트, 점수로 위험도를 함께 표시합니다. 결과는 공격 확정이 아니라 의심도 분석입니다.")
                        .font(.callout)
                        .foregroundStyle(AppColors.secondaryText)
                        .padding(.vertical, 4)
                    if filtered.isEmpty {
                        SafeCard {
                            Text("표시할 AP가 없습니다.")
                                .font(.headline)
                            Text("검사를 실행하거나 필터를 변경해 주세요.")
                        }
                    } else {
                        ForEach(filtered) { item in
                            Button {
                                viewModel.openRisk(item)
                            } label: {
                                ApRiskCard(item: item)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }
                .padding(20)
            }
            BottomBar(selected: "scan")
        }
        .navigationTitle("주변 AP 목록")
        .background(AppColors.background.ignoresSafeArea())
    }

    private func filterButton(_ title: String, _ value: RiskLevel?) -> some View {
        Button(title) { filter = value }
            .buttonStyle(.bordered)
            .tint(filter == value ? AppColors.primary : AppColors.secondaryText)
    }
}

struct ApRiskCard: View {
    var item: ApRisk

    var body: some View {
        let color = riskColor(score: item.risk.score)
        SafeCard(border: color.opacity(0.22)) {
            HStack(alignment: .top, spacing: 12) {
                RoundedRectangle(cornerRadius: 8).fill(color).frame(width: 6, height: 86)
                IconCircle(systemName: riskIcon(score: item.risk.score), color: color)
                VStack(alignment: .leading, spacing: 8) {
                    HStack(alignment: .top) {
                        VStack(alignment: .leading) {
                            Text(item.ap.ssid.isEmpty ? "(숨김 SSID)" : item.ap.ssid)
                                .font(.headline)
                                .lineLimit(1)
                            Text(item.ap.bssid)
                                .font(.subheadline)
                                .foregroundStyle(AppColors.secondaryText)
                        }
                        Spacer()
                        RiskBadge(result: item.risk)
                    }
                    HStack {
                        SignalChip(title: "\(item.ap.rssi) dBm", systemName: "wifi", color: signalColor(item.ap.rssi))
                        if item.ap.frequency > 0 {
                            SignalChip(title: "\(item.ap.frequency) MHz", systemName: "dot.radiowaves.left.and.right")
                        }
                        SignalChip(title: item.ap.securityType.rawValue, systemName: "lock.shield", color: AppColors.success)
                    }
                    if !item.ap.radioSummary.isEmpty {
                        Text(item.ap.radioSummary)
                            .font(.subheadline)
                            .foregroundStyle(AppColors.secondaryText)
                    }
                    HStack {
                        SignalChip(title: "\(Int(item.risk.mlProbability * 100))% ML", systemName: "exclamationmark.triangle.fill", color: AppColors.warning)
                        if item.ap.informationElementHash != nil {
                            SignalChip(title: "IE hash", systemName: "checkmark.circle.fill", color: AppColors.success)
                        }
                        if item.ap.isDemo {
                            SignalChip(title: "Demo", systemName: "testtube.2", color: AppColors.primary)
                        }
                    }
                }
            }
        }
    }

    private func signalColor(_ rssi: Int) -> Color {
        if rssi >= -45 { return AppColors.success }
        if rssi >= -65 { return AppColors.primary }
        return AppColors.warning
    }
}

struct RiskResultScreen: View {
    @EnvironmentObject private var viewModel: SafeWiFiViewModel

    var body: some View {
        ScrollView {
            VStack(spacing: 14) {
                if let item = viewModel.selectedRisk {
                    let color = riskColor(score: item.risk.score)
                    SafeCard(tint: color.opacity(0.10), border: color.opacity(0.22)) {
                        HStack(spacing: 14) {
                            IconCircle(systemName: riskIcon(score: item.risk.score), color: color, size: 64)
                            VStack(alignment: .leading, spacing: 6) {
                                Text(item.ap.ssid).font(.title.bold())
                                Text(item.ap.bssid).foregroundStyle(AppColors.secondaryText)
                                RiskBadge(result: item.risk)
                            }
                        }
                    }
                    SafeCard(tint: AppColors.warning.opacity(0.10), border: AppColors.warning.opacity(0.20)) {
                        Text("이 결과는 공격 확정이 아니라 의심도 분석입니다.")
                            .font(.headline)
                        Text("실제 공공 Wi‑Fi 안내문과 기관 안내를 함께 확인하세요.")
                            .foregroundStyle(AppColors.secondaryText)
                    }
                    section("요약") {
                        keyValue("의심도 점수", "\(item.risk.score)점")
                        keyValue("판정 문구", item.risk.level.rawValue)
                        keyValue("BSSID", item.ap.bssid)
                        if item.ap.frequency > 0 { keyValue("주파수", "\(item.ap.frequency) MHz") }
                    }
                    section("온디바이스 ML 힌트") {
                        keyValue("분류", item.risk.mlLabel)
                        keyValue("의심 확률", "\(Int(item.risk.mlProbability * 100))%")
                    }
                    section("의심 이유") {
                        ForEach(item.risk.reasons, id: \.self) { text in
                            Text(text).frame(maxWidth: .infinity, alignment: .leading)
                        }
                    }
                    section("권장 조치") {
                        ForEach(item.risk.recommendations, id: \.self) { text in
                            Text(text).frame(maxWidth: .infinity, alignment: .leading)
                        }
                    }
                } else {
                    SafeCard {
                        Text("선택된 결과가 없습니다.")
                            .font(.headline)
                    }
                }
            }
            .padding(20)
        }
        .navigationTitle("분석 상세")
        .background(AppColors.background.ignoresSafeArea())
    }

    private func section<Content: View>(_ title: String, @ViewBuilder content: () -> Content) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(title).font(.title3.bold())
            SafeCard { content() }
        }
    }

    private func keyValue(_ key: String, _ value: String) -> some View {
        HStack(alignment: .top) {
            Text(key).foregroundStyle(AppColors.secondaryText).frame(width: 120, alignment: .leading)
            Text(value).fontWeight(.semibold).frame(maxWidth: .infinity, alignment: .leading)
        }
    }
}

struct OfficialWifiScreen: View {
    @EnvironmentObject private var viewModel: SafeWiFiViewModel
    @State private var showGuide = false

    var body: some View {
        ScrollView {
            VStack(spacing: 12) {
                SafeCard(tint: AppColors.primary.opacity(0.10), border: AppColors.primary.opacity(0.18)) {
                    HStack {
                        IconCircle(systemName: "location.fill")
                        VStack(alignment: .leading) {
                            Text("공식 데이터 확인")
                                .font(.headline)
                            Text("현재는 데모 카탈로그를 로컬에서 사용합니다.")
                                .foregroundStyle(AppColors.secondaryText)
                        }
                    }
                }
                Toggle("안전 안내 보기", isOn: $showGuide)
                    .padding(.horizontal, 4)
                if showGuide {
                    guideCard("공식 SSID 확인", "공공장소 안내문 또는 기관 홈페이지에 적힌 SSID를 먼저 확인하세요.")
                    guideCard("개인정보 입력 주의", "공공 Wi‑Fi에서 금융 서비스와 개인정보 입력은 피하는 것이 좋습니다.")
                    guideCard("iOS 한계", "iOS 일반 앱은 주변 AP 전체 스캔을 수행할 수 없습니다.")
                } else {
                    ForEach(viewModel.officialWifis) { item in
                        SafeCard {
                            HStack(alignment: .top) {
                                IconCircle(systemName: "wifi", color: AppColors.success)
                                VStack(alignment: .leading, spacing: 5) {
                                    Text(item.ssid).font(.headline)
                                    Text(item.locationName)
                                    Text(item.address).font(.subheadline).foregroundStyle(AppColors.secondaryText)
                                    HStack {
                                        SignalChip(title: item.provider, systemName: "building.2")
                                        SignalChip(title: item.securityType?.rawValue ?? "보안 정보 없음", systemName: "lock.shield", color: AppColors.success)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            .padding(20)
        }
        .navigationTitle("공식 공공 Wi‑Fi DB")
        .background(AppColors.background.ignoresSafeArea())
    }

    private func guideCard(_ title: String, _ body: String) -> some View {
        SafeCard {
            Text(title).font(.headline)
            Text(body).foregroundStyle(AppColors.secondaryText)
        }
    }
}

struct HistoryScreen: View {
    @EnvironmentObject private var viewModel: SafeWiFiViewModel
    @State private var deleteTarget: RiskHistoryRecord?
    @State private var deleteAllRequested = false

    var body: some View {
        VStack(spacing: 0) {
            ScrollView {
                VStack(spacing: 12) {
                    SafeCard(tint: AppColors.primary.opacity(0.10), border: AppColors.primary.opacity(0.18)) {
                        HStack {
                            IconCircle(systemName: "clock.arrow.circlepath")
                            VStack(alignment: .leading) {
                                Text("최근 검사 요약").font(.headline)
                                Text("저장된 결과 \(viewModel.history.count)건")
                                    .foregroundStyle(AppColors.secondaryText)
                            }
                            Spacer()
                            SignalChip(title: "오프라인 저장", systemName: "lock.shield", color: AppColors.success)
                        }
                        Button(role: .destructive) {
                            deleteAllRequested = true
                        } label: {
                            Label("전체 기록 삭제", systemImage: "trash")
                                .frame(maxWidth: .infinity)
                        }
                        .buttonStyle(.bordered)
                        .disabled(viewModel.history.isEmpty)
                    }
                    if viewModel.history.isEmpty {
                        SafeCard {
                            Text("아직 저장된 검사 기록이 없습니다.")
                                .font(.headline)
                            Text("검사를 실행하면 결과가 이곳에 저장됩니다.")
                                .foregroundStyle(AppColors.secondaryText)
                        }
                    } else {
                        ForEach(viewModel.history) { item in
                            HistoryCard(item: item) {
                                viewModel.openHistory(item)
                            } onDelete: {
                                deleteTarget = item
                            }
                        }
                    }
                }
                .padding(20)
            }
            BottomBar(selected: "history")
        }
        .navigationTitle("검사 기록")
        .background(AppColors.background.ignoresSafeArea())
        .confirmationDialog("검사 기록 삭제", item: $deleteTarget) { item in
            Button("같은 검사 세션 기록 삭제", role: .destructive) {
                viewModel.deleteHistorySession(item.scanSessionId)
            }
            Button("취소", role: .cancel) {}
        } message: { item in
            Text("'\(item.ssid)'가 포함된 같은 검사 세션의 기록이 함께 삭제됩니다.")
        }
        .confirmationDialog("모든 검사 기록 삭제", isPresented: $deleteAllRequested) {
            Button("전체 삭제", role: .destructive) {
                viewModel.deleteAllHistory()
            }
            Button("취소", role: .cancel) {}
        } message: {
            Text("로컬에 저장된 위험 분석 기록이 모두 삭제됩니다.")
        }
    }
}

struct HistoryCard: View {
    var item: RiskHistoryRecord
    var onOpen: () -> Void
    var onDelete: () -> Void

    var body: some View {
        let color = riskColor(score: item.riskScore)
        SafeCard(border: color.opacity(0.22)) {
            HStack(spacing: 12) {
                IconCircle(systemName: riskIcon(score: item.riskScore), color: color)
                Button(action: onOpen) {
                    VStack(alignment: .leading, spacing: 4) {
                        Text(item.ssid).font(.headline).foregroundStyle(AppColors.text)
                        Text(formatDate(item.checkedAt)).font(.subheadline).foregroundStyle(AppColors.secondaryText)
                        Text("BSSID \(item.bssid)").font(.subheadline).foregroundStyle(AppColors.secondaryText)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                }
                .buttonStyle(.plain)
                VStack(alignment: .trailing, spacing: 8) {
                    SignalChip(title: "\(item.riskLevel.rawValue) / \(item.riskScore)", systemName: riskIcon(score: item.riskScore), color: color)
                    Button(role: .destructive, action: onDelete) {
                        Image(systemName: "trash")
                    }
                }
            }
        }
    }

    private func formatDate(_ millis: Int64) -> String {
        let date = Date(timeIntervalSince1970: Double(millis) / 1000.0)
        let formatter = DateFormatter()
        formatter.locale = Locale(identifier: "ko_KR")
        formatter.dateFormat = "yyyy.MM.dd HH:mm"
        return formatter.string(from: date)
    }
}

struct SettingsScreen: View {
    @EnvironmentObject private var viewModel: SafeWiFiViewModel
    @State private var draft = BarrierFreeSettings()

    var body: some View {
        VStack(spacing: 0) {
            ScrollView {
                VStack(spacing: 14) {
                    SafeCard {
                        Toggle("큰 글씨", isOn: $draft.largeText)
                        Toggle("쉬운 설명", isOn: $draft.easyExplanation)
                        Toggle("고대비", isOn: $draft.highContrast)
                        Toggle("음성 안내", isOn: $draft.voiceGuide)
                    }
                    SafeCard(tint: draft.highContrast ? .white : AppColors.primary.opacity(0.10), border: AppColors.primary.opacity(0.18)) {
                        Text("미리보기").font(.headline)
                        Text("의심도 분석 결과를 색상, 아이콘, 텍스트로 함께 보여줍니다.")
                        HStack {
                            SignalChip(title: "위험도", systemName: "checkmark.circle.fill", color: AppColors.success)
                            SignalChip(title: "권장 조치", systemName: "info.circle.fill", color: AppColors.warning)
                        }
                    }
                    PrimaryButton(title: "설정 적용", systemName: "checkmark.circle.fill") {
                        viewModel.updateSettings(draft)
                    }
                }
                .padding(20)
            }
            BottomBar(selected: "settings")
        }
        .navigationTitle("배리어프리 설정")
        .background(AppColors.background.ignoresSafeArea())
        .onAppear { draft = viewModel.settings }
    }
}
