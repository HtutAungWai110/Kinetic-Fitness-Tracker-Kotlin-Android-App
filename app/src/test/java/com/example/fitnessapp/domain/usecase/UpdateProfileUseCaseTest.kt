package com.example.fitnessapp.domain.usecase

import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.AuthSession
import com.example.fitnessapp.domain.model.HeightUnit
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.model.ProfileField
import com.example.fitnessapp.domain.model.ProfileFieldError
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

class UpdateProfileUseCaseTest {

    @Test
    fun `missing values report every field error before repository call`() = runTest {
        val repo = FakeAuthRepository()
        val useCase = UpdateProfileUseCase(repo)

        val result = useCase(
            dateOfBirth = "",
            height = "",
            heightUnit = HeightUnit.Centimetres,
            weight = "",
        )

        val failure = (result as Outcome.Failure).failure as AuthFailure.InvalidProfileInput
        assertEquals(
            mapOf(
                ProfileField.DateOfBirth to ProfileFieldError.DateRequired,
                ProfileField.Height to ProfileFieldError.HeightRequired,
                ProfileField.Weight to ProfileFieldError.WeightRequired,
            ),
            failure.errors,
        )
        assertEquals(0, repo.updateCalls)
    }

    @Test
    fun `invalid date ranges and numbers are rejected locally`() = runTest {
        val repo = FakeAuthRepository()
        val useCase = UpdateProfileUseCase(repo)

        val future = useCase("2999-01-01", "175", HeightUnit.Centimetres, "72")
        assertEquals(
            ProfileFieldError.DateInFuture,
            (future as Outcome.Failure).failure
                .let { it as AuthFailure.InvalidProfileInput }
                .errors[ProfileField.DateOfBirth],
        )

        val tooOld = useCase("1800-01-01", "175", HeightUnit.Centimetres, "72")
        assertEquals(
            ProfileFieldError.DateTooOld,
            (tooOld as Outcome.Failure).failure
                .let { it as AuthFailure.InvalidProfileInput }
                .errors[ProfileField.DateOfBirth],
        )

        val badHeight = useCase("1995-06-15", "5", HeightUnit.Centimetres, "72")
        assertEquals(
            ProfileFieldError.HeightOutOfRangeCm,
            (badHeight as Outcome.Failure).failure
                .let { it as AuthFailure.InvalidProfileInput }
                .errors[ProfileField.Height],
        )

        val badWeight = useCase("1995-06-15", "175", HeightUnit.Centimetres, "900")
        assertEquals(
            ProfileFieldError.WeightOutOfRange,
            (badWeight as Outcome.Failure).failure
                .let { it as AuthFailure.InvalidProfileInput }
                .errors[ProfileField.Weight],
        )
        assertEquals(0, repo.updateCalls)
    }

    @Test
    fun `valid input is trimmed parsed and delegated`() = runTest {
        val repo = FakeAuthRepository()
        val useCase = UpdateProfileUseCase(repo)

        val result = useCase(
            dateOfBirth = " 1995-06-15 ",
            height = "175.5",
            heightUnit = HeightUnit.Centimetres,
            weight = " 72.4 ",
        )

        assertTrue(result is Outcome.Success)
        assertEquals(
            ProfileUpdate(
                dateOfBirth = "1995-06-15",
                height = 175.5,
                heightUnit = HeightUnit.Centimetres,
                weight = 72.4,
            ),
            repo.lastUpdate,
        )
    }

    private class FakeAuthRepository : AuthRepository {
        var updateCalls: Int = 0
        var lastUpdate: ProfileUpdate? = null

        override suspend fun login(email: String, password: String): Outcome<AuthSession> =
            error("unused")

        override suspend fun register(
            name: String,
            email: String,
            password: String,
            passwordConfirmation: String,
        ): Outcome<Registration> = error("unused")

        override suspend fun loginWithGoogle(idToken: String): Outcome<AuthSession> =
            error("unused")

        override suspend fun logout() = Unit

        override suspend fun restoreSession(): Outcome<User> = error("unused")

        override suspend fun getProfile(): Outcome<UserProfile?> = error("unused")

        override suspend fun updateProfile(update: ProfileUpdate): Outcome<UserProfile> {
            updateCalls++
            lastUpdate = update
            return Outcome.Success(
                UserProfile(
                    dateOfBirth = update.dateOfBirth,
                    age = 30,
                    height = update.height,
                    heightUnit = update.heightUnit,
                    weight = update.weight,
                ),
            )
        }

        override suspend fun forgotPassword(email: String): Outcome<String> = error("unused")

        override suspend fun verifyResetCode(email: String, code: String): Outcome<String> = error("unused")

        override suspend fun resetPassword(email: String, code: String, password: String, passwordConfirmation: String): Outcome<String> = error("unused")

        override suspend fun changePassword(currentPassword: String, password: String, passwordConfirmation: String): Outcome<String> = error("unused")

        override fun observeSessionToken(): Flow<String?> = emptyFlow()

        override fun observeCurrentUser(): Flow<User?> = emptyFlow()
    }
}
