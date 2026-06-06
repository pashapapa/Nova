package com.nova.presentation.mars

import com.nova.data.repository.MarsRepository
import com.nova.domain.model.MarsPhoto
import com.nova.mvi.BaseViewModel
import com.nova.mvi.MVIEffect
import com.nova.mvi.MVIIntent
import com.nova.mvi.MVIState

data class MarsState(
    val photos: List<MarsPhoto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedCamera: String = "all",
    val currentPage: Int = 0
) : MVIState {
    companion object { fun initial() = MarsState(isLoading = true) }
}

sealed interface MarsIntent : MVIIntent {
    data object LoadPhotos : MarsIntent
    data class SelectCamera(val camera: String) : MarsIntent
    data object LoadNextPage : MarsIntent
}

sealed interface MarsEffect : MVIEffect {
    data class ShowError(val message: String) : MarsEffect
}

class MarsViewModel(
    private val repository: MarsRepository
) : BaseViewModel<MarsIntent, MarsState, MarsEffect>(MarsState.initial()) {

    init {
        loadPhotos()
    }

    override fun handleIntent(intent: MarsIntent) {
        when (intent) {
            is MarsIntent.LoadPhotos    -> loadPhotos()
            is MarsIntent.SelectCamera  -> updateState { copy(selectedCamera = intent.camera, photos = emptyList(), currentPage = 0) }.also { loadPhotos() }
            is MarsIntent.LoadNextPage  -> loadNextPage()
        }
    }

    private fun loadPhotos() = launch {
        val s = state.value
        updateState { copy(isLoading = true, error = null) }
        repository.getPhotos(s.selectedCamera,s.currentPage)
            .onSuccess { photos -> updateState { copy(photos = photos, isLoading = false) } }
            .onFailure { e ->
                updateState { copy(isLoading = false, error = e.message) }
                emitEffect(MarsEffect.ShowError(e.message ?: "Unknown error"))
            }
    }

    private fun loadNextPage() = launch {
        val s = state.value
        val nextPage = s.currentPage + 1
        updateState { copy(isLoading = true, currentPage = nextPage) }
        repository.getPhotos(s.selectedCamera,nextPage)
            .onSuccess { photos -> updateState { copy(photos = s.photos + photos, isLoading = false) } }
            .onFailure { e -> updateState { copy(isLoading = false, error = e.message) } }
    }
}
