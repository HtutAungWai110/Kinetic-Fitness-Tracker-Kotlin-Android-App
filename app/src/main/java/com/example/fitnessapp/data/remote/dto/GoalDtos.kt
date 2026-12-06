package com.example.fitnessapp.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Wire DTOs for calorie goals and the daily analytics summary. Field names match
// the Laravel JSON exactly; mappers turn them into domain models.

@Serializable
internal data class CalorieGoalDto(
    val id: Long = 0,
    @SerialName("goal_type") val goalType: String = "",
    @SerialName("day_of_week") val dayOfWeek: Int? = null,
    @SerialName("specific_date") val specificDate: String? = null,
    @SerialName("calorie_target") val calorieTarget: Int = 0,
    @SerialName("effective_from") val effectiveFrom: String? = null,
    @SerialName("effective_to") val effectiveTo: String? = null,
)

@Serializable
internal data class GoalsResponseDto(
    val goals: List<CalorieGoalDto> = emptyList(),
)

@Serializable
internal data class GoalResponseDto(
    val goal: CalorieGoalDto? = null,
)

@Serializable
internal data class CreateGoalRequestDto(
    @SerialName("goal_type") val goalType: String,
    @SerialName("day_of_week") val dayOfWeek: Int? = null,
    @SerialName("specific_date") val specificDate: String? = null,
    @SerialName("calorie_target") val calorieTarget: Int,
    @SerialName("effective_from") val effectiveFrom: String,
)

@Serializable
internal data class UpdateGoalRequestDto(
    @SerialName("calorie_target") val calorieTarget: Int? = null,
    @SerialName("effective_from") val effectiveFrom: String? = null,
    @SerialName("effective_to") val effectiveTo: String? = null,
)

@Serializable
internal data class DailyAnalyticsResponseDto(
    @SerialName("start_date") val startDate: String = "",
    @SerialName("end_date") val endDate: String = "",
    val days: List<DailyAnalyticsDayDto> = emptyList(),
)

@Serializable
internal data class DailyAnalyticsDayDto(
    @SerialName("activity_date") val activityDate: String = "",
    @SerialName("total_calories_burned") val totalCaloriesBurned: Int = 0,
    val goals: List<DailyGoalDto> = emptyList(),
    val activities: List<DailyAnalyticsActivityDto> = emptyList(),
)

@Serializable
internal data class DailyGoalDto(
    /**
     * The persisted evaluation id, or `null` for a day the server has not
     * stored yet: `DailyAnalyticsController` resolves those goals on the fly and
     * sends `"id": null`. Declaring it non-null made decoding throw and surfaced
     * as a generic "something went wrong" on Home.
     */
    val id: Long? = null,
    @SerialName("target_calories") val targetCalories: Int = 0,
    @SerialName("source_type") val sourceType: String = "",
    val achieved: Boolean = false,
    @SerialName("achieved_at") val achievedAt: String? = null,
)

@Serializable
internal data class DailyAnalyticsActivityDto(
    val id: Long = 0,
    @SerialName("activity_type") val activityType: String = "",
    val title: String = "",
    @SerialName("duration_minutes") val durationMinutes: Int = 0,
    @SerialName("calories_burned") val caloriesBurned: Int = 0,
    val metadata: Map<String, kotlinx.serialization.json.JsonElement>? = null,
    @SerialName("started_at") val startedAt: String? = null,
)
