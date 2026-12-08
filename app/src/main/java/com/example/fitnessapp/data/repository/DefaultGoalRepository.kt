package com.example.fitnessapp.data.repository

import com.example.fitnessapp.data.local.SessionStore
import com.example.fitnessapp.data.local.offline.OfflineCache
import com.example.fitnessapp.data.local.offline.runCached
import com.example.fitnessapp.data.network.NetworkMonitor
import com.example.fitnessapp.data.remote.ApiResult
import com.example.fitnessapp.data.remote.api.FitnessApi
import com.example.fitnessapp.data.remote.dto.CreateGoalRequestDto
import com.example.fitnessapp.data.remote.dto.UpdateGoalRequestDto
import com.example.fitnessapp.data.remote.mapper.toDomain
import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.CalorieGoal
import com.example.fitnessapp.domain.model.DailyCalorieSummary
import com.example.fitnessapp.domain.model.NewCalorieGoal
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.model.UpdateCalorieGoal
import com.example.fitnessapp.domain.repository.GoalRepository

/**
 * Calorie goals over the Laravel API.
 *
 * The bearer token comes from the same [SessionStore] the auth repository uses;
 * a missing token is reported as [AuthFailure.Unauthenticated] so the app can
 * send the user back to Login.
 */
internal class DefaultGoalRepository(
    private val api: FitnessApi,
    private val sessionStore: SessionStore,
    private val networkMonitor: NetworkMonitor,
    private val cache: OfflineCache,
) : GoalRepository {

    override suspend fun getGoals(): Outcome<List<CalorieGoal>> {
        val token = sessionStore.currentToken()
            ?: return Outcome.Failure(AuthFailure.Unauthenticated)

        return runCached(cache, "goals", map = { body -> body.goals.mapNotNull { it.toDomain() } }) {
            api.getGoals("Bearer $token")
        }
    }

    override suspend fun createGoal(goal: NewCalorieGoal): Outcome<CalorieGoal> {
        if (!networkMonitor.isOnline()) return Outcome.Failure(AuthFailure.Offline)
        val token = sessionStore.currentToken()
            ?: return Outcome.Failure(AuthFailure.Unauthenticated)

        val outcome = ApiResult.run(map = { body -> body.goal?.toDomain() }) {
            api.createGoal(
                bearerToken = "Bearer $token",
                request = CreateGoalRequestDto(
                    goalType = goal.type.wireValue,
                    dayOfWeek = goal.dayOfWeek,
                    specificDate = goal.specificDate,
                    calorieTarget = goal.calorieTarget,
                    effectiveFrom = goal.effectiveFrom,
                ),
            )
        }
        return when (outcome) {
            is Outcome.Success -> outcome.value
                ?.let { Outcome.Success(it) }
                ?: Outcome.Failure(AuthFailure.Unexpected(null))

            is Outcome.Failure -> outcome
        }
    }

    override suspend fun updateGoal(id: Long, goal: UpdateCalorieGoal): Outcome<CalorieGoal> {
        if (!networkMonitor.isOnline()) return Outcome.Failure(AuthFailure.Offline)
        val token = sessionStore.currentToken()
            ?: return Outcome.Failure(AuthFailure.Unauthenticated)

        val outcome = ApiResult.run(map = { body -> body.goal?.toDomain() }) {
            api.updateGoal(
                bearerToken = "Bearer $token",
                id = id,
                request = UpdateGoalRequestDto(
                    calorieTarget = goal.calorieTarget,
                    effectiveFrom = goal.effectiveFrom,
                    effectiveTo = goal.effectiveTo,
                ),
            )
        }
        return when (outcome) {
            is Outcome.Success -> outcome.value
                ?.let { Outcome.Success(it) }
                ?: Outcome.Failure(AuthFailure.Unexpected(null))

            is Outcome.Failure -> outcome
        }
    }

    override suspend fun deleteGoal(id: Long): Outcome<Unit> {
        val token = sessionStore.currentToken()
            ?: return Outcome.Failure(AuthFailure.Unauthenticated)

        return ApiResult.run(map = { }) {
            api.deleteGoal("Bearer $token", id)
        }
    }

    override suspend fun getDailySummary(date: String): Outcome<DailyCalorieSummary> {
        val token = sessionStore.currentToken()
            ?: return Outcome.Failure(AuthFailure.Unauthenticated)

        return runCached(cache, "analytics/$date",
            map = { body ->
                body.days.firstOrNull()?.toDomain(date)
                    ?: DailyCalorieSummary(
                        date = date,
                        totalCaloriesBurned = 0,
                        goals = emptyList(),
                    )
            },
        ) {
            api.getDailyAnalytics(
                bearerToken = "Bearer $token",
                startDate = date,
                endDate = date,
            )
        }
    }
}
