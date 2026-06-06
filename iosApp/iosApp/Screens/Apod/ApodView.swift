import SwiftUI
import shared

struct ApodView: View {
    @StateObject private var vm = ApodObservableViewModel()

    var body: some View {
        ZStack {
            Color.adaptiveBackground.ignoresSafeArea()

            Group {
                if vm.state.isLoading {
                    NovaLoadingView()
                } else if let err = vm.state.error {
                    NovaErrorView(message: err) {
                        vm.handleIntent(ApodIntentRetry.shared)
                    }
                } else if let apod = vm.state.apod {
                    ApodContentView(apod: apod)
                }
            }
        }
        .onAppear { NovaAnalytics.logScreen(NovaAnalytics.launchApod) }
    }
}

// MARK: - Content
private struct ApodContentView: View {
    let apod: Apod

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 0) {
                // Hero image
                NovaAsyncImage(url: apod.url)
                    .frame(height: 300)
                    .clipped()

                VStack(alignment: .leading, spacing: 12) {
                    // Meta row
                    HStack {
                        NovaBadge(text: apod.date, color: .nebulaPurple)
                        Spacer()
                        if let cr = apod.copyright, !cr.isEmpty {
                            Text("© \(cr.trimmingCharacters(in: .whitespacesAndNewlines))")
                                .novaCaption()
                        }
                    }

                    // Title
                    Text(apod.title)
                        .font(.novaH2)
                        .foregroundColor(.adaptiveOnSurface)

                    // Media type badge
                    if apod.mediaType == "video" {
                        NovaBadge(text: "VIDEO", color: .starBlue)
                    }

                    // Explanation
                    Text(apod.explanation)
                        .novaBodySmall()
                        .lineSpacing(4)
                }
                .padding(16)
            }
        }
        .background(Color.adaptiveBackground)
    }
}
