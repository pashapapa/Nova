package com.nova.presentation.apod

import com.nova.data.repository.ApodRepository
import com.nova.domain.model.Apod
import com.nova.mvi.BaseViewModel
import com.nova.mvi.MVIEffect
import com.nova.mvi.MVIIntent
import com.nova.mvi.MVIState

data class ApodState(
    val apod: Apod? = null,
    val history: List<Apod> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedDate: String? = null
) : MVIState {
    companion object { fun initial() = ApodState(isLoading = true) }
}

sealed interface ApodIntent : MVIIntent {
    data object LoadToday : ApodIntent
    data class LoadByDate(val date: String) : ApodIntent
    data class LoadHistory(val startDate: String, val endDate: String) : ApodIntent
    data object Retry : ApodIntent
}

sealed interface ApodEffect : MVIEffect {
    data class ShowError(val message: String) : ApodEffect
}

class ApodViewModel(
    private val repository: ApodRepository
) : BaseViewModel<ApodIntent, ApodState, ApodEffect>(ApodState.initial()) {

    init {
        handleIntent(ApodIntent.LoadToday)
    }

    override fun handleIntent(intent: ApodIntent) {
        when (intent) {
            is ApodIntent.LoadToday    -> loadToday()
            is ApodIntent.LoadByDate   -> loadByDate(intent.date)
            is ApodIntent.LoadHistory  -> loadHistory(intent.startDate, intent.endDate)
            is ApodIntent.Retry        -> loadToday()
        }
    }

    private fun loadToday() = launch {
        updateState { copy(isLoading = true, error = null) }
        repository.getTodayApod()
            .onSuccess { apod -> updateState { copy(apod = apod, isLoading = false) } }
            .onFailure { e ->
                updateState { copy(isLoading = false, error = e.message) }
                emitEffect(ApodEffect.ShowError(e.message ?: "Unknown error"))
            }
    }

    private fun loadByDate(date: String) = launch {
        updateState { copy(isLoading = true, error = null, selectedDate = date) }
        repository.getApodByDate(date)
            .onSuccess { apod -> updateState { copy(apod = apod, isLoading = false) } }
            .onFailure { e -> updateState { copy(isLoading = false, error = e.message) } }
    }

    private fun loadHistory(startDate: String, endDate: String) = launch {
        updateState { copy(isLoading = true, error = null) }
        repository.getApodHistory(startDate, endDate)
            .onSuccess { list -> updateState { copy(history = list, isLoading = false) } }
            .onFailure { e -> updateState { copy(isLoading = false, error = e.message) } }
    }
}
