package com.example.fitnessapp.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.routineDataStore by preferencesDataStore(name = "routine_progress")

/**
 * Stores which routine items were marked done for a given local date.
 * Each entry is "routineId:activityLogId" so the activity can be undone.
 */
internal class RoutineCompletionStore(private val context: Context) {

    suspend fun doneEntriesForDate(date: String): Map<Long, Long> {
        val prefs = context.routineDataStore.data.first()
        val storedDate = prefs[DATE_KEY]
        if (storedDate != date) return emptyMap()
        return prefs[IDS_KEY].orEmpty().mapNotNull { entry ->
            val parts = entry.split(":")
            val routineId = parts.getOrNull(0)?.toLongOrNull() ?: return@mapNotNull null
            val activityId = parts.getOrNull(1)?.toLongOrNull() ?: return@mapNotNull null
            routineId to activityId
        }.toMap()
    }

    suspend fun markDone(date: String, routineId: Long, activityLogId: Long) {
        context.routineDataStore.edit { prefs ->
            val storedDate = prefs[DATE_KEY]
            val current = if (storedDate == date) prefs[IDS_KEY].orEmpty() else emptySet()
            prefs[DATE_KEY] = date
            prefs[IDS_KEY] = current.filterNot { it.startsWith("$routineId:") }.toSet() + "$routineId:$activityLogId"
        }
    }

    suspend fun removeDone(date: String, routineId: Long) {
        context.routineDataStore.edit { prefs ->
            val storedDate = prefs[DATE_KEY]
            if (storedDate != date) return@edit
            prefs[IDS_KEY] = prefs[IDS_KEY].orEmpty().filterNot { it.startsWith("$routineId:") }.toSet()
        }
    }

    suspend fun removeByActivityLogId(date: String, activityLogId: Long) {
        context.routineDataStore.edit { prefs ->
            val storedDate = prefs[DATE_KEY]
            if (storedDate != date) return@edit
            prefs[IDS_KEY] = prefs[IDS_KEY].orEmpty().filterNot { it.endsWith(":$activityLogId") }.toSet()
        }
    }

    private companion object {
        val DATE_KEY = stringPreferencesKey("done_routine_date")
        val IDS_KEY = stringSetPreferencesKey("done_routine_ids")
    }
}
