package com.example.fitnessapp.ui.profile

import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.HeightUnit

internal data class ProfileSetupUiState(
    val dateOfBirth: String = "",
    val height: String = "",
    val heightUnit: HeightUnit = HeightUnit.Centimetres,
    val weight: String = "",
    val isSubmitting: Boolean = false,
    /** Local validation or request failure shown above the form. */
    val failure: AuthFailure? = null,
)

internal sealed interface ProfileSetupEvent {
    data class DateOfBirthChanged(val value: String) : ProfileSetupEvent
    data class HeightChanged(val value: String) : ProfileSetupEvent
    data class WeightChanged(val value: String) : ProfileSetupEvent
    data class HeightUnitChanged(val unit: HeightUnit) : ProfileSetupEvent
    data object Submit : ProfileSetupEvent
}

internal sealed interface ProfileSetupEffect {
    data object NavigateToHome : ProfileSetupEffect
}
