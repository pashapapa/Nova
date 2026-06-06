import SwiftUI
import shared

struct LoginView: View {
    @ObservedObject var vm: AuthObservableViewModel

    @State private var username = ""
    @State private var password = ""
    @State private var isRegister = false
    @State private var showPassword = false

    var body: some View {
        ZStack {
            Color.adaptiveBackground.ignoresSafeArea()

            ScrollView {
                VStack(spacing: 0) {
                    // Header
                    VStack(spacing: 8) {
                        Text("✦ NOVA")
                            .font(.novaDisplay)
                            .foregroundColor(.nebulaPurple)
                        Text("Your space companion")
                            .novaBodySmall()
                    }
                    .padding(.top, 80)
                    .padding(.bottom, 48)

                    // Tab selector
                    HStack(spacing: 0) {
                        tabButton(title: "Sign In",  selected: !isRegister) { isRegister = false }
                        tabButton(title: "Register", selected:  isRegister) { isRegister = true  }
                    }
                    .background(Color.adaptiveSurface)
                    .cornerRadius(10)
                    .padding(.bottom, 28)

                    // Fields
                    VStack(spacing: 16) {
                        NovaTextField(label: "Username", text: $username)
                        NovaTextField(label: "Password", text: $password, isSecure: !showPassword)

                        HStack {
                            Spacer()
                            Button(showPassword ? "Hide password" : "Show password") {
                                showPassword.toggle()
                            }
                            .novaCaption()
                            .foregroundColor(.nebulaPurple)
                        }
                    }

                    // Error
                    if let err = vm.state.error {
                        Text(err)
                            .font(.novaCaption)
                            .foregroundColor(.supernovaRed)
                            .padding(.top, 8)
                    }

                    // CTA
                    NovaPrimaryButton(
                        isRegister ? "Create Account" : "Sign In",
                        isLoading: vm.state.isLoading
                    ) {
                        if isRegister { vm.register(username: username, password: password) }
                        else          { vm.login(username: username, password: password) }
                    }
                    .padding(.top, 24)
                }
                .padding(.horizontal, 24)
            }
        }
        .onAppear { NovaAnalytics.logScreen(NovaAnalytics.launchAuth) }
    }

    private func tabButton(title: String, selected: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title)
                .font(.novaTitleM)
                .foregroundColor(selected ? .white : .adaptiveSubtle)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 10)
                .background(selected ? Color.nebulaPurple : Color.clear)
                .cornerRadius(8)
        }
        .padding(4)
    }
}
