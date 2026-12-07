package com.example.fitnessapp.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.fcmDataStore by preferencesDataStore(name = "fcm")

/**
 * Persists the FCM registration token for this install.
 *
 * The token is not a secret, but it is device-specific: it changes when the app
 * is reinstalled or Firebase rotates it, so it is stored until a backend
 * endpoint accepts it. Nothing is sent anywhere until that endpoint exists.
 */
internal class FcmTokenStore(private val context: Context) {

    val token: Flow<String?> = context.fcmDataStore.data.map { prefs -> prefs[TOKEN_KEY] }

    suspend fun currentToken(): String? = token.first()

    suspend fun saveToken(token: String) {
        if (token.isBlank()) return
        context.fcmDataStore.edit { prefs -> prefs[TOKEN_KEY] = token }
    }

    suspend fun clear() {
        context.fcmDataStore.edit { it.clear() }
    }

    /** Stable per-install id sent as `device_id`; generated once and kept. */
    suspend fun deviceId(): String {
        context.fcmDataStore.data.first()[DEVICE_ID_KEY]?.let { return it }
        val generated = UUID.randomUUID().toString()
        context.fcmDataStore.edit { prefs ->
            if (prefs[DEVICE_ID_KEY] == null) prefs[DEVICE_ID_KEY] = generated
        }
        return context.fcmDataStore.data.first()[DEVICE_ID_KEY] ?: generated
    }

    private companion object {
        val TOKEN_KEY = stringPreferencesKey("registration_token")
        val DEVICE_ID_KEY = stringPreferencesKey("device_id")
    }
}
