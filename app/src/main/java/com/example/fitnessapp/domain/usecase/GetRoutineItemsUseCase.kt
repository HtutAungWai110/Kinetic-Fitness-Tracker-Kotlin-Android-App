package com.example.fitnessapp.domain.usecase

import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.model.RoutineItem
import com.example.fitnessapp.domain.repository.RoutineRepository

class GetRoutineItemsUseCase(private val repository: RoutineRepository) {
    suspend operator fun invoke(dayOfWeek: Int? = null): Outcome<List<RoutineItem>> =
        repository.getRoutineItems(dayOfWeek)
}
