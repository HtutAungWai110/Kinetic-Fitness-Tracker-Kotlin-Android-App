package com.example.fitnessapp.domain.usecase

import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.AuthField
import com.example.fitnessapp.domain.model.AuthSession
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.repository.AuthRepository
import com.example.fitnessapp.domain.validation.AuthValidator

/** Validates the login form, then asks the repository for a session. */
class LoginUseCase(private val repository: AuthRepository) {

    suspend operator fun invoke(email: String, password: String): Outcome<AuthSession> {
        val errors = buildMap {
            AuthValidator.validateEmail(email)?.let { put(AuthField.Email, it) }
            AuthValidator.validateExistingPassword(password)?.let { put(AuthField.Password, it) }
        }
        if (errors.isNotEmpty()) {
            return Outcome.Failure(AuthFailure.InvalidInput(errors))
        }

        // The backend stores lowercase addresses, and its register rule enforces
        // it, so normalising here avoids "Maya@… does not match our records".
        return repository.login(email = email.trim().lowercase(), password = password)
    }
}
