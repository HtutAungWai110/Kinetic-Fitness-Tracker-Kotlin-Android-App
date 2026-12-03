package com.example.fitnessapp.domain.validation

import com.example.fitnessapp.domain.model.FieldError

/**
 * Client-side credential rules.
 *
 * These mirror the backend's `RegisterRequest` validation (`required`, `email`,
 * `max:255`, `Password::min(8)->mixedCase()->numbers()->confirmed`) so the common
 * mistakes are caught without a round trip. The server remains the authority: it
 * re-validates everything, and its messages win when the two disagree.
 */
object AuthValidator {

    private const val NAME_MAX_LENGTH = 255
    private const val PASSWORD_MIN_LENGTH = 8

    // Deliberately loose: the real check is on the server. This only rejects
    // input that cannot possibly be an address.
    private val emailPattern = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    fun validateName(name: String): FieldError? = when {
        name.isBlank() -> FieldError.Required
        name.trim().length > NAME_MAX_LENGTH -> FieldError.TooLong
        else -> null
    }

    fun validateEmail(email: String): FieldError? = when {
        email.isBlank() -> FieldError.Required
        !emailPattern.matches(email.trim()) -> FieldError.InvalidEmail
        else -> null
    }

    /** Full registration rules, including the strength requirements. */
    fun validateNewPassword(password: String): FieldError? = when {
        password.isEmpty() -> FieldError.Required
        password.length < PASSWORD_MIN_LENGTH -> FieldError.PasswordTooShort
        !password.any { it.isUpperCase() } || !password.any { it.isLowerCase() } ->
            FieldError.PasswordNeedsMixedCase
        !password.any { it.isDigit() } -> FieldError.PasswordNeedsNumber
        else -> null
    }

    /**
     * Login only checks that something was typed. An existing account may have
     * been created before these rules existed, and rejecting it locally would
     * lock the user out of a valid account.
     */
    fun validateExistingPassword(password: String): FieldError? =
        if (password.isEmpty()) FieldError.Required else null

    fun validatePasswordConfirmation(password: String, confirmation: String): FieldError? = when {
        confirmation.isEmpty() -> FieldError.Required
        confirmation != password -> FieldError.PasswordsDoNotMatch
        else -> null
    }
}
