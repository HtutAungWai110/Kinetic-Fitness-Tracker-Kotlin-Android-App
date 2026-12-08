package com.example.fitnessapp.data.sync

import com.example.fitnessapp.data.local.SessionStore
import com.example.fitnessapp.data.local.offline.OfflineCache
import com.example.fitnessapp.data.local.offline.PendingActivityOpEntity
import com.example.fitnessapp.data.local.offline.PendingActivityQueue
import com.example.fitnessapp.data.remote.ApiResult
import com.example.fitnessapp.data.remote.api.FitnessApi
import com.example.fitnessapp.data.remote.dto.CreateActivityRequestDto
import com.example.fitnessapp.data.remote.fitnessJson
import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.Outcome

/** What the worker should do after a drain attempt. */
internal enum class SyncResult {
    /** Queue empty. */
    Done,

    /** Network still down (or another transient failure): retry with backoff. */
    Retry,

    /** Session gone: nothing can be sent until the user logs in again. */
    SignedOut,
}

/**
 * Replays the pending activity queue one operation at a time, oldest first.
 *
 * Kept separate from the [ActivitySyncWorker] so it can be unit tested with
 * fakes. A successful op invalidates the cached GETs (the server numbers and
 * summaries are now stale); an op the server rejects as invalid is dropped so
 * it can never block the queue forever.
 */
internal class ActivitySyncEngine(
    private val api: FitnessApi,
    private val sessionStore: SessionStore,
    private val queue: PendingActivityQueue,
    private val cache: OfflineCache,
) {

    suspend fun drain(): SyncResult {
        val token = sessionStore.currentToken() ?: return SyncResult.SignedOut
        val bearer = "Bearer $token"

        while (true) {
            val op = queue.peek() ?: return SyncResult.Done
            val outcome = execute(op, bearer)
            when (outcome) {
                is Outcome.Success -> {
                    queue.remove(op.id)
                    cache.invalidateAll()
                }

                is Outcome.Failure -> when (outcome.failure) {
                    AuthFailure.Network -> return SyncResult.Retry
                    AuthFailure.Unauthenticated -> return SyncResult.SignedOut
                    // Permanently rejected (validation, 404, ...): drop it.
                    else -> queue.remove(op.id)
                }
            }
        }
    }

    private suspend fun execute(
        op: PendingActivityOpEntity,
        bearer: String,
    ): Outcome<Unit> = when (op.operation) {
        PendingActivityOpEntity.OPERATION_CREATE -> {
            val request = runCatching {
                fitnessJson.decodeFromString(CreateActivityRequestDto.serializer(), op.payload)
            }.getOrNull()
            if (request == null) {
                Outcome.Success(Unit)
            } else {
                ApiResult.run(map = { }) { api.createActivity(bearer, request) }
            }
        }

        PendingActivityOpEntity.OPERATION_DELETE -> {
            val id = op.remoteActivityId
            if (id == null) {
                Outcome.Success(Unit)
            } else {
                ApiResult.run(map = { }) { api.deleteActivity(bearer, id) }
            }
        }

        else -> Outcome.Success(Unit)
    }
}
