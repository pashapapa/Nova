import SwiftUI
import shared

struct NeoView: View {
    @StateObject private var vm = NeoObservableViewModel()

    var body: some View {
        VStack(spacing: 0) {
            // Filter toggle
            HStack {
                Spacer()
                Toggle(isOn: Binding(
                    get: { vm.state.hazardousOnly },
                    set: { _ in vm.toggleHazardous() }
                )) {
                    Label("Hazardous only", systemImage: "exclamationmark.triangle")
                        .foregroundColor(.supernovaRed)
                        .font(.novaBodySmall)
                }
                .toggleStyle(.switch)
                .tint(.supernovaRed)
            }
            .padding(.horizontal, 16)
            .padding(.vertical, 8)

            if vm.state.isLoading {
                NovaLoadingView()
            } else if let err = vm.state.error {
                NovaErrorView(message: err) { vm.loadCurrentWeek() }
            } else {
                List(vm.state.filtered, id: \.id) { neo in
                    NeoRow(neo: neo)
                        .listRowBackground(
                            neo.isPotentiallyHazardous
                                ? Color.supernovaRed.opacity(0.08)
                                : Color.adaptiveSurface
                        )
                        .listRowInsets(EdgeInsets(top: 6, leading: 16, bottom: 6, trailing: 16))
                }
                .listStyle(.plain)
            }
        }
        .background(Color.adaptiveBackground)
        .onAppear {
            NovaAnalytics.logScreen(NovaAnalytics.launchNeo)
            vm.loadCurrentWeek()
        }
    }
}

private struct NeoRow: View {
    let neo: NearEarthObject

    var body: some View {
        NovaCard {
            VStack(alignment: .leading, spacing: 10) {
                HStack {
                    Text(neo.name)
                        .font(.novaTitleM)
                        .foregroundColor(.adaptiveOnSurface)
                    Spacer()
                    if neo.isPotentiallyHazardous {
                        Image(systemName: "exclamationmark.triangle.fill")
                            .foregroundColor(.supernovaRed)
                    }
                }

                HStack {
                    neoStat(label: "Approach", value: neo.closeApproachDate)
                    Spacer()
                    neoStat(label: "Velocity", value: "\(String(neo.relativeVelocityKmPerSec.prefix(6))) km/s")
                }

                Text("Diameter: \(String(format: "%.3f", neo.estimatedDiameterMinKm)) – \(String(format: "%.3f", neo.estimatedDiameterMaxKm)) km")
                    .font(.novaCaption)
                    .foregroundColor(.adaptiveSubtle)
            }
            .padding(14)
        }
    }

    private func neoStat(label: String, value: String) -> some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(label).novaCaption()
            Text(value).novaBodySmall().foregroundColor(.adaptiveOnSurface)
        }
    }
}
