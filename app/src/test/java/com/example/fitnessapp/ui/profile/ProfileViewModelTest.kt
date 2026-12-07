package com.example.fitnessapp.ui.profile

import androidx.lifecycle.viewModelScope
import app.cash.turbine.test
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.model.User
import com.example.fitnessapp.domain.repository.AuthRepository
import com.example.fitnessapp.domain.repository.NotificationRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val repository = mockk<AuthRepository>(relaxed = true)
    private val notificationRepository = mockk<NotificationRepository>(relaxed = true)

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        every { repository.observeCurrentUser() } returns MutableStateFlow<User?>(null)
        coEvery { repository.getProfile() } returns Outcome.Success(null)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `logout signs out once and emits logged out`() = runTest(dispatcher) {
        val viewModel = ProfileViewModel(repository, notificationRepository)

        viewModel.effects.test {
            viewModel.logout()

            assertEquals(ProfileEffect.LoggedOut, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 1) { repository.logout() }
        assertTrue(viewModel.uiState.value.isLoggingOut)
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun `a second tap while signing out is ignored`() = runTest(dispatcher) {
        coEvery { repository.logout() } coAnswers { delay(500) }
        val viewModel = ProfileViewModel(repository, notificationRepository)

        viewModel.logout()
        viewModel.logout()
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.logout() }
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun `the page keeps the last user while signing out`() = runTest(dispatcher) {
        val user = User(
            id = 1,
            name = "Maya Lin",
            email = "maya.lin@kinetic.run",
            avatarUrl = null,
            emailVerified = true,
        )
        val users = MutableStateFlow<User?>(user)
        every { repository.observeCurrentUser() } returns users
        coEvery { repository.logout() } coAnswers { users.value = null }

        val viewModel = ProfileViewModel(repository, notificationRepository)
        advanceUntilIdle()
        assertEquals(user, viewModel.uiState.value.user)

        viewModel.logout()
        advanceUntilIdle()

        assertEquals(user, viewModel.uiState.value.user)
        viewModel.viewModelScope.cancel()
    }
}
