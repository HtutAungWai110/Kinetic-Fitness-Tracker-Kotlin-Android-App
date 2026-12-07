package com.example.fitnessapp.ui.auth.password

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.repository.AuthRepository
import com.example.fitnessapp.domain.usecase.ForgotPasswordUseCase
import com.example.fitnessapp.domain.usecase.ResetPasswordUseCase
import com.example.fitnessapp.domain.usecase.VerifyResetCodeUseCase
import com.example.fitnessapp.domain.validation.AuthValidator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class ForgotPasswordViewModel(
    initialEmail: String?,
    private val authRepository: AuthRepository,
    private val forgotPasswordUseCase: ForgotPasswordUseCase,
    private val verifyResetCodeUseCase: VerifyResetCodeUseCase,
    private val resetPasswordUseCase: ResetPasswordUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ForgotPasswordUiState(
            email = initialEmail?.trim().orEmpty(),
            emailLocked = !initialEmail.isNullOrBlank(),
        )
    )
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        if (initialEmail.isNullOrBlank()) {
            viewModelScope.launch {
                val user = authRepository.observeCurrentUser().first()
                val email = user?.email?.takeIf { it.isNotBlank() }
                if (email != null) {
                    _uiState.update { state ->
                        if (state.email.isBlank()) state.copy(email = email, emailLocked = true) else state
                    }
                }
            }
        }
    }

    fun onEvent(event: ForgotPasswordEvent) {
        when (event) {
            is ForgotPasswordEvent.EmailChanged -> _uiState.update { it.copy(email = event.value, failure = null, message = null) }
            ForgotPasswordEvent.UseDifferentEmail -> _uiState.update { it.copy(emailLocked = false, failure = null, message = null) }
            is ForgotPasswordEvent.CodeChanged -> _uiState.update { it.copy(code = event.value.filter { c -> c.isDigit() }.take(8), failure = null) }
            is ForgotPasswordEvent.NewPasswordChanged -> _uiState.update { it.copy(newPassword = event.value, failure = null) }
            is ForgotPasswordEvent.ConfirmPasswordChanged -> _uiState.update { it.copy(confirmPassword = event.value, failure = null) }
            ForgotPasswordEvent.ToggleNew -> _uiState.update { it.copy(newVisible = !it.newVisible) }
            ForgotPasswordEvent.ToggleConfirm -> _uiState.update { it.copy(confirmVisible = !it.confirmVisible) }
            ForgotPasswordEvent.SendCode -> sendCode()
            ForgotPasswordEvent.ResendCode -> sendCode(resend = true)
            ForgotPasswordEvent.VerifyCode -> verifyCode()
            ForgotPasswordEvent.SubmitReset -> submitReset()
            ForgotPasswordEvent.Dismiss -> _uiState.update { it.copy(failure = null) }
        }
    }

    private fun sendCode(resend: Boolean = false) {
        val s = _uiState.value
        if (s.isSubmitting) return
        if (resend && s.resendSecondsLeft > 0) return
        val emailError = AuthValidator.validateEmail(s.email)
        if (emailError != null) {
            _uiState.update { it.copy(failure = AuthFailure.InvalidInput(mapOf(com.example.fitnessapp.domain.model.AuthField.Email to emailError))) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, failure = null, message = null) }
            when (val outcome = forgotPasswordUseCase(s.email)) {
                is Outcome.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            step = ForgotPasswordStep.CODE,
                            message = outcome.value,
                            code = "",
                        )
                    }
                    startResendTimer()
                }
                is Outcome.Failure -> _uiState.update { it.copy(isSubmitting = false, failure = outcome.failure) }
            }
        }
    }

    private fun verifyCode() {
        val s = _uiState.value
        if (s.isSubmitting) return
        val code = s.code.trim()
        if (code.length != 8 || !code.all { it.isDigit() }) {
            _uiState.update { it.copy(failure = AuthFailure.Unexpected("Enter the 8-digit code from your email.")) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, failure = null) }
            when (val outcome = verifyResetCodeUseCase(s.email, code)) {
                is Outcome.Success -> _uiState.update {
                    it.copy(isSubmitting = false, step = ForgotPasswordStep.RESET, failure = null, message = null)
                }
                is Outcome.Failure -> _uiState.update { it.copy(isSubmitting = false, failure = outcome.failure) }
            }
        }
    }

    private fun submitReset() {
        val s = _uiState.value
        if (s.isSubmitting) return
        val passwordError = AuthValidator.validateNewPassword(s.newPassword)
        val confirmError = AuthValidator.validatePasswordConfirmation(s.newPassword, s.confirmPassword)
        when {
            passwordError != null -> {
                _uiState.update { it.copy(failure = AuthFailure.Unexpected(passwordMessage(passwordError))) }
                return
            }
            confirmError != null -> {
                _uiState.update { it.copy(failure = AuthFailure.Unexpected(confirmMessage(confirmError))) }
                return
            }
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, failure = null, message = null) }
            when (val outcome = resetPasswordUseCase(s.email, s.code, s.newPassword, s.confirmPassword)) {
                is Outcome.Success -> {
                    timerJob?.cancel()
                    _uiState.update { it.copy(isSubmitting = false, step = ForgotPasswordStep.DONE, message = outcome.value) }
                }
                is Outcome.Failure -> _uiState.update { it.copy(isSubmitting = false, failure = outcome.failure) }
            }
        }
    }

    private fun startResendTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            for (remaining in 120 downTo 1) {
                _uiState.update { it.copy(resendSecondsLeft = remaining) }
                delay(1000)
            }
            _uiState.update { it.copy(resendSecondsLeft = 0) }
        }
    }

    private fun passwordMessage(error: com.example.fitnessapp.domain.model.FieldError): String = when (error) {
        com.example.fitnessapp.domain.model.FieldError.Required -> "Enter a new password."
        com.example.fitnessapp.domain.model.FieldError.PasswordTooShort -> "Password must be at least 8 characters."
        com.example.fitnessapp.domain.model.FieldError.PasswordNeedsMixedCase -> "Use at least one uppercase and one lowercase letter."
        com.example.fitnessapp.domain.model.FieldError.PasswordNeedsNumber -> "Include at least one number."
        else -> "Check your new password."
    }

    private fun confirmMessage(error: com.example.fitnessapp.domain.model.FieldError): String = when (error) {
        com.example.fitnessapp.domain.model.FieldError.Required -> "Confirm your new password."
        com.example.fitnessapp.domain.model.FieldError.PasswordsDoNotMatch -> "Passwords don't match."
        else -> "Check your password confirmation."
    }

    companion object {
        fun factory(
            initialEmail: String?,
            authRepository: AuthRepository,
            forgotPasswordUseCase: ForgotPasswordUseCase,
            verifyResetCodeUseCase: VerifyResetCodeUseCase,
            resetPasswordUseCase: ResetPasswordUseCase,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ForgotPasswordViewModel(initialEmail, authRepository, forgotPasswordUseCase, verifyResetCodeUseCase, resetPasswordUseCase) as T
        }
    }
}
