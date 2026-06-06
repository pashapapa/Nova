import SwiftUI

// MARK: - Colors
extension Color {
    // Dark palette (space theme)
    static let cosmosBlack       = Color(hex: "#080816")
    static let cosmosDark        = Color(hex: "#0F0F2A")
    static let cosmosCard        = Color(hex: "#161630")
    static let cosmosBorder      = Color(hex: "#252550")

    static let nebulaPurple      = Color(hex: "#7B6CFF")
    static let nebulaPurpleLight = Color(hex: "#AA9EFF")
    static let starBlue          = Color(hex: "#4DAAFF")
    static let auroraGreen       = Color(hex: "#4ECCA3")
    static let solarAmber        = Color(hex: "#FFB347")
    static let supernovaRed      = Color(hex: "#FF6B6B")

    static let textPrimary       = Color(hex: "#EEF0FF")
    static let textSecondary     = Color(hex: "#8B90C0")
    static let textHint          = Color(hex: "#555880")

    // Semantic colors (adapt to light/dark)
    static let novaBackground = Color("NovaBackground")
    static let novaSurface    = Color("NovaSurface")
    static let novaPrimary    = Color("NovaPrimary")
    static let novaOnPrimary  = Color("NovaOnPrimary")
    static let novaOnSurface  = Color("NovaOnSurface")
    static let novaSubtle     = Color("NovaSubtle")
}

// MARK: - Hex initialiser
extension Color {
    init(hex: String) {
        let hex = hex.trimmingCharacters(in: CharacterSet.alphanumerics.inverted)
        var int: UInt64 = 0
        Scanner(string: hex).scanHexInt64(&int)
        let r = Double((int >> 16) & 0xFF) / 255
        let g = Double((int >> 8)  & 0xFF) / 255
        let b = Double(int         & 0xFF) / 255
        self.init(red: r, green: g, blue: b)
    }
}

// MARK: - Color asset fallbacks (used until xcassets are set up)
extension Color {
    static var adaptiveBackground: Color {
        Color(UIColor { t in t.userInterfaceStyle == .dark ? UIColor(Color.cosmosBlack) : UIColor(Color(hex: "#F5F6FF")) })
    }
    static var adaptiveSurface: Color {
        Color(UIColor { t in t.userInterfaceStyle == .dark ? UIColor(Color.cosmosCard) : .white })
    }
    static var adaptivePrimary: Color { .nebulaPurple }
    static var adaptiveOnSurface: Color {
        Color(UIColor { t in t.userInterfaceStyle == .dark ? UIColor(Color.textPrimary) : UIColor(Color(hex: "#0A0B24")) })
    }
    static var adaptiveSubtle: Color {
        Color(UIColor { t in t.userInterfaceStyle == .dark ? UIColor(Color.textSecondary) : UIColor(Color(hex: "#4A4E7A")) })
    }
}
