package com.example.fitnessapp.domain.usecase

import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.AuthField
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.model.Registration
import com.example.fitnessapp.domain.repository.AuthRepository
import com.example.fitnessapp.domain.validation.AuthValidator

/** Validates the registration form, then creates the account. */
class RegisterUseCase(private val repository: AuthRepository) {

    suspend operator fun invoke(
        name: String,
        email: String,
        password: String,
        passwordConfirmation: String,
    ): Outcome<Registration> {
        val errors = buildMap {
            AuthValidator.validateName(name)?.let { put(AuthField.Name, it) }
            AuthValidator.validateEmail(email)?.let { put(AuthField.Email, it) }
            AuthValidator.validateNewPassword(password)?.let { put(AuthField.Password, it) }
            AuthValidator.validatePasswordConfirmation(password, passwordConfirmation)
                ?.let { put(AuthField.PasswordConfirmation, it) }
        }
        if (errors.isNotEmpty()) {
            return Outcome.Failure(AuthFailure.InvalidInput(errors))
        }

        return repository.register(
            name = name.trim(),
            email = email.trim().lowercase(),
            password = password,
            passwordConfirmation = passwordConfirmation,
        )
    }
}
