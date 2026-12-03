package com.example.fitnessapp.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.repository.AuthRepository
import com.example.fitnessapp.domain.usecase.UpdateProfileUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class ProfileSetupViewModel(
    private val updateProfileUseCase: UpdateProfileUseCase,
    authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileSetupUiState())
    val uiState: StateFlow<ProfileSetupUiState> = _uiState.asStateFlow()

    private val _effects = Channel<ProfileSetupEffect>(Channel.BUFFERED)
    val effects: Flow<ProfileSetupEffect> = _effects.receiveAsFlow()

    init {
        // A partial profile (for example one that only has a weight) still needs
        // onboarding, so pre-fill whatever the server already knows.
        viewModelScope.launch {
            val profile = authRepository.observeCurrentUser().first()?.profile ?: return@launch
            _uiState.update {
                it.copy(
                    dateOfBirth = profile.dateOfBirth.orEmpty(),
                    height = profile.height?.toInputNumber().orEmpty(),
                    heightUnit = profile.heightUnit ?: it.heightUnit,
                    weight = profile.weight?.toInputNumber().orEmpty(),
                )
            }
        }
    }

    fun onEvent(event: ProfileSetupEvent) {
        when (event) {
            is ProfileSetupEvent.DateOfBirthChanged -> updateField {
                copy(dateOfBirth = event.value)
            }

            is ProfileSetupEvent.HeightChanged -> updateField { copy(height = event.value) }
            is ProfileSetupEvent.WeightChanged -> updateField { copy(weight = event.value) }
            is ProfileSetupEvent.HeightUnitChanged -> updateField {
                copy(heightUnit = event.unit)
            }

            ProfileSetupEvent.Submit -> submit()
        }
    }

    private fun updateField(reducer: ProfileSetupUiState.() -> ProfileSetupUiState) {
        _uiState.update { state -> state.reducer().copy(failure = null) }
    }

    private fun submit() {
        val snapshot = _uiState.value
        if (snapshot.isSubmitting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, failure = null) }
            when (
                val outcome = updateProfileUseCase(
                    dateOfBirth = snapshot.dateOfBirth,
                    height = snapshot.height,
                    heightUnit = snapshot.heightUnit,
                    weight = snapshot.weight,
                )
            ) {
                is Outcome.Success -> {
                    _uiState.update { it.copy(isSubmitting = false) }
                    _effects.send(ProfileSetupEffect.NavigateToHome)
                }

                is Outcome.Failure -> _uiState.update {
                    it.copy(isSubmitting = false, failure = outcome.failure)
                }
            }
        }
    }

    /** Shows `72.0` as `72` so the field reads like something a person typed. */
    private fun Double.toInputNumber(): String =
        if (this == toLong().toDouble()) toLong().toString() else toString()

    companion object {
        fun factory(
            updateProfileUseCase: UpdateProfileUseCase,
            authRepository: AuthRepository,
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    ProfileSetupViewModel(updateProfileUseCase, authRepository) as T
            }
    }
}
