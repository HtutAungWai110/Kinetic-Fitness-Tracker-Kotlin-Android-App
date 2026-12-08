package com.example.fitnessapp.data.local.offline

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query

/** A queued activity mutation, replayed in id order when the network returns. */
@Entity(tableName = "pending_activity_ops")
internal data class PendingActivityOpEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    /** [OPERATION_CREATE] or [OPERATION_DELETE]. */
    @ColumnInfo(name = "operation")
    val operation: String,
    /** Server id for update/delete; null for a create. */
    @ColumnInfo(name = "remote_activity_id")
    val remoteActivityId: Long? = null,
    /** Request body (JSON) for a create. */
    @ColumnInfo(name = "payload")
    val payload: String = "",
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
) {
    companion object {
        const val OPERATION_CREATE = "create"
        const val OPERATION_DELETE = "delete"
    }
}

@Dao
internal interface PendingActivityOpDao {

    @Insert
    suspend fun enqueue(op: PendingActivityOpEntity): Long

    /** Oldest operation first: the queue is strictly FIFO. */
    @Query("SELECT * FROM pending_activity_ops ORDER BY id LIMIT 1")
    suspend fun peek(): PendingActivityOpEntity?

    @Query("SELECT COUNT(*) FROM pending_activity_ops")
    suspend fun count(): Int

    @Query("DELETE FROM pending_activity_ops WHERE id = :id")
    suspend fun delete(id: Long)
}
