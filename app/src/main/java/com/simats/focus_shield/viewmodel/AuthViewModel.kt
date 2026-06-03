package com.simats.focus_shield.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.simats.focus_shield.data.remote.model.LoginRequest
import com.simats.focus_shield.data.remote.model.RegisterRequest
import com.simats.focus_shield.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    // Reactive observed session token for Navigation guards
    val sessionToken: StateFlow<String?> = authRepository.getSessionToken()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _loginState = MutableStateFlow(AuthUiState())
    val loginState: StateFlow<AuthUiState> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow(AuthUiState())
    val registerState: StateFlow<AuthUiState> = _registerState.asStateFlow()

    private val _forgotPasswordState = MutableStateFlow(AuthUiState())
    val forgotPasswordState: StateFlow<AuthUiState> = _forgotPasswordState.asStateFlow()

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || password.isBlank()) {
            _loginState.value = AuthUiState(error = "Please fill in all credentials")
            return
        }
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$".toRegex()
        if (!cleanEmail.matches(emailRegex)) {
            _loginState.value = AuthUiState(error = "Please enter a valid email address")
            return
        }

        viewModelScope.launch {
            _loginState.value = AuthUiState(isLoading = true)
            val result = authRepository.login(LoginRequest(cleanEmail, password))
            result.onSuccess {
                _loginState.value = AuthUiState(isSuccess = true)
                onSuccess()
            }
            result.onFailure { exception ->
                _loginState.value = AuthUiState(error = exception.message ?: "Authentication failed")
            }
        }
    }

    fun register(name: String, email: String, password: String, onSuccess: () -> Unit) {
        val cleanEmail = email.trim().lowercase()
        if (name.isBlank() || cleanEmail.isBlank() || password.isBlank()) {
            _registerState.value = AuthUiState(error = "All fields are strictly required")
            return
        }
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$".toRegex()
        if (!cleanEmail.matches(emailRegex)) {
            _registerState.value = AuthUiState(error = "Please enter a valid email address")
            return
        }
        if (password.length < 6) {
            _registerState.value = AuthUiState(error = "Password must be at least 6 characters")
            return
        }

        viewModelScope.launch {
            _registerState.value = AuthUiState(isLoading = true)
            val result = authRepository.register(RegisterRequest(name, cleanEmail, password))
            result.onSuccess {
                _registerState.value = AuthUiState(isSuccess = true)
                onSuccess()
            }
            result.onFailure { exception ->
                _registerState.value = AuthUiState(error = exception.message ?: "Registration failed")
            }
        }
    }

    fun forgotPassword(email: String, onSuccess: () -> Unit) {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank()) {
            _forgotPasswordState.value = AuthUiState(error = "Please provide email address")
            return
        }
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$".toRegex()
        if (!cleanEmail.matches(emailRegex)) {
            _forgotPasswordState.value = AuthUiState(error = "Please enter a valid email address")
            return
        }

        viewModelScope.launch {
            _forgotPasswordState.value = AuthUiState(isLoading = true)
            val result = authRepository.forgotPassword(cleanEmail)
            result.onSuccess {
                _forgotPasswordState.value = AuthUiState(isSuccess = true)
                onSuccess()
            }
            result.onFailure { exception ->
                _forgotPasswordState.value = AuthUiState(error = exception.message ?: "Password reset failed")
            }
        }
    }

    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onSuccess()
        }
    }

    fun clearErrors() {
        _loginState.value = _loginState.value.copy(error = null)
        _registerState.value = _registerState.value.copy(error = null)
        _forgotPasswordState.value = _forgotPasswordState.value.copy(error = null)
    }
}
