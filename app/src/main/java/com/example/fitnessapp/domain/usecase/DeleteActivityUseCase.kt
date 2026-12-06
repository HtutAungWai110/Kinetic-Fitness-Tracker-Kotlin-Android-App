package com.example.fitnessapp.domain.usecase

import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.repository.ActivityRepository

class DeleteActivityUseCase(
    private val repository: ActivityRepository,
) {
    suspend operator fun invoke(id: Long): Outcome<Unit> = repository.deleteActivity(id)
}
