import SwiftUI

// MARK: - Typography
extension Font {
    static let novaDisplay   = Font.system(size: 34, weight: .bold,   design: .default)
    static let novaH1        = Font.system(size: 28, weight: .bold,   design: .default)
    static let novaH2        = Font.system(size: 22, weight: .semibold)
    static let novaH3        = Font.system(size: 18, weight: .semibold)
    static let novaTitleL    = Font.system(size: 17, weight: .semibold)
    static let novaTitleM    = Font.system(size: 15, weight: .medium)
    static let novaBody      = Font.system(size: 16, weight: .regular)
    static let novaBodySmall = Font.system(size: 14, weight: .regular)
    static let novaCaption   = Font.system(size: 12, weight: .medium)
    static let novaLabel     = Font.system(size: 11, weight: .medium)
}

// MARK: - Text style modifiers
struct NovaTextStyle: ViewModifier {
    let font: Font
    let color: Color

    func body(content: Content) -> some View {
        content
            .font(font)
            .foregroundColor(color)
    }
}

extension View {
    func novaDisplay()   -> some View { modifier(NovaTextStyle(font: .novaDisplay,   color: .adaptiveOnSurface)) }
    func novaH1()        -> some View { modifier(NovaTextStyle(font: .novaH1,        color: .adaptiveOnSurface)) }
    func novaH2()        -> some View { modifier(NovaTextStyle(font: .novaH2,        color: .adaptiveOnSurface)) }
    func novaH3()        -> some View { modifier(NovaTextStyle(font: .novaH3,        color: .adaptiveOnSurface)) }
    func novaTitleL()    -> some View { modifier(NovaTextStyle(font: .novaTitleL,    color: .adaptiveOnSurface)) }
    func novaTitleM()    -> some View { modifier(NovaTextStyle(font: .novaTitleM,    color: .adaptiveOnSurface)) }
    func novaBody()      -> some View { modifier(NovaTextStyle(font: .novaBody,      color: .adaptiveOnSurface)) }
    func novaBodySmall() -> some View { modifier(NovaTextStyle(font: .novaBodySmall, color: .adaptiveSubtle)) }
    func novaCaption()   -> some View { modifier(NovaTextStyle(font: .novaCaption,   color: .adaptiveSubtle)) }
    func novaLabel()     -> some View { modifier(NovaTextStyle(font: .novaLabel,     color: .adaptivePrimary)) }
}
