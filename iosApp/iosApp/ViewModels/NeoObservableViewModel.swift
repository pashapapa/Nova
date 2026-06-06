import Foundation
import shared

@MainActor
final class NeoObservableViewModel: ObservableObject {
    @Published private(set) var state: NeoState

    private let vm: NeoViewModel
    private var collectTask: Task<Void, Never>?

    init() {
        vm = KoinHelperKt.getNeoViewModel()
        state = vm.state.value
        collectTask = Task {
            for await newState in vm.state { self.state = newState }
        }
    }

    func loadCurrentWeek() {
        let now = Date()
        let start = now.isoString()
        let end   = Calendar.current.date(byAdding: .day, value: 7, to: now)!.isoString()
        vm.handleIntent(intent: NeoIntentLoadFeed(startDate: start, endDate: end))
    }

    func toggleHazardous() { vm.handleIntent(intent: NeoIntentToggleHazardousFilter.shared) }
    deinit { collectTask?.cancel(); vm.onCleared() }
}

private extension Date {
    func isoString() -> String {
        let f = DateFormatter()
        f.dateFormat = "yyyy-MM-dd"
        return f.string(from: self)
    }
}
