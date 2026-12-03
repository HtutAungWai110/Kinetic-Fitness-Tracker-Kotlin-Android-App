package com.example.fitnessapp.ui.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.usecase.GoogleLoginUseCase
import com.example.fitnessapp.domain.usecase.LoginUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class LoginViewModel(
    private val loginUseCase: LoginUseCase,
    private val googleLoginUseCase: GoogleLoginUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _effects = Channel<LoginEffect>(Channel.BUFFERED)
    val effects: Flow<LoginEffect> = _effects.receiveAsFlow()

    fun onEvent(event: LoginEvent) {
        when (event) {
            is LoginEvent.EmailChanged -> updateField { copy(email = event.value) }
            is LoginEvent.PasswordChanged -> updateField { copy(password = event.value) }
            LoginEvent.TogglePasswordVisibility -> _uiState.update {
                it.copy(passwordVisible = !it.passwordVisible)
            }

            LoginEvent.Submit -> submit()
            LoginEvent.GoogleSignInClicked -> {
                if (_uiState.value.isSubmitting) return
                _uiState.update { it.copy(isSubmitting = true, failure = null) }
                viewModelScope.launch { _effects.send(LoginEffect.LaunchGoogleSignIn) }
            }

            is LoginEvent.GoogleIdTokenReceived -> submitGoogle(event.idToken)
            is LoginEvent.GoogleSignInFailed -> _uiState.update {
                it.copy(
                    isSubmitting = false,
                    failure = AuthFailure.Unexpected(event.message),
                )
            }

            LoginEvent.GoogleSignInCancelled -> _uiState.update { it.copy(isSubmitting = false) }
            LoginEvent.DismissBanner -> _uiState.update { it.copy(failure = null) }
        }
    }

    private fun updateField(reducer: LoginUiState.() -> LoginUiState) {
        _uiState.update { state ->
            state.reducer().copy(failure = null)
        }
    }

    private fun submit() {
        val snapshot = _uiState.value
        if (snapshot.isSubmitting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, failure = null) }
            when (val outcome = loginUseCase(snapshot.email, snapshot.password)) {
                is Outcome.Success -> {
                    _uiState.update { it.copy(isSubmitting = false, password = "") }
                    _effects.send(
                        if (outcome.value.user.profile?.isComplete == true) {
                            LoginEffect.NavigateToHome
                        } else {
                            LoginEffect.NavigateToProfileSetup
                        },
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
            _uiState.update { it.copy(isSubmitting = true, failure = null) }
            when (val outcome = googleLoginUseCase(idToken)) {
                is Outcome.Success -> {
                    _uiState.update { it.copy(isSubmitting = false, password = "") }
                    _effects.send(
                        if (outcome.value.user.profile?.isComplete == true) {
                            LoginEffect.NavigateToHome
                        } else {
                            LoginEffect.NavigateToProfileSetup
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
            loginUseCase: LoginUseCase,
            googleLoginUseCase: GoogleLoginUseCase,
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    LoginViewModel(loginUseCase, googleLoginUseCase) as T
            }
    }
}
