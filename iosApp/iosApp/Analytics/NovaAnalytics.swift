import Foundation
import FirebaseAnalytics
import shared

// MARK: - Firebase Analytics bridge (iOS-native)
enum NovaAnalytics {

    static func logScreen(_ name: String) {
        Analytics.logEvent(AnalyticsEventScreenView, parameters: [
            AnalyticsParameterScreenName: name,
            AnalyticsParameterScreenClass: name
        ])
    }

    static func logEvent(_ name: String, params: [String: String] = [:]) {
        Analytics.logEvent(name, parameters: params)
    }
}

// Screen name constants mirror the shared module
extension NovaAnalytics {
    static let launchAuth    = ScreenNames.shared.LAUNCH_AUTH
    static let launchHome    = ScreenNames.shared.LAUNCH_HOME
    static let launchApod    = ScreenNames.shared.LAUNCH_APOD
    static let launchMars    = ScreenNames.shared.LAUNCH_MARS
    static let launchNeo     = ScreenNames.shared.LAUNCH_NEO
    static let launchJournal = ScreenNames.shared.LAUNCH_JOURNAL
    static let launchProfile = ScreenNames.shared.LAUNCH_PROFILE
}
