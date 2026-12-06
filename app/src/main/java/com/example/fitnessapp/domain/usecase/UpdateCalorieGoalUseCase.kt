package com.example.fitnessapp.domain.usecase

import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.CalorieGoal
import com.example.fitnessapp.domain.model.GoalDates
import com.example.fitnessapp.domain.model.GoalField
import com.example.fitnessapp.domain.model.GoalFieldError
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.model.UpdateCalorieGoal
import com.example.fitnessapp.domain.repository.GoalRepository

/**
 * Validates and updates an existing calorie goal rule via the backend.
 */
class UpdateCalorieGoalUseCase(private val repository: GoalRepository) {

    suspend operator fun invoke(
        id: Long,
        calorieTarget: String,
        effectiveFrom: String,
    ): Outcome<CalorieGoal> {
        val from = effectiveFrom.trim()
        val targetText = calorieTarget.trim()
        val target = targetText.toIntOrNull()

        val errors = buildMap {
            when {
                targetText.isEmpty() -> put(GoalField.CalorieTarget, GoalFieldError.TargetRequired)
                target == null -> put(GoalField.CalorieTarget, GoalFieldError.TargetInvalid)
                target !in MIN_TARGET..MAX_TARGET ->
                    put(GoalField.CalorieTarget, GoalFieldError.TargetOutOfRange)
            }

            when {
                from.isEmpty() -> put(GoalField.EffectiveFrom, GoalFieldError.DateRequired)
                !GoalDates.isValidIso(from) -> put(GoalField.EffectiveFrom, GoalFieldError.DateInvalid)
            }
        }

        if (errors.isNotEmpty()) {
            return Outcome.Failure(AuthFailure.InvalidGoalInput(errors))
        }

        return repository.updateGoal(
            id = id,
            goal = UpdateCalorieGoal(
                calorieTarget = requireNotNull(target),
                effectiveFrom = from,
            ),
        )
    }

    private companion object {
        const val MIN_TARGET = 1
        const val MAX_TARGET = 50_000
    }
}
