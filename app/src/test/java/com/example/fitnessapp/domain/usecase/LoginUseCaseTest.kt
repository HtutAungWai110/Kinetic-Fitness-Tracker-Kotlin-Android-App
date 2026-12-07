package com.example.fitnessapp.domain.usecase

import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.AuthField
import com.example.fitnessapp.domain.model.AuthSession
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.model.ProfileUpdate
import com.example.fitnessapp.domain.model.Registration
import com.example.fitnessapp.domain.model.User
import com.example.fitnessapp.domain.model.UserProfile
import com.example.fitnessapp.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginUseCaseTest {

    @Test
    fun `invalid input is rejected before repository call`() = runTest {
        val repo = FakeAuthRepository()
        val useCase = LoginUseCase(repo)

        val result = useCase(email = "bad-email", password = "")

        val failure = (result as Outcome.Failure).failure as AuthFailure.InvalidInput
        assertEquals(setOf(AuthField.Email, AuthField.Password), failure.errors.keys)
        assertEquals(0, repo.loginCalls)
    }

    @Test
    fun `valid input is normalised and delegated`() = runTest {
        val repo = FakeAuthRepository()
        val useCase = LoginUseCase(repo)

        val result = useCase(email = "  Maya@Example.COM ", password = "Password123")

        assertTrue(result is Outcome.Success)
        assertEquals("maya@example.com", repo.lastLoginEmail)
        assertEquals("Password123", repo.lastLoginPassword)
    }

    private class FakeAuthRepository : AuthRepository {
        var loginCalls: Int = 0
        var lastLoginEmail: String? = null
        var lastLoginPassword: String? = null

        override suspend fun login(email: String, password: String): Outcome<AuthSession> {
            loginCalls++
            lastLoginEmail = email
            lastLoginPassword = password
            return Outcome.Success(
                AuthSession(
                    user = User(1, "Maya", email, null, true),
                    token = "token",
                ),
            )
        }

        override suspend fun register(
            name: String,
            email: String,
            password: String,
            passwordConfirmation: String,
        ): Outcome<Registration> = error("unused")

        override suspend fun loginWithGoogle(idToken: String): Outcome<AuthSession> = error("unused")

        override suspend fun logout() = Unit

        override suspend fun restoreSession(): Outcome<User> = error("unused")

        override suspend fun getProfile(): Outcome<UserProfile?> = error("unused")

        override suspend fun updateProfile(update: ProfileUpdate): Outcome<UserProfile> =
            error("unused")

        override suspend fun forgotPassword(email: String): Outcome<String> = error("unused")

        override suspend fun verifyResetCode(email: String, code: String): Outcome<String> = error("unused")

        override suspend fun resetPassword(email: String, code: String, password: String, passwordConfirmation: String): Outcome<String> = error("unused")

        override suspend fun changePassword(currentPassword: String, password: String, passwordConfirmation: String): Outcome<String> = error("unused")

        override fun observeSessionToken(): Flow<String?> = emptyFlow()

        override fun observeCurrentUser(): Flow<User?> = emptyFlow()
    }
}
