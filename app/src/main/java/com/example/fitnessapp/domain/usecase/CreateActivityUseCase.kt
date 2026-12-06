package com.example.fitnessapp.domain.usecase

import com.example.fitnessapp.domain.model.ActivityLog
import com.example.fitnessapp.domain.model.NewActivityLog
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.repository.ActivityRepository

class CreateActivityUseCase(
    private val repository: ActivityRepository,
) {
    suspend operator fun invoke(activity: NewActivityLog): Outcome<ActivityLog> =
        repository.createActivity(activity)
}
