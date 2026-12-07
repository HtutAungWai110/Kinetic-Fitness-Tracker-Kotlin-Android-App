package com.example.fitnessapp.ui.auth.password

import com.example.fitnessapp.domain.model.AuthFailure

internal data class ChangePasswordUiState(
    val currentPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val currentVisible: Boolean = false,
    val newVisible: Boolean = false,
    val confirmVisible: Boolean = false,
    val isSubmitting: Boolean = false,
    val failure: AuthFailure? = null,
    val successMessage: String? = null,
)

internal sealed interface ChangePasswordEvent {
    data class CurrentChanged(val value: String) : ChangePasswordEvent
    data class NewChanged(val value: String) : ChangePasswordEvent
    data class ConfirmChanged(val value: String) : ChangePasswordEvent
    data object ToggleCurrent : ChangePasswordEvent
    data object ToggleNew : ChangePasswordEvent
    data object ToggleConfirm : ChangePasswordEvent
    data object Submit : ChangePasswordEvent
    data object Dismiss : ChangePasswordEvent
}
