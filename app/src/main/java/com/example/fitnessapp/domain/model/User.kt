package com.example.fitnessapp.domain.model

/**
 * A signed-in user as the app understands them.
 *
 * Deliberately has no Android or serialization annotations: it is the shape the
 * UI and the use cases see, whatever the transport happens to be.
 */
data class User(
    val id: Long,
    val name: String,
    val email: String,
    val avatarUrl: String?,
    val emailVerified: Boolean,
    val profile: UserProfile? = null,
)
