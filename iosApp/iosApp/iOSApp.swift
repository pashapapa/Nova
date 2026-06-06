import SwiftUI
import FirebaseCore
import shared

@main
struct iOSApp: App {

    init() {
        FirebaseApp.configure()
        KoinHelperKt.doInitKoin()
    }

    var body: some Scene {
        WindowGroup {
            AppNavigation()
                .preferredColorScheme(.none) // следует системной теме
        }
    }
}
