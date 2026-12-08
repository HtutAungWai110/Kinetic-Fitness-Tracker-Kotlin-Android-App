package com.example.fitnessapp.domain.model

/** The form fields an authentication request can complain about. */
enum class AuthField {
    Name,
    Email,
    Password,
    PasswordConfirmation,
}

/**
 * Why a credential form input is not acceptable.
 *
 * These are codes, not sentences: the screen maps them to `strings.xml` so the
 * UI stays translatable and the domain stays free of UI text.
 */
enum class FieldError {
    Required,
    TooLong,
    InvalidEmail,
    PasswordTooShort,
    PasswordNeedsMixedCase,
    PasswordNeedsNumber,
    PasswordsDoNotMatch,
}

/**
 * Everything that can go wrong on the auth screens, in domain terms.
 *
 * - [Network] — the request never reached the server.
 * - [Unauthenticated] — the token is missing, expired, or rejected (`401`).
 * - [EmailNotVerified] — the server refused with `403 email_not_verified`.
 * - [InvalidInput] — rejected locally, before any request was made.
 * - [Rejected] — the server rejected the values (`422`), field by field.
 * - [Unexpected] — anything else, with the server's own message when it sent one.
 */
sealed interface AuthFailure {
    data object Network : AuthFailure

    /** No connection, and the action is not allowed offline (passwords, profile, goals). */
    data object Offline : AuthFailure

    data object Unauthenticated : AuthFailure

    data class EmailNotVerified(val message: String?) : AuthFailure

    data class InvalidInput(val errors: Map<AuthField, FieldError>) : AuthFailure

    /** Rejected locally while validating the profile onboarding form. */
    data class InvalidProfileInput(
        val errors: Map<ProfileField, ProfileFieldError>,
    ) : AuthFailure

    /** Rejected locally while validating the calorie goal form. */
    data class InvalidGoalInput(
        val errors: Map<GoalField, GoalFieldError>,
    ) : AuthFailure

    data class Rejected(
        val messages: Map<AuthField, String>,
        val general: String?,
    ) : AuthFailure

    data class Unexpected(val message: String?) : AuthFailure
}
