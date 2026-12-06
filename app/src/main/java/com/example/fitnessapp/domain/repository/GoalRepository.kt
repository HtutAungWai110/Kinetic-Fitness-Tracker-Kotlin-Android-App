package com.example.fitnessapp.domain.repository

import com.example.fitnessapp.domain.model.CalorieGoal
import com.example.fitnessapp.domain.model.DailyCalorieSummary
import com.example.fitnessapp.domain.model.NewCalorieGoal
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.model.UpdateCalorieGoal

/** Calorie-burn goals and the daily summary the Home screen reads. */
interface GoalRepository {

    /** Every goal rule the user has created, active or not. */
    suspend fun getGoals(): Outcome<List<CalorieGoal>>

    /** Creates a rule and returns the stored row (with its server id). */
    suspend fun createGoal(goal: NewCalorieGoal): Outcome<CalorieGoal>

    /** Updates an existing rule and returns the stored row. */
    suspend fun updateGoal(id: Long, goal: UpdateCalorieGoal): Outcome<CalorieGoal>

    /** Removes a rule. Daily evaluation snapshots already recorded stay intact. */
    suspend fun deleteGoal(id: Long): Outcome<Unit>

    /** The burn total and resolved goal tiers for one `YYYY-MM-DD` date. */
    suspend fun getDailySummary(date: String): Outcome<DailyCalorieSummary>
}
