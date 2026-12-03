package com.example.fitnessapp.data.repository

import com.example.fitnessapp.data.local.SessionStore
import com.example.fitnessapp.data.remote.ApiResult
import com.example.fitnessapp.data.remote.api.FitnessApi
import com.example.fitnessapp.data.remote.dto.GoogleLoginRequestDto
import com.example.fitnessapp.data.remote.dto.LoginRequestDto
import com.example.fitnessapp.data.remote.dto.RegisterRequestDto
import com.example.fitnessapp.data.remote.mapper.toDomain
import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.AuthSession
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.model.Registration
import com.example.fitnessapp.domain.model.User
import com.example.fitnessapp.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class DefaultAuthRepository(
    private val api: FitnessApi,
    private val sessionStore: SessionStore,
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

    override suspend fun restoreSession(): Outcome<User> {
        val token = sessionStore.currentToken()
            ?: return Outcome.Failure(AuthFailure.Unauthenticated)

        val outcome = ApiResult.run(map = { it.user.toDomain() }) {
            api.getCurrentUser("Bearer $token")
        }
        when (outcome) {
            is Outcome.Success -> currentUser.value = outcome.value
            is Outcome.Failure -> if (outcome.failure is AuthFailure.Unauthenticated) {
                sessionStore.clear()
                currentUser.value = null
            }
        }
        return outcome
    }

    override fun observeSessionToken(): Flow<String?> = sessionStore.token

    override fun observeCurrentUser(): Flow<User?> = currentUser.asStateFlow()
}
