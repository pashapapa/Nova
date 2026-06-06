package com.nova.presentation.neo

import com.nova.data.repository.NeoRepository
import com.nova.domain.model.NearEarthObject
import com.nova.mvi.BaseViewModel
import com.nova.mvi.MVIEffect
import com.nova.mvi.MVIIntent
import com.nova.mvi.MVIState

data class NeoState(
    val objects: List<NearEarthObject> = emptyList(),
    val hazardousOnly: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
) : MVIState {
    val filtered get() = if (hazardousOnly) objects.filter { it.isPotentiallyHazardous } else objects
    companion object { fun initial() = NeoState(isLoading = true) }
}

sealed interface NeoIntent : MVIIntent {
    data class LoadFeed(val startDate: String, val endDate: String) : NeoIntent
    data object ToggleHazardousFilter : NeoIntent
}

sealed interface NeoEffect : MVIEffect {
    data class ShowError(val message: String) : NeoEffect
}

class NeoViewModel(
    private val repository: NeoRepository
) : BaseViewModel<NeoIntent, NeoState, NeoEffect>(NeoState.initial()) {

    override fun handleIntent(intent: NeoIntent) {
        when (intent) {
            is NeoIntent.LoadFeed             -> loadFeed(intent.startDate, intent.endDate)
            is NeoIntent.ToggleHazardousFilter -> updateState { copy(hazardousOnly = !hazardousOnly) }
        }
    }

    private fun loadFeed(startDate: String, endDate: String) = launch {
        updateState { copy(isLoading = true, error = null) }
        repository.getWeeklyFeed(startDate, endDate)
            .onSuccess { list -> updateState { copy(objects = list, isLoading = false) } }
            .onFailure { e ->
                updateState { copy(isLoading = false, error = e.message) }
                emitEffect(NeoEffect.ShowError(e.message ?: "Unknown error"))
            }
    }
}
