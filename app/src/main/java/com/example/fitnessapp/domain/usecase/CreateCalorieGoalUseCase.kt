package com.example.fitnessapp.domain.usecase

import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.CalorieGoal
import com.example.fitnessapp.domain.model.CalorieGoalType
import com.example.fitnessapp.domain.model.GoalDates
import com.example.fitnessapp.domain.model.GoalField
import com.example.fitnessapp.domain.model.GoalFieldError
import com.example.fitnessapp.domain.model.NewCalorieGoal
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.repository.GoalRepository

/**
 * Validates the calorie goal form, then creates the rule.
 *
 * Validation mirrors the Laravel request rules so an obvious mistake is caught
 * before a round trip; anything else still comes back as a server failure.
 */
class CreateCalorieGoalUseCase(private val repository: GoalRepository) {

    suspend operator fun invoke(
        type: CalorieGoalType,
        dayOfWeek: Int?,
        specificDate: String?,
        calorieTarget: String,
        effectiveFrom: String,
    ): Outcome<CalorieGoal> {
        val date = specificDate?.trim().orEmpty()
        val from = effectiveFrom.trim()
        val targetText = calorieTarget.trim()
        val target = targetText.toIntOrNull()

        val errors = buildMap {
            if (type == CalorieGoalType.Weekday) {
                when {
                    dayOfWeek == null -> put(GoalField.DayOfWeek, GoalFieldError.DayRequired)
                    dayOfWeek !in 0..6 -> put(GoalField.DayOfWeek, GoalFieldError.DayInvalid)
                }
            }

            if (type == CalorieGoalType.SpecificDate) {
                when {
                    date.isEmpty() -> put(GoalField.SpecificDate, GoalFieldError.DateRequired)
                    !GoalDates.isValidIso(date) -> put(GoalField.SpecificDate, GoalFieldError.DateInvalid)
                }
            }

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

        return repository.createGoal(
            NewCalorieGoal(
                type = type,
                dayOfWeek = dayOfWeek.takeIf { type == CalorieGoalType.Weekday },
                specificDate = date.takeIf { type == CalorieGoalType.SpecificDate },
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
