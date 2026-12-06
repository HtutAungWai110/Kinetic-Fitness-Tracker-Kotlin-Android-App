package com.example.fitnessapp.domain.model

/** A saved routine shortcut for a weekday (0=Sun..6=Sat). */
data class RoutineItem(
    val id: Long,
    val dayOfWeek: Int,
    val activityType: ActivityType,
    val title: String,
    val durationMinutes: Int,
    val intensity: ActivityIntensity? = null,
    val caloriesBurned: Int? = null,
    val metadata: Map<String, String>? = null,
    val sortOrder: Int = 0,
)

data class NewRoutineItem(
    val dayOfWeek: Int,
    val activityType: ActivityType,
    val title: String,
    val durationMinutes: Int,
    val intensity: ActivityIntensity? = null,
    val caloriesBurned: Int? = null,
    val metadata: Map<String, String>? = null,
    val sortOrder: Int = 0,
)
