import SwiftUI
import shared

struct MarsView: View {
    @StateObject private var vm = MarsObservableViewModel()

    private let cameras: [(key: String, label: String)] = [
        ("all", "All"), ("navcam", "NavCam"), ("mastcam", "Mastcam-Z"),
        ("hazcam", "Hazcam"), ("supercam", "SuperCam")
    ]

    var body: some View {
        VStack(spacing: 0) {
            // Camera picker (Perseverance)
            Picker("Camera", selection: Binding(
                get: { vm.state.selectedCamera },
                set: { vm.handleIntent(MarsIntentSelectCamera(camera: $0)) }
            )) {
                ForEach(cameras, id: \.key) { cam in
                    Text(cam.label).tag(cam.key)
                }
            }
            .pickerStyle(.segmented)
            .padding(.horizontal, 16)
            .padding(.vertical, 8)

            // Grid
            if vm.state.isLoading && vm.state.photos.isEmpty {
                NovaLoadingView()
            } else if let err = vm.state.error {
                NovaErrorView(message: err) {
                    vm.handleIntent(MarsIntentLoadPhotos.shared)
                }
            } else {
                ScrollView {
                    LazyVGrid(
                        columns: [GridItem(.flexible(), spacing: 2), GridItem(.flexible(), spacing: 2)],
                        spacing: 2
                    ) {
                        ForEach(vm.state.photos, id: \.id) { photo in
                            MarsPhotoCell(photo: photo)
                        }
                    }
                }
            }
        }
        .background(Color.adaptiveBackground)
        .onAppear { NovaAnalytics.logScreen(NovaAnalytics.launchMars) }
    }
}

private struct MarsPhotoCell: View {
    let photo: MarsPhoto

    var body: some View {
        ZStack(alignment: .bottom) {
            NovaAsyncImage(url: photo.imgSrc)
                .frame(height: 180)
                .clipped()

            LinearGradient(colors: [.clear, .black.opacity(0.7)], startPoint: .center, endPoint: .bottom)

            VStack(alignment: .leading, spacing: 2) {
                Text(photo.cameraName)
                    .font(.novaLabel)
                    .foregroundColor(.white)
                Text("Sol \(photo.sol)")
                    .font(.novaLabel)
                    .foregroundColor(.white.opacity(0.7))
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .padding(8)
        }
    }
}
