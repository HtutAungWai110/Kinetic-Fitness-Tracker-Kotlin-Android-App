package com.example.fitnessapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ActivityLogDto(
    val id: Long = 0,
    @SerialName("activity_date") val activityDate: String = "",
    @SerialName("activity_type") val activityType: String = "",
    val title: String = "",
    @SerialName("duration_minutes") val durationMinutes: Int = 0,
    @SerialName("calories_burned") val caloriesBurned: Int = 0,
    @SerialName("met_value") val metValue: Double? = null,
    val intensity: String? = null,
)

@Serializable
internal data class ActivityResponseDto(
    val activity: ActivityLogDto? = null,
)

@Serializable
internal data class CreateActivityRequestDto(
    @SerialName("activity_date") val activityDate: String,
    @SerialName("activity_type") val activityType: String,
    val title: String,
    @SerialName("duration_minutes") val durationMinutes: Int,
    val intensity: String? = null,
    val metadata: Map<String, kotlinx.serialization.json.JsonElement>? = null,
)
