package com.example.fitnessapp.data.repository

import com.example.fitnessapp.data.local.FcmTokenStore
import com.example.fitnessapp.data.local.NotificationsStore
import com.example.fitnessapp.data.local.SessionStore
import com.example.fitnessapp.data.local.StoredNotification
import com.example.fitnessapp.data.local.offline.OfflineCache
import com.example.fitnessapp.data.local.offline.runCached
import com.example.fitnessapp.data.remote.ApiResult
import com.example.fitnessapp.data.remote.api.FitnessApi
import com.example.fitnessapp.data.remote.dto.NotificationDto
import com.example.fitnessapp.data.remote.dto.RegisterPushTokenRequestDto
import com.example.fitnessapp.data.remote.dto.RemovePushTokenRequestDto
import com.example.fitnessapp.domain.model.AppNotification
import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.Outcome
import com.example.fitnessapp.domain.repository.NotificationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** How many notifications the local cache keeps. */
internal const val MAX_SAVED_NOTIFICATIONS = 100

/**
 * Server is the authority for "read"; the local store keeps every notification
 * the app has seen (read or not) so the list survives marking them read, and
 * feeds the bell badge with the unread subset.
 */
internal class DefaultNotificationRepository(
    private val api: FitnessApi,
    private val sessionStore: SessionStore,
    private val store: NotificationsStore,
    private val fcmTokenStore: FcmTokenStore,
    private val cache: OfflineCache,
) : NotificationRepository {

    override fun observeNotifications(): Flow<List<AppNotification>> =
        store.saved.map { saved -> saved.map { it.toDomain() } }

    override fun observeUnreadCount(): Flow<Int> =
        observeNotifications().map { notifications -> notifications.count { !it.isRead } }

    override suspend fun refresh(): Outcome<Unit> {
        val token = sessionStore.currentToken()
            ?: return Outcome.Failure(AuthFailure.Unauthenticated)

        return when (
            val outcome = runCached(cache, "notifications", map = { it.data }) {
                api.getNotifications(bearerToken = "Bearer $token", unread = 1)
            }
        ) {
            is Outcome.Success -> {
                // The API only returns unread rows. Merge them with the cache,
                // which also holds rows already read, so nothing disappears
                // just because it was marked read on the server.
                store.replace(mergeNotifications(store.current(), outcome.value.map { it.toStored() }))
                Outcome.Success(Unit)
            }

            is Outcome.Failure -> outcome
        }
    }

    override suspend fun markRead(id: Long): Outcome<Unit> {
        val token = sessionStore.currentToken()
            ?: return Outcome.Failure(AuthFailure.Unauthenticated)

        return when (
            val outcome = ApiResult.run(map = { }) {
                api.markNotificationRead(bearerToken = "Bearer $token", id = id)
            }
        ) {
            is Outcome.Success -> {
                // Kept locally as read: the row is history now, not gone.
                store.markRead(id)
                Outcome.Success(Unit)
            }

            is Outcome.Failure -> outcome
        }
    }

    override suspend fun markAllRead(): Outcome<Unit> {
        val token = sessionStore.currentToken()
            ?: return Outcome.Failure(AuthFailure.Unauthenticated)

        return when (
            val outcome = ApiResult.run(map = { }) {
                api.markAllNotificationsRead(bearerToken = "Bearer $token")
            }
        ) {
            is Outcome.Success -> {
                store.markAllRead()
                Outcome.Success(Unit)
            }

            is Outcome.Failure -> outcome
        }
    }

    override suspend fun saveIncoming(notification: AppNotification) {
        store.upsert(notification.toStored())
    }

    override suspend fun registerPushToken(): Outcome<Unit> {
        val token = sessionStore.currentToken()
            ?: return Outcome.Success(Unit)
        val fcmToken = fcmTokenStore.currentToken()
            ?: return Outcome.Success(Unit)

        return when (
            val outcome = ApiResult.run(map = { }) {
                api.registerPushToken(
                    bearerToken = "Bearer $token",
                    request = RegisterPushTokenRequestDto(
                        token = fcmToken,
                        platform = "android",
                        deviceId = fcmTokenStore.deviceId(),
                    ),
                )
            }
        ) {
            is Outcome.Success -> Outcome.Success(Unit)
            is Outcome.Failure -> outcome
        }
    }

    override suspend fun unregisterPushToken(): Outcome<Unit> {
        val token = sessionStore.currentToken()
            ?: return Outcome.Success(Unit)
        val fcmToken = fcmTokenStore.currentToken()
            ?: return Outcome.Success(Unit)

        return when (
            val outcome = ApiResult.run(map = { }) {
                api.removePushToken(
                    bearerToken = "Bearer $token",
                    request = RemovePushTokenRequestDto(token = fcmToken),
                )
            }
        ) {
            is Outcome.Success -> Outcome.Success(Unit)
            is Outcome.Failure -> outcome
        }
    }

    override suspend fun clearCache() {
        store.clear()
    }
}

/**
 * Union of cached and freshly fetched rows, deduplicated by id and newest first.
 *
 * The API only sends unread rows, so a cached row missing from the response is
 * usually one that was marked read already: it is kept as history. When both
 * sides have the same id, the unread version wins (the server is the authority).
 */
internal fun mergeNotifications(
    local: List<StoredNotification>,
    remote: List<StoredNotification>,
): List<StoredNotification> {
    val byId = LinkedHashMap<Long, StoredNotification>()
    (local + remote).forEach { notification ->
        val existing = byId[notification.id]
        byId[notification.id] = when {
            existing == null -> notification
            !notification.isRead -> notification
            else -> existing
        }
    }
    return byId.values
        .sortedByDescending { it.id }
        .take(MAX_SAVED_NOTIFICATIONS)
}

private fun NotificationDto.toStored(): StoredNotification = StoredNotification(
    id = id,
    type = type,
    title = title,
    message = message,
    isRead = isRead,
    createdAt = createdAt,
)

private fun StoredNotification.toDomain(): AppNotification = AppNotification(
    id = id,
    type = type,
    title = title,
    message = message,
    isRead = isRead,
    createdAt = createdAt,
)

private fun AppNotification.toStored(): StoredNotification = StoredNotification(
    id = id,
    type = type,
    title = title,
    message = message,
    isRead = isRead,
    createdAt = createdAt,
)
