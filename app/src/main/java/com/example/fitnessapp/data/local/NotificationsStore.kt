package com.example.fitnessapp.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.fitnessapp.data.remote.fitnessJson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

private val Context.notificationsDataStore by preferencesDataStore(name = "notifications")

/**
 * Local copy of unread notifications.
 *
 * Kept in the data layer as [StoredNotification] (a serializable shape) so the
 * domain model stays free of serialization annotations. Only the latest state
 * matters, so the whole list is rewritten on each change.
 */
internal class NotificationsStore(private val context: Context) {

    private val json = fitnessJson

    val saved: Flow<List<StoredNotification>> = context.notificationsDataStore.data.map { prefs ->
        prefs[SAVED_KEY]?.let { decode(it) }.orEmpty()
    }

    suspend fun current(): List<StoredNotification> = saved.first()

    suspend fun replace(notifications: List<StoredNotification>) {
        context.notificationsDataStore.edit { prefs ->
            prefs[SAVED_KEY] = json.encodeToString(notifications)
        }
    }

    suspend fun upsert(notification: StoredNotification) {
        val current = current().filterNot { it.id == notification.id }
        replace((current + notification).sortedByDescending { it.id })
    }

    suspend fun remove(id: Long) {
        replace(current().filterNot { it.id == id })
    }

    /** Keeps the row but records that the server accepted it as read. */
    suspend fun markRead(id: Long) {
        replace(current().map { if (it.id == id) it.copy(isRead = true) else it })
    }

    suspend fun markAllRead() {
        replace(current().map { it.copy(isRead = true) })
    }

    suspend fun clear() {
        context.notificationsDataStore.edit { it.remove(SAVED_KEY) }
    }

    private fun decode(raw: String): List<StoredNotification> =
        runCatching { json.decodeFromString<List<StoredNotification>>(raw) }.getOrDefault(emptyList())

    private companion object {
        val SAVED_KEY = stringPreferencesKey("unread_notifications")
    }
}

@Serializable
internal data class StoredNotification(
    val id: Long,
    val type: String = "",
    val title: String? = null,
    val message: String = "",
    @SerialName("is_read") val isRead: Boolean = false,
    @SerialName("created_at") val createdAt: String? = null,
)
