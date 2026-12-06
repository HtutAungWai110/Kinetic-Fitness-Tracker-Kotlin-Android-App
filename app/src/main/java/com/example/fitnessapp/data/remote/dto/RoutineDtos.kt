package com.example.fitnessapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
internal data class RoutineItemDto(
    val id: Long = 0,
    @SerialName("day_of_week") val dayOfWeek: Int = 0,
    @SerialName("activity_type") val activityType: String = "",
    val title: String = "",
    @SerialName("duration_minutes") val durationMinutes: Int = 0,
    val intensity: String? = null,
    @SerialName("calories_burned") val caloriesBurned: Int? = null,
    val metadata: Map<String, JsonElement>? = null,
    @SerialName("sort_order") val sortOrder: Int? = null,
)

@Serializable
internal data class RoutineItemsResponseDto(
    @SerialName("routine_items") val routineItems: List<RoutineItemDto> = emptyList(),
)

@Serializable
internal data class RoutineItemResponseDto(
    @SerialName("routine_item") val routineItem: RoutineItemDto? = null,
)

@Serializable
internal data class CreateRoutineItemRequestDto(
    @SerialName("day_of_week") val dayOfWeek: Int,
    @SerialName("activity_type") val activityType: String,
    val title: String,
    @SerialName("duration_minutes") val durationMinutes: Int,
    val intensity: String? = null,
    @SerialName("calories_burned") val caloriesBurned: Int? = null,
    val metadata: Map<String, JsonElement>? = null,
    @SerialName("sort_order") val sortOrder: Int = 0,
)
