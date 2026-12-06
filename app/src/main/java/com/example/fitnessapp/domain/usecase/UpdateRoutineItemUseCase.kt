package com.example.fitnessapp.domain.usecase

import com.example.fitnessapp.domain.model.NewRoutineItem
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.model.RoutineItem
import com.example.fitnessapp.domain.repository.RoutineRepository

class UpdateRoutineItemUseCase(private val repository: RoutineRepository) {
    suspend operator fun invoke(id: Long, item: NewRoutineItem): Outcome<RoutineItem> =
        repository.updateRoutineItem(id, item)
}
