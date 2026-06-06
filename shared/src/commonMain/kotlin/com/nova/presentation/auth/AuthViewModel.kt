package com.nova.presentation.auth

import com.nova.data.repository.AuthRepository
import com.nova.domain.model.User
import com.nova.mvi.BaseViewModel
import com.nova.mvi.MVIEffect
import com.nova.mvi.MVIIntent
import com.nova.mvi.MVIState

data class AuthState(
    val currentUser: User? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isAuthenticated: Boolean = false
) : MVIState {
    companion object { fun initial() = AuthState() }
}

sealed interface AuthIntent : MVIIntent {
    data class Login(val username: String, val password: String) : AuthIntent
    data class Register(val username: String, val password: String) : AuthIntent
    data object Logout : AuthIntent
    data object ClearError : AuthIntent
}

sealed interface AuthEffect : MVIEffect {
    data object NavigateToHome : AuthEffect
    data object NavigateToLogin : AuthEffect
    data class ShowError(val message: String) : AuthEffect
}

class AuthViewModel(
    private val repository: AuthRepository
) : BaseViewModel<AuthIntent, AuthState, AuthEffect>(AuthState.initial()) {

    override fun handleIntent(intent: AuthIntent) {
        when (intent) {
            is AuthIntent.Login      -> login(intent.username, intent.password)
            is AuthIntent.Register   -> register(intent.username, intent.password)
            is AuthIntent.Logout     -> logout()
            is AuthIntent.ClearError -> updateState { copy(error = null) }
        }
    }

    private fun login(username: String, password: String) = launch {
        if (username.isBlank() || password.isBlank()) {
            updateState { copy(error = "Please fill all fields") }
            return@launch
        }
        updateState { copy(isLoading = true, error = null) }
        repository.login(username, password)
            .onSuccess { user ->
                updateState { copy(currentUser = user, isAuthenticated = true, isLoading = false) }
                emitEffect(AuthEffect.NavigateToHome)
            }
            .onFailure { e ->
                updateState { copy(isLoading = false, error = e.message) }
                emitEffect(AuthEffect.ShowError(e.message ?: "Login failed"))
            }
    }

    private fun register(username: String, password: String) = launch {
        if (username.isBlank() || password.length < 6) {
            updateState { copy(error = "Username required, password min 6 chars") }
            return@launch
        }
        updateState { copy(isLoading = true, error = null) }
        repository.register(username, password)
            .onSuccess { user ->
                updateState { copy(currentUser = user, isAuthenticated = true, isLoading = false) }
                emitEffect(AuthEffect.NavigateToHome)
            }
            .onFailure { e ->
                updateState { copy(isLoading = false, error = e.message) }
            }
    }

    private fun logout() = launch {
        updateState { AuthState.initial() }
        emitEffect(AuthEffect.NavigateToLogin)
    }
}
