package com.example.fitnessapp.domain.repository

import com.example.fitnessapp.domain.model.AppNotification
import com.example.fitnessapp.domain.model.Outcome
import kotlinx.coroutines.flow.Flow

/**
 * Notifications backed by the server and a local cache.
 *
 * The API only returns unread rows, so the cache also keeps rows already read:
 * once the server marks one read it stays as history instead of disappearing.
 * The bell badge counts the unread subset.
 */
interface NotificationRepository {

    /** Locally cached notifications (read and unread), newest first. */
    fun observeNotifications(): Flow<List<AppNotification>>

    /** Number of cached unread notifications, for the bell badge. */
    fun observeUnreadCount(): Flow<Int>

    /** Fetches unread rows from the API and merges them into the cache. */
    suspend fun refresh(): Outcome<Unit>

    /** Marks one notification read on the server, then keeps it locally as read. */
    suspend fun markRead(id: Long): Outcome<Unit>

    /** Marks every notification read on the server and updates the cache. */
    suspend fun markAllRead(): Outcome<Unit>

    /** Stores a notification received in real time (FCM) before it is read. */
    suspend fun saveIncoming(notification: AppNotification)

    /**
     * Sends this device's cached FCM token to `/api/devices/push-token`.
     *
     * A no-op success when signed out or before Firebase has produced a token,
     * so callers can fire it at startup, login and token rotation alike.
     */
    suspend fun registerPushToken(): Outcome<Unit>

    /** Removes this device's token for the signed-in user, best effort on logout. */
    suspend fun unregisterPushToken(): Outcome<Unit>

    /** Drops the local cache, e.g. when the user signs out. */
    suspend fun clearCache()
}
