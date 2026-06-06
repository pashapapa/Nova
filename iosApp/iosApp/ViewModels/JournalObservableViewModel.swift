import Foundation
import shared

@MainActor
final class JournalObservableViewModel: ObservableObject {
    @Published private(set) var state: JournalState

    private let vm: JournalViewModel
    private var collectTask: Task<Void, Never>?

    init() {
        vm = KoinHelperKt.getJournalViewModel()
        state = vm.state.value
        collectTask = Task {
            for await newState in vm.state { self.state = newState }
        }
    }

    func load(userId: Int64) {
        vm.handleIntent(intent: JournalIntentLoad(userId: userId))
    }

    func addEntry(userId: Int64, title: String, content: String, imageUrl: String? = nil) {
        vm.handleIntent(intent: JournalIntentAddEntry(
            userId: userId, title: title, content: content, imageUrl: imageUrl
        ))
    }

    func deleteEntry(entryId: Int64, userId: Int64) {
        vm.handleIntent(intent: JournalIntentDeleteEntry(entryId: entryId, userId: userId))
    }

    func showAddDialog()  { vm.handleIntent(intent: JournalIntentShowAddDialog.shared) }
    func hideAddDialog()  { vm.handleIntent(intent: JournalIntentHideAddDialog.shared) }

    deinit { collectTask?.cancel(); vm.onCleared() }
}
