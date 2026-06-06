import Foundation
import shared

@MainActor
final class MarsObservableViewModel: ObservableObject {
    @Published private(set) var state: MarsState

    private let vm: MarsViewModel
    private var collectTask: Task<Void, Never>?

    init() {
        vm = KoinHelperKt.getMarsViewModel()
        state = vm.state.value
        collectTask = Task {
            for await newState in vm.state { self.state = newState }
        }
    }

    func handleIntent(_ intent: MarsIntent) { vm.handleIntent(intent: intent) }
    deinit { collectTask?.cancel(); vm.onCleared() }
}
