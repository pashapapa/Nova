import Foundation
import shared

@MainActor
final class AuthObservableViewModel: ObservableObject {
    @Published private(set) var state: AuthState
    @Published var navigateToHome = false
    @Published var navigateToLogin = false

    private let vm: AuthViewModel
    private var stateTask: Task<Void, Never>?
    private var effectTask: Task<Void, Never>?

    init() {
        vm = KoinHelperKt.getAuthViewModel()
        state = vm.state.value
        startCollecting()
    }

    private func startCollecting() {
        stateTask = Task {
            for await newState in vm.state { self.state = newState }
        }
        effectTask = Task {
            for await effect in vm.effects {
                switch effect {
                case is AuthEffectNavigateToHome:  self.navigateToHome  = true
                case is AuthEffectNavigateToLogin: self.navigateToLogin = true
                default: break
                }
            }
        }
    }

    func login(username: String, password: String) {
        vm.handleIntent(intent: AuthIntentLogin(username: username, password: password))
    }

    func register(username: String, password: String) {
        vm.handleIntent(intent: AuthIntentRegister(username: username, password: password))
    }

    func logout() {
        vm.handleIntent(intent: AuthIntentLogout.shared)
    }

    func clearError() {
        vm.handleIntent(intent: AuthIntentClearError.shared)
    }

    deinit {
        stateTask?.cancel()
        effectTask?.cancel()
        vm.onCleared()
    }
}
