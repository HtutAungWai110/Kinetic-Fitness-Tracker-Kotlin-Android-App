package com.example.fitnessapp.ui.auth.password

import com.example.fitnessapp.domain.model.AuthFailure

internal enum class ForgotPasswordStep { EMAIL, CODE, RESET, DONE }

internal data class ForgotPasswordUiState(
    val step: ForgotPasswordStep = ForgotPasswordStep.EMAIL,
    val email: String = "",
    val emailLocked: Boolean = false,
    val code: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val newVisible: Boolean = false,
    val confirmVisible: Boolean = false,
    val isSubmitting: Boolean = false,
    val failure: AuthFailure? = null,
    val message: String? = null,
    val resendSecondsLeft: Int = 0,
)

internal sealed interface ForgotPasswordEvent {
    data class EmailChanged(val value: String) : ForgotPasswordEvent
    data object UseDifferentEmail : ForgotPasswordEvent
    data class CodeChanged(val value: String) : ForgotPasswordEvent
    data class NewPasswordChanged(val value: String) : ForgotPasswordEvent
    data class ConfirmPasswordChanged(val value: String) : ForgotPasswordEvent
    data object ToggleNew : ForgotPasswordEvent
    data object ToggleConfirm : ForgotPasswordEvent
    data object SendCode : ForgotPasswordEvent
    data object ResendCode : ForgotPasswordEvent
    data object VerifyCode : ForgotPasswordEvent
    data object SubmitReset : ForgotPasswordEvent
    data object Dismiss : ForgotPasswordEvent
}
