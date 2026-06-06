import SwiftUI
import shared

struct JournalView: View {
    let userId: Int64
    @StateObject private var vm = JournalObservableViewModel()

    @State private var newTitle = ""
    @State private var newContent = ""

    var body: some View {
        ZStack {
            Color.adaptiveBackground.ignoresSafeArea()

            Group {
                if vm.state.isLoading {
                    NovaLoadingView()
                } else if vm.state.entries.isEmpty {
                    emptyState
                } else {
                    entriesList
                }
            }
        }
        .navigationBarItems(trailing: addButton)
        .sheet(isPresented: Binding(
            get: { vm.state.showAddDialog },
            set: { if !$0 { vm.hideAddDialog() } }
        )) {
            addSheet
        }
        .onAppear {
            NovaAnalytics.logScreen(NovaAnalytics.launchJournal)
            vm.load(userId: userId)
        }
    }

    // MARK: - Subviews
    private var addButton: some View {
        Button { vm.showAddDialog() } label: {
            Image(systemName: "plus.circle.fill")
                .foregroundColor(.nebulaPurple)
                .font(.title2)
        }
    }

    private var emptyState: some View {
        VStack(spacing: 16) {
            Image(systemName: "book.closed")
                .font(.system(size: 48))
                .foregroundColor(.textHint)
            Text("No observations yet.\nTap + to record your first sighting!")
                .multilineTextAlignment(.center)
                .novaBodySmall()
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }

    private var entriesList: some View {
        List {
            ForEach(vm.state.entries, id: \.id) { entry in
                JournalEntryRow(entry: entry)
                    .listRowBackground(Color.adaptiveSurface)
                    .listRowInsets(EdgeInsets(top: 6, leading: 16, bottom: 6, trailing: 16))
                    .swipeActions(edge: .trailing, allowsFullSwipe: true) {
                        Button(role: .destructive) {
                            vm.deleteEntry(entryId: entry.id, userId: userId)
                        } label: {
                            Label("Delete", systemImage: "trash")
                        }
                    }
            }
        }
        .listStyle(.plain)
        .background(Color.adaptiveBackground)
    }

    private var addSheet: some View {
        NavigationStack {
            VStack(spacing: 16) {
                NovaTextField(label: "Title", text: $newTitle)
                NovaTextField(label: "Observation notes…", text: $newContent, isSecure: false)
                Spacer()
                NovaPrimaryButton("Save") {
                    vm.addEntry(userId: userId, title: newTitle, content: newContent)
                    newTitle = ""; newContent = ""
                }
            }
            .padding(24)
            .background(Color.adaptiveBackground)
            .navigationTitle("New Observation")
            .navigationBarItems(leading: Button("Cancel") { vm.hideAddDialog() })
        }
    }
}

private struct JournalEntryRow: View {
    let entry: JournalEntry

    var body: some View {
        NovaCard {
            VStack(alignment: .leading, spacing: 8) {
                Text(entry.title)
                    .font(.novaTitleM)
                    .foregroundColor(.adaptiveOnSurface)
                Text(entry.content)
                    .novaBodySmall()
                    .lineLimit(2)
                HStack {
                    Image(systemName: "calendar")
                        .font(.novaLabel)
                        .foregroundColor(.nebulaPurple)
                    Text(String(entry.date.prefix(10)))
                        .novaLabel()
                }
            }
            .padding(14)
        }
    }
}
