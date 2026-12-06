package com.example.fitnessapp.domain.usecase

import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.CalorieGoal
import com.example.fitnessapp.domain.model.CalorieGoalType
import com.example.fitnessapp.domain.model.GoalField
import com.example.fitnessapp.domain.model.GoalFieldError
import com.example.fitnessapp.domain.model.NewCalorieGoal
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.repository.GoalRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CreateCalorieGoalUseCaseTest {

    private val repository = mockk<GoalRepository>()
    private val useCase = CreateCalorieGoalUseCase(repository)

    @Test
    fun `a valid default goal is created`() = runTest {
        val stored = CalorieGoal(
            id = 1,
            type = CalorieGoalType.Default,
            dayOfWeek = null,
            specificDate = null,
            calorieTarget = 2000,
            effectiveFrom = "2026-12-05",
            effectiveTo = null,
        )
        coEvery { repository.createGoal(any()) } returns Outcome.Success(stored)

        val outcome = useCase(
            type = CalorieGoalType.Default,
            dayOfWeek = null,
            specificDate = null,
            calorieTarget = "2000",
            effectiveFrom = "2026-12-05",
        )

        assertEquals(Outcome.Success(stored), outcome)
        coVerify(exactly = 1) {
            repository.createGoal(
                NewCalorieGoal(
                    type = CalorieGoalType.Default,
                    dayOfWeek = null,
                    specificDate = null,
                    calorieTarget = 2000,
                    effectiveFrom = "2026-12-05",
                ),
            )
        }
    }

    @Test
    fun `a weekday goal keeps its day and drops the unused date`() = runTest {
        coEvery { repository.createGoal(any()) } returns Outcome.Success(
            CalorieGoal(
                id = 2,
                type = CalorieGoalType.Weekday,
                dayOfWeek = 4,
                specificDate = null,
                calorieTarget = 3000,
                effectiveFrom = "2026-12-05",
                effectiveTo = null,
            ),
        )

        useCase(
            type = CalorieGoalType.Weekday,
            dayOfWeek = 4,
            specificDate = "2026-12-09",
            calorieTarget = "3000",
            effectiveFrom = "2026-12-05",
        )

        coVerify(exactly = 1) {
            repository.createGoal(
                NewCalorieGoal(
                    type = CalorieGoalType.Weekday,
                    dayOfWeek = 4,
                    specificDate = null,
                    calorieTarget = 3000,
                    effectiveFrom = "2026-12-05",
                ),
            )
        }
    }

    @Test
    fun `a weekday goal without a day is rejected before any request`() = runTest {
        val failure = invalidInput(
            useCase(
                type = CalorieGoalType.Weekday,
                dayOfWeek = null,
                specificDate = null,
                calorieTarget = "2000",
                effectiveFrom = "2026-12-05",
            ),
        )

        assertEquals(GoalFieldError.DayRequired, failure.errors[GoalField.DayOfWeek])
        coVerify(exactly = 0) { repository.createGoal(any()) }
    }

    @Test
    fun `an out-of-range weekday is rejected`() = runTest {
        val failure = invalidInput(
            useCase(
                type = CalorieGoalType.Weekday,
                dayOfWeek = 7,
                specificDate = null,
                calorieTarget = "2000",
                effectiveFrom = "2026-12-05",
            ),
        )

        assertEquals(GoalFieldError.DayInvalid, failure.errors[GoalField.DayOfWeek])
        coVerify(exactly = 0) { repository.createGoal(any()) }
    }

    @Test
    fun `a specific date goal requires a real date`() = runTest {
        val missing = invalidInput(
            useCase(
                type = CalorieGoalType.SpecificDate,
                dayOfWeek = null,
                specificDate = null,
                calorieTarget = "2000",
                effectiveFrom = "2026-12-05",
            ),
        )
        assertEquals(GoalFieldError.DateRequired, missing.errors[GoalField.SpecificDate])

        val impossible = invalidInput(
            useCase(
                type = CalorieGoalType.SpecificDate,
                dayOfWeek = null,
                specificDate = "2026-02-30",
                calorieTarget = "2000",
                effectiveFrom = "2026-12-05",
            ),
        )
        assertEquals(GoalFieldError.DateInvalid, impossible.errors[GoalField.SpecificDate])

        coVerify(exactly = 0) { repository.createGoal(any()) }
    }

    @Test
    fun `a non-numeric target is rejected`() = runTest {
        val failure = invalidInput(
            useCase(
                type = CalorieGoalType.Default,
                dayOfWeek = null,
                specificDate = null,
                calorieTarget = "lots",
                effectiveFrom = "2026-12-05",
            ),
        )

        assertEquals(GoalFieldError.TargetInvalid, failure.errors[GoalField.CalorieTarget])
    }

    @Test
    fun `a target outside the server range is rejected`() = runTest {
        val zero = invalidInput(
            useCase(
                type = CalorieGoalType.Default,
                dayOfWeek = null,
                specificDate = null,
                calorieTarget = "0",
                effectiveFrom = "2026-12-05",
            ),
        )
        assertEquals(GoalFieldError.TargetOutOfRange, zero.errors[GoalField.CalorieTarget])

        val tooBig = invalidInput(
            useCase(
                type = CalorieGoalType.Default,
                dayOfWeek = null,
                specificDate = null,
                calorieTarget = "50001",
                effectiveFrom = "2026-12-05",
            ),
        )
        assertEquals(GoalFieldError.TargetOutOfRange, tooBig.errors[GoalField.CalorieTarget])
    }

    @Test
    fun `an invalid effective date is rejected`() = runTest {
        val failure = invalidInput(
            useCase(
                type = CalorieGoalType.Default,
                dayOfWeek = null,
                specificDate = null,
                calorieTarget = "2000",
                effectiveFrom = "tomorrow",
            ),
        )

        assertEquals(GoalFieldError.DateInvalid, failure.errors[GoalField.EffectiveFrom])
    }

    private fun invalidInput(outcome: Outcome<CalorieGoal>): AuthFailure.InvalidGoalInput {
        assertTrue(outcome is Outcome.Failure)
        val failure = (outcome as Outcome.Failure).failure
        assertTrue(failure is AuthFailure.InvalidGoalInput)
        return failure as AuthFailure.InvalidGoalInput
    }
}
