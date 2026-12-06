package com.example.fitnessapp.domain.usecase

import com.example.fitnessapp.domain.model.CalorieGoal
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.repository.GoalRepository

/** Loads every calorie goal rule the user has created. */
class GetCalorieGoalsUseCase(private val repository: GoalRepository) {

    suspend operator fun invoke(): Outcome<List<CalorieGoal>> = repository.getGoals()
}
