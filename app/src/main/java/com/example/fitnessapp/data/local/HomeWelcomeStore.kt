package com.example.fitnessapp.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.homeWelcomeDataStore by preferencesDataStore(name = "home_welcome")

/**
 * Remembers the last day the welcome toaster was shown, so it appears once per
 * day instead of on every app launch. Keyed by the local date string.
 */
internal class HomeWelcomeStore(private val context: Context) {

    suspend fun lastShownDate(): String? =
        context.homeWelcomeDataStore.data.map { it[DATE_KEY] }.first()

    suspend fun markShown(date: String) {
        context.homeWelcomeDataStore.edit { it[DATE_KEY] = date }
    }

    private companion object {
        val DATE_KEY = stringPreferencesKey("last_welcome_date")
    }
}
