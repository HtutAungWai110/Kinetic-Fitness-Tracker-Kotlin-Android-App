package com.example.fitnessapp.ui.goals

import androidx.lifecycle.viewModelScope
import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.CalorieGoal
import com.example.fitnessapp.domain.model.CalorieGoalType
import com.example.fitnessapp.domain.model.GoalDates
import com.example.fitnessapp.domain.model.GoalField
import com.example.fitnessapp.domain.model.GoalFieldError
import com.example.fitnessapp.domain.model.NewCalorieGoal
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.model.UpdateCalorieGoal
import com.example.fitnessapp.domain.repository.AuthRepository
import com.example.fitnessapp.domain.repository.GoalRepository
import com.example.fitnessapp.domain.usecase.CreateCalorieGoalUseCase
import com.example.fitnessapp.domain.usecase.DeleteCalorieGoalUseCase
import com.example.fitnessapp.domain.usecase.GetCalorieGoalsUseCase
import com.example.fitnessapp.domain.usecase.UpdateCalorieGoalUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CalorieGoalsViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val repository = mockk<GoalRepository>()
    private val authRepository = mockk<AuthRepository>(relaxed = true)
    private lateinit var viewModel: CalorieGoalsViewModel

    private val stored = CalorieGoal(
        id = 7,
        type = CalorieGoalType.Default,
        dayOfWeek = null,
        specificDate = null,
        calorieTarget = 2000,
        effectiveFrom = "2026-01-01",
        effectiveTo = null,
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        every { authRepository.observeCurrentUser() } returns MutableStateFlow(null)
        coEvery { repository.getGoals() } returns Outcome.Success(emptyList())
        viewModel = CalorieGoalsViewModel(
            getCalorieGoalsUseCase = GetCalorieGoalsUseCase(repository),
            createCalorieGoalUseCase = CreateCalorieGoalUseCase(repository),
            updateCalorieGoalUseCase = UpdateCalorieGoalUseCase(repository),
            deleteCalorieGoalUseCase = DeleteCalorieGoalUseCase(repository),
            authRepository = authRepository,
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `reload publishes every rule`() = runTest(dispatcher) {
        coEvery { repository.getGoals() } returns Outcome.Success(listOf(stored))

        viewModel.onEvent(CalorieGoalsEvent.Reload)
        advanceUntilIdle()

        assertEquals(listOf(stored), viewModel.uiState.value.goals)
        assertNull(viewModel.uiState.value.failure)
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun `a new goal is created and the editor closes`() = runTest(dispatcher) {
        coEvery { repository.createGoal(any()) } returns Outcome.Success(stored)

        viewModel.onEvent(CalorieGoalsEvent.OpenCreate)
        viewModel.onEvent(CalorieGoalsEvent.TargetChanged("2000"))
        viewModel.onEvent(CalorieGoalsEvent.Save)
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.editor)
        coVerify(exactly = 1) {
            repository.createGoal(
                NewCalorieGoal(
                    type = CalorieGoalType.Default,
                    dayOfWeek = null,
                    specificDate = null,
                    calorieTarget = 2000,
                    effectiveFrom = GoalDates.today(),
                ),
            )
        }
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun `an invalid target keeps the editor open with a field error`() = runTest(dispatcher) {
        viewModel.onEvent(CalorieGoalsEvent.OpenCreate)
        viewModel.onEvent(CalorieGoalsEvent.TargetChanged("lots"))
        viewModel.onEvent(CalorieGoalsEvent.Save)
        advanceUntilIdle()

        val editor = requireNotNull(viewModel.uiState.value.editor)
        val failure = editor.failure as AuthFailure.InvalidGoalInput
        assertEquals(GoalFieldError.TargetInvalid, failure.errors[GoalField.CalorieTarget])
        coVerify(exactly = 0) { repository.createGoal(any()) }
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun `editing a goal with unchanged scope updates it`() = runTest(dispatcher) {
        coEvery { repository.getGoals() } returns Outcome.Success(listOf(stored))
        viewModel.onEvent(CalorieGoalsEvent.Reload)
        advanceUntilIdle()

        coEvery { repository.updateGoal(any(), any()) } returns Outcome.Success(stored.copy(calorieTarget = 2500))

        viewModel.onEvent(CalorieGoalsEvent.OpenEdit(stored))
        viewModel.onEvent(CalorieGoalsEvent.TargetChanged("2500"))
        viewModel.onEvent(CalorieGoalsEvent.Save)
        advanceUntilIdle()

        coVerify(exactly = 1) {
            repository.updateGoal(
                stored.id,
                UpdateCalorieGoal(
                    calorieTarget = 2500,
                    effectiveFrom = stored.effectiveFrom,
                ),
            )
        }
        coVerify(exactly = 0) { repository.createGoal(any()) }
        coVerify(exactly = 0) { repository.deleteGoal(any()) }
        assertNull(viewModel.uiState.value.editor)
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun `editing a goal with changed scope replaces it`() = runTest(dispatcher) {
        val weekday = stored.copy(
            id = 9,
            type = CalorieGoalType.Weekday,
            dayOfWeek = 1,
            specificDate = null,
            calorieTarget = 1800,
        )
        coEvery { repository.getGoals() } returns Outcome.Success(listOf(weekday))
        viewModel.onEvent(CalorieGoalsEvent.Reload)
        advanceUntilIdle()

        coEvery { repository.createGoal(any()) } returns Outcome.Success(weekday.copy(id = 10, dayOfWeek = 2))
        coEvery { repository.deleteGoal(any()) } returns Outcome.Success(Unit)

        viewModel.onEvent(CalorieGoalsEvent.OpenEdit(weekday))
        viewModel.onEvent(CalorieGoalsEvent.DayChanged(2))
        viewModel.onEvent(CalorieGoalsEvent.Save)
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.createGoal(any()) }
        coVerify(exactly = 1) { repository.deleteGoal(weekday.id) }
        coVerify(exactly = 0) { repository.updateGoal(any(), any()) }
        assertNull(viewModel.uiState.value.editor)
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun `delete asks for confirmation and then removes the rule`() = runTest(dispatcher) {
        coEvery { repository.getGoals() } returns Outcome.Success(listOf(stored))
        viewModel.onEvent(CalorieGoalsEvent.Reload)
        advanceUntilIdle()

        viewModel.onEvent(CalorieGoalsEvent.OpenEdit(stored))
        viewModel.onEvent(CalorieGoalsEvent.RequestDelete)

        assertEquals(stored, viewModel.uiState.value.deleteCandidate)
        coVerify(exactly = 0) { repository.deleteGoal(any()) }

        coEvery { repository.deleteGoal(any()) } returns Outcome.Success(Unit)
        viewModel.onEvent(CalorieGoalsEvent.ConfirmDelete)
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.deleteGoal(stored.id) }
        assertNull(viewModel.uiState.value.deleteCandidate)
        assertNull(viewModel.uiState.value.editor)
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun `a failed delete keeps the editor open with the failure`() = runTest(dispatcher) {
        coEvery { repository.getGoals() } returns Outcome.Success(listOf(stored))
        viewModel.onEvent(CalorieGoalsEvent.Reload)
        advanceUntilIdle()

        coEvery { repository.deleteGoal(any()) } returns Outcome.Failure(AuthFailure.Network)

        viewModel.onEvent(CalorieGoalsEvent.OpenEdit(stored))
        viewModel.onEvent(CalorieGoalsEvent.RequestDelete)
        viewModel.onEvent(CalorieGoalsEvent.ConfirmDelete)
        advanceUntilIdle()

        val editor = requireNotNull(viewModel.uiState.value.editor)
        assertEquals(AuthFailure.Network, editor.failure)
        assertTrue(editor.isEditing)
        viewModel.viewModelScope.cancel()
    }
}
