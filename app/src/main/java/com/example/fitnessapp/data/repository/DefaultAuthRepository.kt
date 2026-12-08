package com.example.fitnessapp.data.repository

import com.example.fitnessapp.data.local.SessionStore
import com.example.fitnessapp.data.local.offline.OfflineCache
import com.example.fitnessapp.data.local.offline.runCached
import com.example.fitnessapp.data.network.NetworkMonitor
import com.example.fitnessapp.data.remote.ApiResult
import com.example.fitnessapp.data.remote.api.FitnessApi
import com.example.fitnessapp.data.remote.dto.ChangePasswordRequestDto
import com.example.fitnessapp.data.remote.dto.ForgotPasswordRequestDto
import com.example.fitnessapp.data.remote.dto.GoogleLoginRequestDto
import com.example.fitnessapp.data.remote.dto.LoginRequestDto
import com.example.fitnessapp.data.remote.dto.ProfileRequestDto
import com.example.fitnessapp.data.remote.dto.RegisterRequestDto
import com.example.fitnessapp.data.remote.dto.ResetPasswordRequestDto
import com.example.fitnessapp.data.remote.dto.VerifyResetCodeRequestDto
import com.example.fitnessapp.data.remote.mapper.toDomain
import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.AuthSession
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.model.ProfileUpdate
import com.example.fitnessapp.domain.model.Registration
import com.example.fitnessapp.domain.model.User
import com.example.fitnessapp.domain.model.UserProfile
import com.example.fitnessapp.domain.repository.AuthRepository
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/** How long a sign-out waits for the server to revoke the token. */
private const val LOGOUT_TIMEOUT_MILLIS = 5_000L

internal class DefaultAuthRepository(
    private val api: FitnessApi,
    private val sessionStore: SessionStore,
    private val networkMonitor: NetworkMonitor,
    private val cache: OfflineCache,
) : AuthRepository {

    private val currentUser = MutableStateFlow<User?>(null)

    override suspend fun login(email: String, password: String): Outcome<AuthSession> {
        val outcome = ApiResult.run(map = { it.toDomain() }) {
            api.login(LoginRequestDto(email = email, password = password))
        }
        if (outcome is Outcome.Success) {
            sessionStore.saveToken(outcome.value.token)
            currentUser.value = outcome.value.user
        }
        return outcome
    }

    override suspend fun register(
        name: String,
        email: String,
        password: String,
        passwordConfirmation: String,
    ): Outcome<Registration> = ApiResult.run(map = { it.toDomain() }) {
        api.register(
            RegisterRequestDto(
                name = name,
                email = email,
                password = password,
                passwordConfirmation = passwordConfirmation,
            ),
        )
    }

    override suspend fun loginWithGoogle(idToken: String): Outcome<AuthSession> {
        val outcome = ApiResult.run(map = { it.toDomain() }) {
            api.loginWithGoogle(GoogleLoginRequestDto(idToken = idToken))
        }
        if (outcome is Outcome.Success) {
            sessionStore.saveToken(outcome.value.token)
            currentUser.value = outcome.value.user
        }
        return outcome
    }

    override suspend fun logout() {
        val token = sessionStore.currentToken()
        if (token != null) {
            // Best effort: revoking stops the token outliving the session, but
            // clearing the local session is what actually signs this device out.
            withTimeoutOrNull(LOGOUT_TIMEOUT_MILLIS) {
                ApiResult.run(map = { }) { api.logout("Bearer $token") }
            }
        }

        withContext(NonCancellable) {
            sessionStore.clear()
            currentUser.value = null
        }
    }

    override suspend fun restoreSession(): Outcome<User> {
        val token = sessionStore.currentToken()
            ?: return Outcome.Failure(AuthFailure.Unauthenticated)

        val outcome = runCached(cache, CACHE_CURRENT_USER, map = { it.user.toDomain() }) {
            api.getCurrentUser("Bearer $token")
        }
        when (outcome) {
            is Outcome.Success -> {
                currentUser.value = outcome.value

                // The user endpoint already carries the profile, but the profile
                // endpoint is the authority. A transport failure here must not
                // discard a valid session, so the embedded profile is the fallback.
                when (val profile = getProfile()) {
                    is Outcome.Success -> {
                        val merged = outcome.value.copy(profile = profile.value)
                        currentUser.value = merged
                        return Outcome.Success(merged)
                    }

                    is Outcome.Failure -> if (profile.failure is AuthFailure.Unauthenticated) {
                        sessionStore.clear()
                        currentUser.value = null
                        return Outcome.Failure(profile.failure)
                    }
                }
            }

            is Outcome.Failure -> if (outcome.failure is AuthFailure.Unauthenticated) {
                sessionStore.clear()
                currentUser.value = null
            }
        }
        return outcome
    }

    override suspend fun getProfile(): Outcome<UserProfile?> {
        val token = sessionStore.currentToken()
            ?: return Outcome.Failure(AuthFailure.Unauthenticated)

        val outcome = runCached(cache, CACHE_PROFILE, map = { it.profile?.toDomain() }) {
            api.getProfile("Bearer $token")
        }
        if (outcome is Outcome.Success) {
            currentUser.value = currentUser.value?.copy(profile = outcome.value)
        }
        return outcome
    }

    override suspend fun updateProfile(update: ProfileUpdate): Outcome<UserProfile> {
        if (!networkMonitor.isOnline()) return Outcome.Failure(AuthFailure.Offline)
        val token = sessionStore.currentToken()
            ?: return Outcome.Failure(AuthFailure.Unauthenticated)

        val outcome = ApiResult.run(map = { it.profile?.toDomain() }) {
            api.updateProfile(
                bearerToken = "Bearer $token",
                request = ProfileRequestDto(
                    dateOfBirth = update.dateOfBirth,
                    height = update.height,
                    heightUnit = update.heightUnit.wireValue,
                    weight = update.weight,
                ),
            )
        }
        return when (outcome) {
            is Outcome.Success -> {
                val profile = outcome.value
                    ?: return Outcome.Failure(AuthFailure.Unexpected(null))
                currentUser.value = currentUser.value?.copy(profile = profile)
                // The cached copies of the profile and user are now stale.
                cache.invalidate(CACHE_PROFILE)
                cache.invalidate(CACHE_CURRENT_USER)
                Outcome.Success(profile)
            }

            is Outcome.Failure -> outcome
        }
    }

    override suspend fun forgotPassword(email: String): Outcome<String> {
        if (!networkMonitor.isOnline()) return Outcome.Failure(AuthFailure.Offline)
        return ApiResult.run(map = { it.message }) {
            api.forgotPassword(ForgotPasswordRequestDto(email = email.trim()))
        }
    }

    override suspend fun verifyResetCode(email: String, code: String): Outcome<String> {
        if (!networkMonitor.isOnline()) return Outcome.Failure(AuthFailure.Offline)
        return ApiResult.run(map = { it.message }) {
            api.verifyResetCode(VerifyResetCodeRequestDto(email = email.trim(), code = code.trim()))
        }
    }

    override suspend fun resetPassword(
        email: String,
        code: String,
        password: String,
        passwordConfirmation: String,
    ): Outcome<String> {
        if (!networkMonitor.isOnline()) return Outcome.Failure(AuthFailure.Offline)
        return ApiResult.run(map = { it.message }) {
        api.resetPassword(
            ResetPasswordRequestDto(
                email = email.trim(),
                code = code.trim(),
                password = password,
                passwordConfirmation = passwordConfirmation,
            ),
        )
        }
    }

    override suspend fun changePassword(
        currentPassword: String,
        password: String,
        passwordConfirmation: String,
    ): Outcome<String> {
        if (!networkMonitor.isOnline()) return Outcome.Failure(AuthFailure.Offline)
        val token = sessionStore.currentToken()
            ?: return Outcome.Failure(AuthFailure.Unauthenticated)
        return ApiResult.run(map = { it.message }) {
            api.changePassword(
                bearerToken = "Bearer $token",
                request = ChangePasswordRequestDto(
                    currentPassword = currentPassword,
                    password = password,
                    passwordConfirmation = passwordConfirmation,
                ),
            )
        }
    }

    override fun observeSessionToken(): Flow<String?> = sessionStore.token

    override fun observeCurrentUser(): Flow<User?> = currentUser.asStateFlow()

    private companion object {
        const val CACHE_PROFILE = "profile"
        const val CACHE_CURRENT_USER = "auth/user"
    }
}
