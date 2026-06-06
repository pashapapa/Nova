package com.nova.presentation.journal

import com.nova.data.repository.JournalRepository
import com.nova.domain.model.JournalEntry
import com.nova.mvi.BaseViewModel
import com.nova.mvi.MVIEffect
import com.nova.mvi.MVIIntent
import com.nova.mvi.MVIState

data class JournalState(
    val entries: List<JournalEntry> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val showAddDialog: Boolean = false
) : MVIState {
    companion object { fun initial() = JournalState(isLoading = true) }
}

sealed interface JournalIntent : MVIIntent {
    data class Load(val userId: Long) : JournalIntent
    data class AddEntry(
        val userId: Long,
        val title: String,
        val content: String,
        val imageUrl: String? = null
    ) : JournalIntent
    data class DeleteEntry(val entryId: Long, val userId: Long) : JournalIntent
    data object ShowAddDialog : JournalIntent
    data object HideAddDialog : JournalIntent
}

sealed interface JournalEffect : MVIEffect {
    data object EntryAdded : JournalEffect
    data class ShowError(val message: String) : JournalEffect
}

class JournalViewModel(
    private val repository: JournalRepository
) : BaseViewModel<JournalIntent, JournalState, JournalEffect>(JournalState.initial()) {

    override fun handleIntent(intent: JournalIntent) {
        when (intent) {
            is JournalIntent.Load        -> loadEntries(intent.userId)
            is JournalIntent.AddEntry    -> addEntry(intent.userId, intent.title, intent.content, intent.imageUrl)
            is JournalIntent.DeleteEntry -> deleteEntry(intent.entryId, intent.userId)
            is JournalIntent.ShowAddDialog -> updateState { copy(showAddDialog = true) }
            is JournalIntent.HideAddDialog -> updateState { copy(showAddDialog = false) }
        }
    }

    private fun loadEntries(userId: Long) = launch {
        updateState { copy(isLoading = true, error = null) }
        runCatching { repository.getEntries(userId) }
            .onSuccess { entries -> updateState { copy(entries = entries, isLoading = false) } }
            .onFailure { e -> updateState { copy(isLoading = false, error = e.message) } }
    }

    private fun addEntry(userId: Long, title: String, content: String, imageUrl: String?) = launch {
        repository.addEntry(userId, title, content, imageUrl)
            .onSuccess {
                updateState { copy(showAddDialog = false) }
                emitEffect(JournalEffect.EntryAdded)
                loadEntries(userId)
            }
            .onFailure { e -> emitEffect(JournalEffect.ShowError(e.message ?: "Failed to save")) }
    }

    private fun deleteEntry(entryId: Long, userId: Long) = launch {
        runCatching { repository.deleteEntry(entryId) }
            .onSuccess { loadEntries(userId) }
            .onFailure { e -> emitEffect(JournalEffect.ShowError(e.message ?: "Failed to delete")) }
    }
}
