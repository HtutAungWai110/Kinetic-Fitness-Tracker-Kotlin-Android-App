package com.example.fitnessapp.domain.usecase

import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.repository.GoalRepository

/** Removes a calorie goal rule. */
class DeleteCalorieGoalUseCase(private val repository: GoalRepository) {

    suspend operator fun invoke(id: Long): Outcome<Unit> = repository.deleteGoal(id)
}
