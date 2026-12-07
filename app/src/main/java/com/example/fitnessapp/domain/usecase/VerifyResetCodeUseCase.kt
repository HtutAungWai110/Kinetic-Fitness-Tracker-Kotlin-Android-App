package com.example.fitnessapp.domain.usecase

import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.repository.AuthRepository

class VerifyResetCodeUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(email: String, code: String): Outcome<String> =
        repository.verifyResetCode(email, code)
}
