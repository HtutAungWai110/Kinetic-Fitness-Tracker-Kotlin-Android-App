package com.example.fitnessapp.domain.usecase

import com.example.fitnessapp.domain.model.DailyCalorieSummary
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.repository.GoalRepository

/** Loads the burn total and resolved goal tiers for one date. */
class GetDailyCaloriesUseCase(private val repository: GoalRepository) {

    suspend operator fun invoke(date: String): Outcome<DailyCalorieSummary> =
        repository.getDailySummary(date)
}
