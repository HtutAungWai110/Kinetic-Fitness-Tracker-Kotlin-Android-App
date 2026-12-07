package com.example.fitnessapp.domain.model

/**
 * One notification as the UI needs it.
 *
 * The server's raw `data` object is intentionally not exposed yet: no screen
 * navigates on it. Add it here (as a plain map) when a type needs a deep link.
 */
data class AppNotification(
    val id: Long,
    val type: String,
    val message: String,
    val isRead: Boolean,
    val createdAt: String?,
)
