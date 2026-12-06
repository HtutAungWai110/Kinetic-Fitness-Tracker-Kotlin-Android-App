package com.example.fitnessapp.domain.usecase

import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.repository.RoutineRepository

class DeleteRoutineItemUseCase(private val repository: RoutineRepository) {
    suspend operator fun invoke(id: Long): Outcome<Unit> = repository.deleteRoutineItem(id)
}
