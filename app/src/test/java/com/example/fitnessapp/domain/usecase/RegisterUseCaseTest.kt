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

class RegisterUseCaseTest {

    @Test
    fun `invalid input reports all field errors`() = runTest {
        val repo = FakeAuthRepository()
        val useCase = RegisterUseCase(repo)

        val result = useCase(
            name = "",
            email = "bad",
            password = "weak",
            passwordConfirmation = "different",
        )

        val failure = (result as Outcome.Failure).failure as AuthFailure.InvalidInput
        assertEquals(
            setOf(AuthField.Name, AuthField.Email, AuthField.Password, AuthField.PasswordConfirmation),
            failure.errors.keys,
        )
        assertEquals(0, repo.registerCalls)
    }

    @Test
    fun `valid input is trimmed normalised and delegated`() = runTest {
        val repo = FakeAuthRepository()
        val useCase = RegisterUseCase(repo)

        val result = useCase(
            name = "  Maya Lin  ",
            email = "  Maya@Example.COM ",
            password = "Password123",
            passwordConfirmation = "Password123",
        )

        assertTrue(result is Outcome.Success)
        assertEquals("Maya Lin", repo.lastName)
        assertEquals("maya@example.com", repo.lastEmail)
    }

    private class FakeAuthRepository : AuthRepository {
        var registerCalls: Int = 0
        var lastName: String? = null
        var lastEmail: String? = null

        override suspend fun login(email: String, password: String): Outcome<AuthSession> =
            error("unused")

        override suspend fun register(
            name: String,
            email: String,
            password: String,
            passwordConfirmation: String,
        ): Outcome<Registration> {
            registerCalls++
            lastName = name
            lastEmail = email
            return Outcome.Success(
                Registration(
                    user = User(1, name, email, null, false),
                    message = "Account created. Check your email to verify your address.",
                ),
            )
        }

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
