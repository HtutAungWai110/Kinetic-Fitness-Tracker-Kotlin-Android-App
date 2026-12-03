package com.example.fitnessapp.domain.usecase

import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.HeightUnit
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.model.ProfileField
import com.example.fitnessapp.domain.model.ProfileUpdate
import com.example.fitnessapp.domain.model.UserProfile
import com.example.fitnessapp.domain.repository.AuthRepository
import com.example.fitnessapp.domain.validation.ProfileValidator

/** Validates the onboarding form, then creates or updates the profile. */
class UpdateProfileUseCase(private val repository: AuthRepository) {

    suspend operator fun invoke(
        dateOfBirth: String,
        height: String,
        heightUnit: HeightUnit,
        weight: String,
    ): Outcome<UserProfile> {
        val errors = buildMap {
            ProfileValidator.validateDateOfBirth(dateOfBirth)?.let {
                put(ProfileField.DateOfBirth, it)
            }
            ProfileValidator.validateHeight(height, heightUnit)?.let {
                put(ProfileField.Height, it)
            }
            ProfileValidator.validateWeight(weight)?.let {
                put(ProfileField.Weight, it)
            }
        }
        if (errors.isNotEmpty()) {
            return Outcome.Failure(AuthFailure.InvalidProfileInput(errors))
        }

        return repository.updateProfile(
            ProfileUpdate(
                dateOfBirth = dateOfBirth.trim(),
                height = height.trim().toDouble(),
                heightUnit = heightUnit,
                weight = weight.trim().toDouble(),
            ),
        )
    }
}
