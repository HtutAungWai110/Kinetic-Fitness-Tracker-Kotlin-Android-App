package com.example.fitnessapp.domain.usecase

import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.repository.AuthRepository

class ForgotPasswordUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String): Outcome<String> = repository.forgotPassword(email)
}
