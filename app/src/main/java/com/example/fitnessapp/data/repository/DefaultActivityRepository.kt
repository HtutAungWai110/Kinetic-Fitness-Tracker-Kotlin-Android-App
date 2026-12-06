package com.example.fitnessapp.data.repository

import com.example.fitnessapp.data.local.SessionStore
import com.example.fitnessapp.data.remote.ApiResult
import com.example.fitnessapp.data.remote.api.FitnessApi
import com.example.fitnessapp.data.remote.dto.CreateActivityRequestDto
import com.example.fitnessapp.data.remote.mapper.toDomain
import com.example.fitnessapp.domain.model.ActivityLog
import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.NewActivityLog
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.repository.ActivityRepository

internal class DefaultActivityRepository(
    private val api: FitnessApi,
    private val sessionStore: SessionStore,
) : ActivityRepository {

    override suspend fun createActivity(activity: NewActivityLog): Outcome<ActivityLog> {
        val token = sessionStore.currentToken()
            ?: return Outcome.Failure(AuthFailure.Unauthenticated)

        val outcome = ApiResult.run(map = { body -> body.activity?.toDomain() }) {
            api.createActivity(
                bearerToken = "Bearer $token",
                request = CreateActivityRequestDto(
                    activityDate = activity.activityDate,
                    activityType = activity.activityType.wireValue,
                    title = activity.title,
                    durationMinutes = activity.durationMinutes,
                    intensity = activity.intensity?.wireValue,
                    metadata = activity.metadata?.mapValues { (_, v) ->
                        val num = v.toDoubleOrNull()
                        when {
                            num != null && !v.contains('.') -> kotlinx.serialization.json.JsonPrimitive(num.toLong())
                            num != null -> kotlinx.serialization.json.JsonPrimitive(num)
                            v == "true" || v == "false" -> kotlinx.serialization.json.JsonPrimitive(v.toBoolean())
                            else -> kotlinx.serialization.json.JsonPrimitive(v)
                        }
                    },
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

    override suspend fun deleteActivity(id: Long): Outcome<Unit> {
        val token = sessionStore.currentToken()
            ?: return Outcome.Failure(AuthFailure.Unauthenticated)

        return ApiResult.run(map = { }) {
            api.deleteActivity("Bearer $token", id)
        }
    }
}
