package com.example.fitnessapp.domain.usecase

import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.AuthSession
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.repository.AuthRepository

/** Exchanges a Google ID token for an app session. */
class GoogleLoginUseCase(private val repository: AuthRepository) {

    suspend operator fun invoke(idToken: String): Outcome<AuthSession> {
        if (idToken.isBlank()) {
            return Outcome.Failure(AuthFailure.Unexpected("Missing Google ID token."))
        }
        return repository.loginWithGoogle(idToken)
    }
}
