package com.example.fitnessapp.data.local.offline

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query

/** One successful GET response, keyed per user + route. */
@Entity(tableName = "cached_responses")
internal data class CachedResponseEntity(
    @PrimaryKey
    @ColumnInfo(name = "cache_key")
    val cacheKey: String,
    @ColumnInfo(name = "body")
    val body: String,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
)

@Dao
internal interface CachedResponseDao {

    @Query("SELECT body FROM cached_responses WHERE cache_key = :key")
    suspend fun read(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(response: CachedResponseEntity)

    @Query("DELETE FROM cached_responses WHERE cache_key LIKE :prefix || '%'")
    suspend fun clearByPrefix(prefix: String)

    @Query("DELETE FROM cached_responses")
    suspend fun clearAll()
}
