package com.example.fitnessapp.ui.home

import androidx.lifecycle.viewModelScope
import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.CalorieGoalType
import com.example.fitnessapp.domain.model.DailyCalorieSummary
import com.example.fitnessapp.domain.model.GoalDates
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.model.ResolvedGoal
import com.example.fitnessapp.domain.model.User
import com.example.fitnessapp.data.local.HomeWelcomeStore
import com.example.fitnessapp.data.local.RoutineCompletionStore
import com.example.fitnessapp.domain.repository.AuthRepository
import com.example.fitnessapp.domain.repository.GoalRepository
import com.example.fitnessapp.domain.repository.NotificationRepository
import com.example.fitnessapp.domain.repository.RoutineRepository
import com.example.fitnessapp.domain.usecase.CreateActivityUseCase
import com.example.fitnessapp.domain.usecase.CreateRoutineItemUseCase
import com.example.fitnessapp.domain.usecase.DeleteActivityUseCase
import com.example.fitnessapp.domain.usecase.GetDailyCaloriesUseCase
import com.example.fitnessapp.domain.usecase.GetRoutineItemsUseCase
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val authRepository = mockk<AuthRepository>(relaxed = true)
    private val goalRepository = mockk<GoalRepository>()
    private val routineRepository = mockk<RoutineRepository>(relaxed = true)
    private val createActivityUseCase = mockk<CreateActivityUseCase>(relaxed = true)
    private val deleteActivityUseCase = mockk<DeleteActivityUseCase>(relaxed = true)
    private val routineCompletionStore = mockk<RoutineCompletionStore>(relaxed = true)
    private val notificationRepository = mockk<NotificationRepository>(relaxed = true)
    private val homeWelcomeStore = mockk<HomeWelcomeStore>(relaxed = true)
    private lateinit var viewModel: HomeViewModel

    private val user = User(
        id = 1,
        name = "Maya Lin",
        email = "maya.lin@kinetic.run",
        avatarUrl = null,
        emailVerified = true,
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        every { authRepository.observeCurrentUser() } returns MutableStateFlow(user)
        coEvery { authRepository.getProfile() } returns Outcome.Success(null)
        coEvery { routineRepository.getRoutineItems(any()) } returns Outcome.Success(emptyList())
        coEvery { routineCompletionStore.doneEntriesForDate(any()) } returns emptyMap()
        every { notificationRepository.observeUnreadCount() } returns MutableStateFlow(0)
        coEvery { notificationRepository.refresh() } returns Outcome.Success(Unit)
        coEvery { homeWelcomeStore.lastShownDate() } returns null
        viewModel = HomeViewModel(
            authRepository,
            GetDailyCaloriesUseCase(goalRepository),
            GetRoutineItemsUseCase(routineRepository),
            CreateRoutineItemUseCase(routineRepository),
            createActivityUseCase,
            deleteActivityUseCase,
            routineCompletionStore,
            notificationRepository,
            homeWelcomeStore,
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `reload publishes today's burn total and sorted goals`() = runTest(dispatcher) {
        coEvery { goalRepository.getDailySummary(any()) } returns Outcome.Success(
            DailyCalorieSummary(
                date = "2026-12-05",
                totalCaloriesBurned = 2450,
                goals = listOf(
                    ResolvedGoal(2, 4000, CalorieGoalType.Weekday, achieved = false),
                    ResolvedGoal(1, 3000, CalorieGoalType.SpecificDate, achieved = false),
                ),
            ),
        )

        viewModel.reload()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(user, state.user)
        assertEquals(2450, state.burnedCalories)
        assertEquals(listOf(3000, 4000), state.goals.map { it.targetCalories })
        assertEquals(3000, state.primaryGoal?.targetCalories)
        assertFalse(state.isLoading)
        assertNull(state.failure)
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun `a failed reload keeps the previous summary and reports the failure`() = runTest(dispatcher) {
        coEvery { goalRepository.getDailySummary(any()) } returns Outcome.Success(
            DailyCalorieSummary(
                date = "2026-12-05",
                totalCaloriesBurned = 1200,
                goals = emptyList(),
            ),
        )
        viewModel.reload()
        advanceUntilIdle()

        coEvery { goalRepository.getDailySummary(any()) } returns Outcome.Failure(AuthFailure.Network)
        viewModel.reload()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(1200, state.burnedCalories)
        assertEquals(AuthFailure.Network, state.failure)
        assertFalse(state.isLoading)
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun `no goals means no primary target`() = runTest(dispatcher) {
        coEvery { goalRepository.getDailySummary(any()) } returns Outcome.Success(
            DailyCalorieSummary(
                date = "2026-12-05",
                totalCaloriesBurned = 800,
                goals = emptyList(),
            ),
        )

        viewModel.reload()
        advanceUntilIdle()

        assertEquals(800, viewModel.uiState.value.burnedCalories)
        assertNull(viewModel.uiState.value.primaryGoal)
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun `welcome toast shows the kcal left for today`() = runTest(dispatcher) {
        coEvery { goalRepository.getDailySummary(any()) } returns Outcome.Success(
            DailyCalorieSummary(
                date = "2026-12-05",
                totalCaloriesBurned = 700,
                goals = listOf(ResolvedGoal(2, 3000, CalorieGoalType.Default, achieved = false)),
            ),
        )

        viewModel.reload()
        advanceUntilIdle()

        assertEquals(HomeWelcomeToast.Remaining(kcalLeft = 2300), viewModel.uiState.value.welcomeToast)
        coVerify(exactly = 1) { homeWelcomeStore.markShown(any()) }
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun `welcome toast celebrates a met goal`() = runTest(dispatcher) {
        coEvery { goalRepository.getDailySummary(any()) } returns Outcome.Success(
            DailyCalorieSummary(
                date = "2026-12-05",
                totalCaloriesBurned = 2500,
                goals = listOf(ResolvedGoal(1, 2000, CalorieGoalType.Default, achieved = true)),
            ),
        )

        viewModel.reload()
        advanceUntilIdle()

        assertEquals(HomeWelcomeToast.GoalMet, viewModel.uiState.value.welcomeToast)
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun `welcome toast nudges when no goal is set today`() = runTest(dispatcher) {
        coEvery { goalRepository.getDailySummary(any()) } returns Outcome.Success(
            DailyCalorieSummary(date = "2026-12-05", totalCaloriesBurned = 0, goals = emptyList()),
        )

        viewModel.reload()
        advanceUntilIdle()

        assertEquals(HomeWelcomeToast.NoGoal, viewModel.uiState.value.welcomeToast)
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun `welcome toast does not repeat on the same day`() = runTest(dispatcher) {
        coEvery { homeWelcomeStore.lastShownDate() } returns GoalDates.today()
        coEvery { goalRepository.getDailySummary(any()) } returns Outcome.Success(
            DailyCalorieSummary(
                date = "2026-12-05",
                totalCaloriesBurned = 700,
                goals = listOf(ResolvedGoal(1, 2000, CalorieGoalType.Default, achieved = false)),
            ),
        )

        viewModel.reload()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.welcomeToast)
        viewModel.viewModelScope.cancel()
    }
}
