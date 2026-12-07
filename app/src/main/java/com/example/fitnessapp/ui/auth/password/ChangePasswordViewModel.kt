package com.example.fitnessapp.ui.auth.password

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.usecase.ChangePasswordUseCase
import com.example.fitnessapp.domain.validation.AuthValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class ChangePasswordViewModel(
    private val changePasswordUseCase: ChangePasswordUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChangePasswordUiState())
    val uiState: StateFlow<ChangePasswordUiState> = _uiState.asStateFlow()

    fun onEvent(event: ChangePasswordEvent) {
        when (event) {
            is ChangePasswordEvent.CurrentChanged -> _uiState.update { it.copy(currentPassword = event.value, failure = null, successMessage = null) }
            is ChangePasswordEvent.NewChanged -> _uiState.update { it.copy(newPassword = event.value, failure = null, successMessage = null) }
            is ChangePasswordEvent.ConfirmChanged -> _uiState.update { it.copy(confirmPassword = event.value, failure = null, successMessage = null) }
            ChangePasswordEvent.ToggleCurrent -> _uiState.update { it.copy(currentVisible = !it.currentVisible) }
            ChangePasswordEvent.ToggleNew -> _uiState.update { it.copy(newVisible = !it.newVisible) }
            ChangePasswordEvent.ToggleConfirm -> _uiState.update { it.copy(confirmVisible = !it.confirmVisible) }
            ChangePasswordEvent.Dismiss -> _uiState.update { it.copy(failure = null, successMessage = null) }
            ChangePasswordEvent.Submit -> submit()
        }
    }

    private fun submit() {
        val s = _uiState.value
        if (s.isSubmitting) return
        val newError = AuthValidator.validateNewPassword(s.newPassword)
        val confirmError = AuthValidator.validatePasswordConfirmation(s.newPassword, s.confirmPassword)
        when {
            s.currentPassword.isEmpty() -> {
                _uiState.update { it.copy(failure = AuthFailure.Unexpected("Enter your current password.")) }
                return
            }
            newError != null -> {
                _uiState.update { it.copy(failure = AuthFailure.Unexpected(passwordErrorText(newError))) }
                return
            }
            confirmError != null -> {
                _uiState.update { it.copy(failure = AuthFailure.Unexpected(confirmErrorText(confirmError))) }
                return
            }
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, failure = null, successMessage = null) }
            when (val outcome = changePasswordUseCase(s.currentPassword, s.newPassword, s.confirmPassword)) {
                is Outcome.Success -> _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        currentPassword = "",
                        newPassword = "",
                        confirmPassword = "",
                        successMessage = outcome.value,
                    )
                }
                is Outcome.Failure -> _uiState.update { it.copy(isSubmitting = false, failure = outcome.failure) }
            }
        }
    }

    private fun passwordErrorText(error: com.example.fitnessapp.domain.model.FieldError): String = when (error) {
        com.example.fitnessapp.domain.model.FieldError.Required -> "Enter a new password."
        com.example.fitnessapp.domain.model.FieldError.PasswordTooShort -> "Password must be at least 8 characters."
        com.example.fitnessapp.domain.model.FieldError.PasswordNeedsMixedCase -> "Use at least one uppercase and one lowercase letter."
        com.example.fitnessapp.domain.model.FieldError.PasswordNeedsNumber -> "Include at least one number."
        else -> "Check your new password."
    }

    private fun confirmErrorText(error: com.example.fitnessapp.domain.model.FieldError): String = when (error) {
        com.example.fitnessapp.domain.model.FieldError.Required -> "Confirm your new password."
        com.example.fitnessapp.domain.model.FieldError.PasswordsDoNotMatch -> "Passwords don't match."
        else -> "Check your password confirmation."
    }

    companion object {
        fun factory(changePasswordUseCase: ChangePasswordUseCase): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    ChangePasswordViewModel(changePasswordUseCase) as T
            }
    }
}
