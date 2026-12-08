package com.example.fitnessapp.data.repository

import com.example.fitnessapp.data.local.SessionStore
import com.example.fitnessapp.data.local.offline.OfflineCache
import com.example.fitnessapp.data.local.offline.runCached
import com.example.fitnessapp.data.remote.ApiResult
import com.example.fitnessapp.data.remote.api.FitnessApi
import com.example.fitnessapp.data.remote.mapper.toDomain
import com.example.fitnessapp.data.remote.mapper.toDto
import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.NewRoutineItem
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.model.RoutineItem
import com.example.fitnessapp.domain.repository.RoutineRepository

internal class DefaultRoutineRepository(
    private val api: FitnessApi,
    private val sessionStore: SessionStore,
    private val cache: OfflineCache,
) : RoutineRepository {

    override suspend fun getRoutineItems(dayOfWeek: Int?): Outcome<List<RoutineItem>> {
        val token = sessionStore.currentToken() ?: return Outcome.Failure(AuthFailure.Unauthenticated)
        return runCached(
            cache,
            "routines/${dayOfWeek ?: "all"}",
            map = { it.routineItems.mapNotNull { dto -> dto.toDomain() } },
        ) {
            api.getRoutineItems(bearerToken = "Bearer $token", dayOfWeek = dayOfWeek)
        }
    }

    override suspend fun createRoutineItem(item: NewRoutineItem): Outcome<RoutineItem> {
        val token = sessionStore.currentToken() ?: return Outcome.Failure(AuthFailure.Unauthenticated)
        val outcome = ApiResult.run(map = { it.routineItem?.toDomain() }) {
            api.createRoutineItem(bearerToken = "Bearer $token", request = item.toDto())
        }
        return when (outcome) {
            is Outcome.Success -> outcome.value?.let { Outcome.Success(it) } ?: Outcome.Failure(AuthFailure.Unexpected(null))
            is Outcome.Failure -> outcome
        }
    }

    override suspend fun updateRoutineItem(id: Long, item: NewRoutineItem): Outcome<RoutineItem> {
        val token = sessionStore.currentToken() ?: return Outcome.Failure(AuthFailure.Unauthenticated)
        val outcome = ApiResult.run(map = { it.routineItem?.toDomain() }) {
            api.updateRoutineItem(bearerToken = "Bearer $token", id = id, request = item.toDto())
        }
        return when (outcome) {
            is Outcome.Success -> outcome.value?.let { Outcome.Success(it) } ?: Outcome.Failure(AuthFailure.Unexpected(null))
            is Outcome.Failure -> outcome
        }
    }

    override suspend fun deleteRoutineItem(id: Long): Outcome<Unit> {
        val token = sessionStore.currentToken() ?: return Outcome.Failure(AuthFailure.Unauthenticated)
        return when (val outcome = ApiResult.run(map = { Unit }) {
            api.deleteRoutineItem(bearerToken = "Bearer $token", id = id)
        }) {
            is Outcome.Success -> Outcome.Success(Unit)
            is Outcome.Failure -> outcome
        }
    }
}
