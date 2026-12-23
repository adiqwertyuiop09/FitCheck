package com.example.fitcheck.ui.screens.login

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.fitcheck.data.repository.AuthRepository
import com.example.fitcheck.model.UserRole
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val generalError: String? = null,
    val selectedDebugRole: UserRole = UserRole.OSA_OFFICER,
    val isSubmitting: Boolean = false,
)

sealed interface LoginEvent {
    data object SignedIn : LoginEvent
}

class LoginViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _events = Channel<LoginEvent>(Channel.BUFFERED)
    val events: Flow<LoginEvent> = _events.receiveAsFlow()

    fun onEmailChange(value: String) {
        _uiState.update {
            it.copy(
                email = value,
                emailError = null,
                generalError = null,
            )
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                passwordError = null,
                generalError = null,
            )
        }
    }

    fun onDebugRoleSelect(role: UserRole) {
        val sampleEmail = when (role) {
            UserRole.OSA_ADMIN -> AuthRepository.TEST_ADMIN.email
            UserRole.OSA_OFFICER -> AuthRepository.TEST_OFFICER.email
        }
        _uiState.update {
            it.copy(
                selectedDebugRole = role,
                email = sampleEmail,
                password = if (it.password.isBlank()) "fitcheck123" else it.password,
                emailError = null,
                passwordError = null,
                generalError = null,
            )
        }
    }

    fun onQuickDebugSignIn() {
        val role = _uiState.value.selectedDebugRole
        authRepository.signInAsTestRole(role)
        viewModelScope.launch {
            _events.send(LoginEvent.SignedIn)
        }
    }

    fun onSignInClick() {
        val current = _uiState.value
        val trimmedEmail = current.email.trim()
        val emailError = when {
            trimmedEmail.isBlank() -> "Email is required."
            !trimmedEmail.contains("@") || !trimmedEmail.contains(".") ->
                "Enter a valid STI email address."

            else -> null
        }
        val passwordError = when {
            current.password.isBlank() -> "Password is required."
            else -> null
        }

        if (emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(
                    emailError = emailError,
                    passwordError = passwordError,
                    generalError = null,
                )
            }
            return
        }

        _uiState.update { it.copy(isSubmitting = true, generalError = null) }

        val result = authRepository.signIn(
            email = trimmedEmail,
            password = current.password,
        )

        if (result.isSuccess) {
            _uiState.update { it.copy(isSubmitting = false) }
            viewModelScope.launch {
                _events.send(LoginEvent.SignedIn)
            }
        } else {
            val error = result.exceptionOrNull()
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    generalError = error?.message ?: "Unable to sign in. Please try again.",
                )
            }
        }
    }

    companion object {
        fun factory(authRepository: AuthRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                LoginViewModel(authRepository = authRepository)
            }
        }
    }
}
