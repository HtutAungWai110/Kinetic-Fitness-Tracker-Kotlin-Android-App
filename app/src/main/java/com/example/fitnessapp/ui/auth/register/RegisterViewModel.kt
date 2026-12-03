package com.example.fitnessapp.ui.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.usecase.GoogleLoginUseCase
import com.example.fitnessapp.domain.usecase.RegisterUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class RegisterViewModel(
    private val registerUseCase: RegisterUseCase,
    private val googleLoginUseCase: GoogleLoginUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _effects = Channel<RegisterEffect>(Channel.BUFFERED)
    val effects: Flow<RegisterEffect> = _effects.receiveAsFlow()

    fun onEvent(event: RegisterEvent) {
        when (event) {
            is RegisterEvent.NameChanged -> updateField { copy(name = event.value) }
            is RegisterEvent.EmailChanged -> updateField { copy(email = event.value) }
            is RegisterEvent.PasswordChanged -> updateField { copy(password = event.value) }
            is RegisterEvent.ConfirmPasswordChanged -> updateField {
                copy(confirmPassword = event.value)
            }

            RegisterEvent.TogglePasswordVisibility -> _uiState.update {
                it.copy(passwordVisible = !it.passwordVisible)
            }

            RegisterEvent.ToggleConfirmPasswordVisibility -> _uiState.update {
                it.copy(confirmPasswordVisible = !it.confirmPasswordVisible)
            }

            RegisterEvent.Submit -> submit()
            RegisterEvent.GoogleSignInClicked -> {
                if (_uiState.value.isSubmitting) return
                _uiState.update { it.copy(isSubmitting = true, failure = null, successMessage = null) }
                viewModelScope.launch { _effects.send(RegisterEffect.LaunchGoogleSignIn) }
            }

            is RegisterEvent.GoogleIdTokenReceived -> submitGoogle(event.idToken)
            is RegisterEvent.GoogleSignInFailed -> _uiState.update {
                it.copy(
                    isSubmitting = false,
                    failure = AuthFailure.Unexpected(event.message),
                )
            }

            RegisterEvent.GoogleSignInCancelled -> _uiState.update { it.copy(isSubmitting = false) }
            RegisterEvent.DismissBanner -> _uiState.update { it.copy(failure = null) }
        }
    }

    private fun updateField(reducer: RegisterUiState.() -> RegisterUiState) {
        _uiState.update { state ->
            state.reducer().copy(failure = null, successMessage = null)
        }
    }

    private fun submit() {
        val snapshot = _uiState.value
        if (snapshot.isSubmitting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, failure = null, successMessage = null) }
            when (
                val outcome = registerUseCase(
                    name = snapshot.name,
                    email = snapshot.email,
                    password = snapshot.password,
                    passwordConfirmation = snapshot.confirmPassword,
                )
            ) {
                is Outcome.Success -> _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        password = "",
                        confirmPassword = "",
                        successMessage = outcome.value.message,
                        failure = null,
                    )
                }

                is Outcome.Failure -> _uiState.update {
                    it.copy(isSubmitting = false, failure = outcome.failure)
                }
            }
        }
    }

    private fun submitGoogle(idToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, failure = null, successMessage = null) }
            when (val outcome = googleLoginUseCase(idToken)) {
                is Outcome.Success -> {
                    _uiState.update { it.copy(isSubmitting = false, password = "", confirmPassword = "") }
                    _effects.send(
                        if (outcome.value.user.profile?.isComplete == true) {
                            RegisterEffect.NavigateToHome
                        } else {
                            RegisterEffect.NavigateToProfileSetup
                        },
                    )
                }

                is Outcome.Failure -> _uiState.update {
                    it.copy(isSubmitting = false, failure = outcome.failure)
                }
            }
        }
    }

    companion object {
        fun factory(
            registerUseCase: RegisterUseCase,
            googleLoginUseCase: GoogleLoginUseCase,
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    RegisterViewModel(registerUseCase, googleLoginUseCase) as T
            }
    }
}
