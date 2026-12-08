package com.example.fitnessapp.data.local.offline

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * The offline store: cached GET payloads and the ordered queue of activity
 * mutations waiting for connectivity.
 *
 * The Laravel API stays the source of truth; this database only lets the UI
 * keep working (and keep logs) while the network is gone.
 */
@Database(
    entities = [CachedResponseEntity::class, PendingActivityOpEntity::class],
    version = 1,
    exportSchema = true,
)
internal abstract class FitnessDatabase : RoomDatabase() {
    abstract fun cachedResponses(): CachedResponseDao
    abstract fun pendingActivityOps(): PendingActivityOpDao
}
