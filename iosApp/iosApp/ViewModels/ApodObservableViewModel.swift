import Foundation
import shared  // KMM shared framework

@MainActor
final class ApodObservableViewModel: ObservableObject {
    @Published private(set) var state: ApodState

    private let vm: ApodViewModel
    private var collectTask: Task<Void, Never>?

    init() {
        vm = KoinHelperKt.getApodViewModel()
        state = vm.state.value
        startCollecting()
    }

    private func startCollecting() {
        collectTask = Task {
            // SKIE makes StateFlow an AsyncSequence
            for await newState in vm.state {
                self.state = newState
            }
        }
    }

    func handleIntent(_ intent: ApodIntent) {
        vm.handleIntent(intent: intent)
    }

    deinit { collectTask?.cancel(); vm.onCleared() }
}
