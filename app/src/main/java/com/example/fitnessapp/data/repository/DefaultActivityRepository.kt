package com.example.fitnessapp.data.repository

import com.example.fitnessapp.data.local.SessionStore
import com.example.fitnessapp.data.local.offline.OfflineCache
import com.example.fitnessapp.data.local.offline.PendingActivityQueue
import com.example.fitnessapp.data.network.NetworkMonitor
import com.example.fitnessapp.data.remote.ApiResult
import com.example.fitnessapp.data.remote.api.FitnessApi
import com.example.fitnessapp.data.remote.dto.CreateActivityRequestDto
import com.example.fitnessapp.data.remote.mapper.toDomain
import com.example.fitnessapp.domain.model.ActivityLog
import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.NewActivityLog
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.repository.ActivityRepository
import kotlinx.serialization.json.JsonPrimitive

/** Requests the background worker that replays offline activity logs. */
internal fun interface SyncScheduler {
    fun scheduleActivitySync()
}

/**
 * Activity logging with an offline queue.
 *
 * A create/delete that cannot reach the server is stored in the Room queue and
 * returns success to the UI (the log is not lost); the worker replays it in
 * order once connectivity returns. Reads go through the cached GET layer, which
 * the queue invalidates after every successful replay.
 */
internal class DefaultActivityRepository(
    private val api: FitnessApi,
    private val sessionStore: SessionStore,
    private val networkMonitor: NetworkMonitor,
    private val pendingQueue: PendingActivityQueue,
    private val syncScheduler: SyncScheduler,
    private val cache: OfflineCache,
) : ActivityRepository {

    override suspend fun createActivity(activity: NewActivityLog): Outcome<ActivityLog> {
        val token = sessionStore.currentToken()
            ?: return Outcome.Failure(AuthFailure.Unauthenticated)
        val request = activity.toRequestDto()

        if (!networkMonitor.isOnline()) {
            return enqueueCreate(request, activity)
        }

        return when (val outcome = ApiResult.runRaw { api.createActivity("Bearer $token", request) }) {
            is Outcome.Success -> {
                cache.invalidateAll()
                outcome.value.activity?.toDomain()
                    ?.let { Outcome.Success(it) }
                    ?: Outcome.Failure(AuthFailure.Unexpected(null))
            }

            is Outcome.Failure -> if (outcome.failure is AuthFailure.Network) {
                enqueueCreate(request, activity)
            } else {
                outcome
            }
        }
    }

    override suspend fun deleteActivity(id: Long): Outcome<Unit> {
        val token = sessionStore.currentToken()
            ?: return Outcome.Failure(AuthFailure.Unauthenticated)

        if (!networkMonitor.isOnline()) {
            return enqueueDelete(id)
        }

        return when (val outcome = ApiResult.run(map = { }) { api.deleteActivity("Bearer $token", id) }) {
            is Outcome.Success -> {
                cache.invalidateAll()
                outcome
            }

            is Outcome.Failure -> if (outcome.failure is AuthFailure.Network) {
                enqueueDelete(id)
            } else {
                outcome
            }
        }
    }

    private suspend fun enqueueCreate(
        request: CreateActivityRequestDto,
        activity: NewActivityLog,
    ): Outcome<ActivityLog> {
        pendingQueue.enqueueCreate(request)
        syncScheduler.scheduleActivitySync()
        // The server id and calories arrive when the queue drains; the UI only
        // needs to know the log was accepted.
        return Outcome.Success(
            ActivityLog(
                id = -System.currentTimeMillis(),
                activityDate = activity.activityDate,
                activityType = activity.activityType,
                title = activity.title,
                durationMinutes = activity.durationMinutes,
                caloriesBurned = 0,
                metValue = null,
                intensity = activity.intensity?.wireValue,
            ),
        )
    }

    private suspend fun enqueueDelete(id: Long): Outcome<Unit> {
        pendingQueue.enqueueDelete(id)
        syncScheduler.scheduleActivitySync()
        return Outcome.Success(Unit)
    }
}

private fun NewActivityLog.toRequestDto(): CreateActivityRequestDto = CreateActivityRequestDto(
    activityDate = activityDate,
    activityType = activityType.wireValue,
    title = title,
    durationMinutes = durationMinutes,
    intensity = intensity?.wireValue,
    metadata = metadata?.mapValues { (_, value) -> value.toJsonPrimitive() },
)

private fun String.toJsonPrimitive(): JsonPrimitive {
    val number = toDoubleOrNull()
    return when {
        number != null && !contains('.') -> JsonPrimitive(number.toLong())
        number != null -> JsonPrimitive(number)
        this == "true" || this == "false" -> JsonPrimitive(toBoolean())
        else -> JsonPrimitive(this)
    }
}
