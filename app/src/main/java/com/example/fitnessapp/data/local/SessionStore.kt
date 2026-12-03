package com.example.fitnessapp.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "session")

/**
 * Persists the Sanctum bearer token in DataStore.
 *
 * Plain DataStore is acceptable for the development device; before release the
 * token should move to Keystore-backed encrypted storage (AGENTS.md §9). The
 * repository is the only caller, so that swap stays local to the data layer.
 */
internal class SessionStore(private val context: Context) {

    val token: Flow<String?> = context.sessionDataStore.data.map { prefs ->
        prefs[TOKEN_KEY]
    }

    suspend fun currentToken(): String? = token.first()

    suspend fun saveToken(token: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
        }
    }

    suspend fun clear() {
        context.sessionDataStore.edit { it.clear() }
    }

    private companion object {
        val TOKEN_KEY = stringPreferencesKey("bearer_token")
    }
}
