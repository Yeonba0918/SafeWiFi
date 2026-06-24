import SwiftUI

@main
struct SafeWiFiApp: App {
    @StateObject private var viewModel = SafeWiFiViewModel()

    var body: some Scene {
        WindowGroup {
            RootView()
                .environmentObject(viewModel)
                .environment(\.font, viewModel.settings.largeText ? .title3 : .body)
                .preferredColorScheme(viewModel.settings.highContrast ? .light : nil)
        }
    }
}
