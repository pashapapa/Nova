import SwiftUI

// MARK: - Navigation routes
enum Route: Hashable {
    case mars
    case neo
    case journal
    case profile
}

// MARK: - Root app navigation
// Login → (NavigationStack with tab-like bottom bar) → screens
struct AppNavigation: View {
    @StateObject private var authVM = AuthObservableViewModel()

    var body: some View {
        Group {
            if authVM.state.isAuthenticated {
                MainTabView(authVM: authVM)
            } else {
                LoginView(vm: authVM)
            }
        }
        .animation(.easeInOut(duration: 0.3), value: authVM.state.isAuthenticated)
    }
}

// MARK: - Main tab view (after login)
struct MainTabView: View {
    @ObservedObject var authVM: AuthObservableViewModel

    var body: some View {
        TabView {
            NavigationStack {
                ApodView()
                    .navigationTitle("Today")
            }
            .tabItem { Label("APOD", systemImage: "sparkles") }

            NavigationStack {
                MarsView()
                    .navigationTitle("Mars")
            }
            .tabItem { Label("Mars", systemImage: "globe.europe.africa") }

            NavigationStack {
                NeoView()
                    .navigationTitle("Asteroids")
            }
            .tabItem { Label("Asteroids", systemImage: "wind") }

            NavigationStack {
                JournalView(userId: authVM.state.currentUser?.id ?? 0)
                    .navigationTitle("Journal")
            }
            .tabItem { Label("Journal", systemImage: "book") }

            NavigationStack {
                ProfileView(vm: authVM)
                    .navigationTitle("Profile")
            }
            .tabItem { Label("Profile", systemImage: "person.circle") }
        }
        .tint(.nebulaPurple)
    }
}
