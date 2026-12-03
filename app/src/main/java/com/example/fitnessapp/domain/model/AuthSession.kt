package com.example.fitnessapp.domain.model

/** A completed login: the user plus the Sanctum bearer token for later calls. */
data class AuthSession(
    val user: User,
    val token: String,
)

/**
 * A completed registration. The backend deliberately issues no token here — the
 * account has to verify its email address before it can log in — so this carries
 * only what the screen needs to explain that.
 */
data class Registration(
    val user: User,
    val message: String,
)
