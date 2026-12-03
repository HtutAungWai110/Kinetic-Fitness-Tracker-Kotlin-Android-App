package com.example.fitnessapp.ui.auth.splash

internal sealed interface SplashUiState {
    data object Loading : SplashUiState
    data object NetworkError : SplashUiState
}

internal sealed interface SplashEffect {
    data object NavigateToHome : SplashEffect
    data object NavigateToProfileSetup : SplashEffect
    data object NavigateToLogin : SplashEffect
}
