package com.example.fitnessapp.ui.auth.register

import com.example.fitnessapp.domain.model.AuthFailure

internal data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val passwordVisible: Boolean = false,
    val confirmPasswordVisible: Boolean = false,
    val isSubmitting: Boolean = false,
    /** Non-field failure shown in the banner. */
    val failure: AuthFailure? = null,
    /**
     * Set on a successful registration. The backend does not issue a token until
     * the email is verified, so the screen stays here and shows this message.
     */
    val successMessage: String? = null,
)

internal sealed interface RegisterEvent {
    data class NameChanged(val value: String) : RegisterEvent
    data class EmailChanged(val value: String) : RegisterEvent
    data class PasswordChanged(val value: String) : RegisterEvent
    data class ConfirmPasswordChanged(val value: String) : RegisterEvent
    data object TogglePasswordVisibility : RegisterEvent
    data object ToggleConfirmPasswordVisibility : RegisterEvent
    data object Submit : RegisterEvent
    data object GoogleSignInClicked : RegisterEvent
    data class GoogleIdTokenReceived(val idToken: String) : RegisterEvent
    data class GoogleSignInFailed(val message: String?) : RegisterEvent
    data object GoogleSignInCancelled : RegisterEvent
    data object DismissBanner : RegisterEvent
}

internal sealed interface RegisterEffect {
    data object LaunchGoogleSignIn : RegisterEffect
    data object NavigateToHome : RegisterEffect
    data object NavigateToProfileSetup : RegisterEffect
}
