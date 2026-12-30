package com.example.linkguard.presentation.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.linkguard.domain.repository.AuthRepository
import com.example.linkguard.domain.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val recoveryCodePreview: String? = null,
    val recoveryStep: Int = 1 // 1=email, 2=verify code & new password, 3=done
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun register(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String,
        acceptedTerms: Boolean,
        onSuccess: () -> Unit
    ) {
        if (!acceptedTerms) {
            _uiState.update { it.copy(errorMessage = "Please accept the privacy policy and terms.") }
            return
        }
        if (password != confirmPassword) {
            _uiState.update { it.copy(errorMessage = "Passwords do not match.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.register(fullName, email, password)
            result.onSuccess {
                preferencesRepository.setOnboardingComplete(true)
                _uiState.update { it.copy(isLoading = false, errorMessage = null) }
                onSuccess()
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Registration failed.") }
            }
        }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.login(email, password)
            result.onSuccess {
                preferencesRepository.setOnboardingComplete(true)
                _uiState.update { it.copy(isLoading = false, errorMessage = null) }
                onSuccess()
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Sign in failed.") }
            }
        }
    }

    fun continueAsGuest(onSuccess: () -> Unit) {
        viewModelScope.launch {
            preferencesRepository.setOnboardingComplete(true)
            preferencesRepository.setActiveUser("guest@linkguard.local", "Guest Defender")
            onSuccess()
        }
    }

    fun requestRecoveryCode(email: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.requestPasswordRecovery(email)
            result.onSuccess { code ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        recoveryStep = 2,
                        recoveryCodePreview = code,
                        successMessage = "Verification code generated locally for demo: $code"
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Failed to send code.") }
            }
        }
    }

    fun verifyAndResetPassword(email: String, code: String, newPassword: String) {
        val expected = _uiState.value.recoveryCodePreview
        if (expected != null && code.trim() != expected) {
            _uiState.update { it.copy(errorMessage = "Invalid verification code. Please check the 6-digit code.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.resetPassword(email, newPassword)
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        recoveryStep = 3,
                        successMessage = "Password reset successfully. You can sign in now."
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Reset failed.") }
            }
        }
    }

    fun resetRecoveryFlow() {
        _uiState.value = AuthUiState()
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
