package com.example.fitnessapp.domain.repository

import com.example.fitnessapp.domain.model.ActivityLog
import com.example.fitnessapp.domain.model.NewActivityLog
import com.example.fitnessapp.domain.model.Outcome

interface ActivityRepository {
    suspend fun createActivity(activity: NewActivityLog): Outcome<ActivityLog>
    suspend fun deleteActivity(id: Long): Outcome<Unit>
}
