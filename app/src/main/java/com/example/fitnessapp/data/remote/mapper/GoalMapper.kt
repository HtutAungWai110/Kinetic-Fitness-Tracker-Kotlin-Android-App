package com.example.fitnessapp.data.remote.mapper

import com.example.fitnessapp.data.remote.dto.CalorieGoalDto
import com.example.fitnessapp.data.remote.dto.DailyAnalyticsActivityDto
import com.example.fitnessapp.data.remote.dto.DailyAnalyticsDayDto
import com.example.fitnessapp.data.remote.dto.DailyGoalDto
import com.example.fitnessapp.domain.model.ActivityType
import com.example.fitnessapp.domain.model.CalorieGoal
import com.example.fitnessapp.domain.model.CalorieGoalType
import com.example.fitnessapp.domain.model.DailyActivity
import com.example.fitnessapp.domain.model.DailyCalorieSummary
import com.example.fitnessapp.domain.model.ResolvedGoal
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

internal fun CalorieGoalDto.toDomain(): CalorieGoal? {
    val type = CalorieGoalType.fromWire(goalType) ?: return null
    val from = effectiveFrom ?: return null
    return CalorieGoal(
        id = id,
        type = type,
        dayOfWeek = dayOfWeek,
        specificDate = specificDate,
        calorieTarget = calorieTarget,
        effectiveFrom = from,
        effectiveTo = effectiveTo,
    )
}

internal fun DailyGoalDto.toDomain(): ResolvedGoal? {
    val type = CalorieGoalType.fromWire(sourceType) ?: return null
    return ResolvedGoal(
        id = id,
        targetCalories = targetCalories,
        type = type,
        achieved = achieved,
        achievedAt = achievedAt,
    )
}

internal fun DailyAnalyticsActivityDto.toDomain(): DailyActivity = DailyActivity(
    id = id,
    activityType = ActivityType.fromWire(activityType),
    title = title,
    durationMinutes = durationMinutes,
    caloriesBurned = caloriesBurned,
    metadata = metadata?.mapValues { (_, value) ->
        (value as? JsonPrimitive)?.contentOrNull ?: value.toString().trim('"')
    },
    startedAt = startedAt,
)

internal fun DailyAnalyticsDayDto.toDomain(fallbackDate: String): DailyCalorieSummary =
    DailyCalorieSummary(
        date = activityDate.takeIf { it.isNotBlank() } ?: fallbackDate,
        totalCaloriesBurned = totalCaloriesBurned,
        goals = goals.mapNotNull(DailyGoalDto::toDomain),
        activities = activities.map(DailyAnalyticsActivityDto::toDomain),
    )
