import SwiftUI

// MARK: - Primary Button
struct NovaPrimaryButton: View {
    let title: String
    let isLoading: Bool
    let action: () -> Void

    init(_ title: String, isLoading: Bool = false, action: @escaping () -> Void) {
        self.title = title
        self.isLoading = isLoading
        self.action = action
    }

    var body: some View {
        Button(action: action) {
            Group {
                if isLoading {
                    ProgressView()
                        .progressViewStyle(CircularProgressViewStyle(tint: .white))
                } else {
                    Text(title)
                        .font(.novaTitleM)
                        .foregroundColor(.white)
                }
            }
            .frame(maxWidth: .infinity)
            .frame(height: 52)
        }
        .background(Color.nebulaPurple)
        .cornerRadius(12)
        .disabled(isLoading)
    }
}

// MARK: - Text Field
struct NovaTextField: View {
    let label: String
    @Binding var text: String
    var isSecure: Bool = false

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(label)
                .novaCaption()

            Group {
                if isSecure {
                    SecureField("", text: $text)
                } else {
                    TextField("", text: $text)
                }
            }
            .padding(.horizontal, 14)
            .padding(.vertical, 12)
            .background(Color.adaptiveSurface)
            .cornerRadius(10)
            .overlay(
                RoundedRectangle(cornerRadius: 10)
                    .stroke(Color.cosmosBorder, lineWidth: 1)
            )
            .font(.novaBody)
            .foregroundColor(.adaptiveOnSurface)
        }
    }
}

// MARK: - Card
struct NovaCard<Content: View>: View {
    let content: () -> Content

    init(@ViewBuilder content: @escaping () -> Content) {
        self.content = content
    }

    var body: some View {
        content()
            .background(Color.adaptiveSurface)
            .cornerRadius(16)
            .overlay(
                RoundedRectangle(cornerRadius: 16)
                    .stroke(Color.cosmosBorder.opacity(0.6), lineWidth: 0.5)
            )
    }
}

// MARK: - Loading View
struct NovaLoadingView: View {
    var body: some View {
        VStack(spacing: 16) {
            ProgressView()
                .progressViewStyle(CircularProgressViewStyle(tint: .nebulaPurple))
                .scaleEffect(1.4)
            Text("Loading…")
                .novaBodySmall()
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }
}

// MARK: - Error View
struct NovaErrorView: View {
    let message: String
    let retry: () -> Void

    var body: some View {
        VStack(spacing: 20) {
            Image(systemName: "exclamationmark.triangle")
                .font(.system(size: 44))
                .foregroundColor(.supernovaRed)
            Text(message)
                .novaBodySmall()
                .multilineTextAlignment(.center)
            NovaPrimaryButton("Retry", action: retry)
                .frame(width: 140)
        }
        .padding(32)
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }
}

// MARK: - Badge
struct NovaBadge: View {
    let text: String
    var color: Color = .nebulaPurple

    var body: some View {
        Text(text)
            .font(.novaLabel)
            .foregroundColor(color)
            .padding(.horizontal, 8)
            .padding(.vertical, 3)
            .background(color.opacity(0.15))
            .cornerRadius(6)
    }
}

// MARK: - AsyncImage wrapper
struct NovaAsyncImage: View {
    let url: String
    var contentMode: ContentMode = .fill

    var body: some View {
        AsyncImage(url: URL(string: url)) { phase in
            switch phase {
            case .empty:
                Rectangle()
                    .fill(Color.cosmosCard)
                    .overlay(ProgressView().tint(.nebulaPurple))
            case .success(let image):
                image.resizable().aspectRatio(contentMode: contentMode)
            case .failure:
                Rectangle()
                    .fill(Color.cosmosCard)
                    .overlay(Image(systemName: "photo").foregroundColor(.textHint))
            @unknown default:
                EmptyView()
            }
        }
    }
}
