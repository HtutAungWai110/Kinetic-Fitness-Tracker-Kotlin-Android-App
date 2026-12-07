package com.example.fitnessapp.domain.usecase

import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.repository.AuthRepository

class ChangePasswordUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(
        currentPassword: String,
        password: String,
        passwordConfirmation: String,
    ): Outcome<String> = repository.changePassword(currentPassword, password, passwordConfirmation)
}
