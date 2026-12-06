package com.example.fitnessapp.data.remote.mapper

import com.example.fitnessapp.data.remote.dto.CreateRoutineItemRequestDto
import com.example.fitnessapp.data.remote.dto.RoutineItemDto
import com.example.fitnessapp.domain.model.ActivityIntensity
import com.example.fitnessapp.domain.model.ActivityType
import com.example.fitnessapp.domain.model.NewRoutineItem
import com.example.fitnessapp.domain.model.RoutineItem
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

internal fun RoutineItemDto.toDomain(): RoutineItem? {
    val type = ActivityType.fromWire(activityType) ?: return null
    return RoutineItem(
        id = id,
        dayOfWeek = dayOfWeek,
        activityType = type,
        title = title,
        durationMinutes = durationMinutes,
        intensity = intensity?.let { raw -> ActivityIntensity.entries.firstOrNull { it.wireValue == raw } },
        caloriesBurned = caloriesBurned,
        metadata = metadata?.mapValues { (_, value) ->
            (value as? JsonPrimitive)?.contentOrNull ?: value.toString().trim('"')
        },
        sortOrder = sortOrder ?: 0,
    )
}

internal fun NewRoutineItem.toDto(): CreateRoutineItemRequestDto = CreateRoutineItemRequestDto(
    dayOfWeek = dayOfWeek,
    activityType = activityType.wireValue,
    title = title,
    durationMinutes = durationMinutes,
    intensity = intensity?.wireValue,
    caloriesBurned = caloriesBurned,
    metadata = metadata?.mapValues { (_, v) ->
        val num = v.toDoubleOrNull()
        when {
            num != null && !v.contains('.') -> JsonPrimitive(num.toLong())
            num != null -> JsonPrimitive(num)
            v == "true" || v == "false" -> JsonPrimitive(v.toBoolean())
            else -> JsonPrimitive(v)
        }
    },
    sortOrder = sortOrder,
)
