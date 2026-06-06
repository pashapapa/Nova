import SwiftUI
import shared

struct ProfileView: View {
    @ObservedObject var vm: AuthObservableViewModel

    var body: some View {
        ZStack {
            Color.adaptiveBackground.ignoresSafeArea()

            VStack(spacing: 32) {
                Spacer()

                // Avatar
                ZStack {
                    Circle()
                        .fill(Color.nebulaPurple.opacity(0.2))
                        .frame(width: 96, height: 96)
                    Text(initials)
                        .font(.novaH2)
                        .foregroundColor(.nebulaPurple)
                }

                // User info
                VStack(spacing: 6) {
                    Text(vm.state.currentUser?.username ?? "—")
                        .font(.novaH3)
                        .foregroundColor(.adaptiveOnSurface)
                    Text("Observer since \(since)")
                        .novaBodySmall()
                }

                // Stats card
                NovaCard {
                    HStack {
                        statItem(label: "User ID", value: "#\(vm.state.currentUser?.id ?? 0)")
                        Divider().frame(height: 40)
                        statItem(label: "Account", value: "Active")
                    }
                    .padding(.vertical, 16)
                    .padding(.horizontal, 24)
                }
                .padding(.horizontal, 24)

                Spacer()

                // Sign out
                NovaPrimaryButton("Sign Out") {
                    vm.logout()
                }
                .padding(.horizontal, 24)
                .padding(.bottom, 32)
            }
        }
        .onAppear { NovaAnalytics.logScreen(NovaAnalytics.launchProfile) }
    }

    private var initials: String {
        String((vm.state.currentUser?.username.prefix(2) ?? "?").uppercased())
    }

    private var since: String {
        String((vm.state.currentUser?.createdAt ?? "—").prefix(10))
    }

    private func statItem(label: String, value: String) -> some View {
        VStack(spacing: 4) {
            Text(value)
                .font(.novaTitleL)
                .foregroundColor(.nebulaPurple)
            Text(label)
                .novaCaption()
        }
        .frame(maxWidth: .infinity)
    }
}
