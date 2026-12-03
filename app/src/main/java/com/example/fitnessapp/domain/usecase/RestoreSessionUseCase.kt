package com.example.fitnessapp.domain.usecase

import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.model.User
import com.example.fitnessapp.domain.repository.AuthRepository

/** Verifies the stored token on app launch and returns the current user. */
class RestoreSessionUseCase(private val repository: AuthRepository) {

    suspend operator fun invoke(): Outcome<User> = repository.restoreSession()
}
