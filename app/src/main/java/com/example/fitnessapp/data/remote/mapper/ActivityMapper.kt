package com.example.fitnessapp.data.remote.mapper

import com.example.fitnessapp.data.remote.dto.ActivityLogDto
import com.example.fitnessapp.domain.model.ActivityLog
import com.example.fitnessapp.domain.model.ActivityType

internal fun ActivityLogDto.toDomain(): ActivityLog = ActivityLog(
    id = id,
    activityDate = activityDate,
    activityType = ActivityType.fromWire(activityType),
    title = title,
    durationMinutes = durationMinutes,
    caloriesBurned = caloriesBurned,
    metValue = metValue,
    intensity = intensity,
)
