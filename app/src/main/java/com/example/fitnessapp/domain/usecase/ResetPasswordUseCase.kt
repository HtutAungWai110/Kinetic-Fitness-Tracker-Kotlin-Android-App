package com.example.fitnessapp.domain.usecase

import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.repository.AuthRepository

class ResetPasswordUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(
        email: String,
        code: String,
        password: String,
        passwordConfirmation: String,
    ): Outcome<String> = repository.resetPassword(email, code, password, passwordConfirmation)
}
