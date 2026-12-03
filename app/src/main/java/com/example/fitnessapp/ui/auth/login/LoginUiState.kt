package com.example.fitnessapp.ui.auth.login

import com.example.fitnessapp.domain.model.AuthFailure

internal data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val isSubmitting: Boolean = false,
    /** Non-field failure shown in the banner (network, 403, unexpected). */
    val failure: AuthFailure? = null,
)

internal sealed interface LoginEvent {
    data class EmailChanged(val value: String) : LoginEvent
    data class PasswordChanged(val value: String) : LoginEvent
    data object TogglePasswordVisibility : LoginEvent
    data object Submit : LoginEvent
    data object GoogleSignInClicked : LoginEvent
    data class GoogleIdTokenReceived(val idToken: String) : LoginEvent
    data class GoogleSignInFailed(val message: String?) : LoginEvent
    data object GoogleSignInCancelled : LoginEvent
    data object DismissBanner : LoginEvent
}

internal sealed interface LoginEffect {
    data object NavigateToHome : LoginEffect
    data object NavigateToProfileSetup : LoginEffect
    data object LaunchGoogleSignIn : LoginEffect
}
