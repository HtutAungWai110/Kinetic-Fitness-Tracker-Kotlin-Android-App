package com.example.fitnessapp.domain.usecase

import com.example.fitnessapp.domain.model.NewRoutineItem
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.model.RoutineItem
import com.example.fitnessapp.domain.repository.RoutineRepository

class CreateRoutineItemUseCase(private val repository: RoutineRepository) {
    suspend operator fun invoke(item: NewRoutineItem): Outcome<RoutineItem> =
        repository.createRoutineItem(item)
}
