package com.example.fitnessapp.ui.auth.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.usecase.RestoreSessionUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

internal class SplashViewModel(
    private val restoreSessionUseCase: RestoreSessionUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<SplashUiState>(SplashUiState.Loading)
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    private val _effects = Channel<SplashEffect>(Channel.BUFFERED)
    val effects: Flow<SplashEffect> = _effects.receiveAsFlow()

    init {
        restoreSession()
    }

    fun retry() {
        if (_uiState.value is SplashUiState.Loading) return
        restoreSession()
    }

    private fun restoreSession() {
        viewModelScope.launch {
            _uiState.value = SplashUiState.Loading
            when (val outcome = restoreSessionUseCase()) {
                is Outcome.Success -> {
                    val effect = if (outcome.value.profile?.isComplete == true) {
                        SplashEffect.NavigateToHome
                    } else {
                        SplashEffect.NavigateToProfileSetup
                    }
                    _effects.send(effect)
                }
                is Outcome.Failure -> when (outcome.failure) {
                    AuthFailure.Network -> _uiState.value = SplashUiState.NetworkError
                    else -> _effects.send(SplashEffect.NavigateToLogin)
                }
            }
        }
    }

    companion object {
        fun factory(restoreSessionUseCase: RestoreSessionUseCase): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    SplashViewModel(restoreSessionUseCase) as T
            }
    }
}
