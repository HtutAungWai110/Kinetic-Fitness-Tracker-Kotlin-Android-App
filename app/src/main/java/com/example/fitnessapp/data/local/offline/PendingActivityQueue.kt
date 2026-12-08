package com.example.fitnessapp.data.local.offline

import com.example.fitnessapp.data.remote.dto.CreateActivityRequestDto
import com.example.fitnessapp.data.remote.fitnessJson

/**
 * FIFO of activity mutations made while the API could not be reached.
 *
 * Ops are replayed by [com.example.fitnessapp.data.sync.ActivitySyncEngine] in
 * insertion order, so a create always happens before anything that depends on
 * it.
 */
internal class PendingActivityQueue(private val dao: PendingActivityOpDao) {

    suspend fun enqueueCreate(request: CreateActivityRequestDto) {
        dao.enqueue(
            PendingActivityOpEntity(
                operation = PendingActivityOpEntity.OPERATION_CREATE,
                payload = fitnessJson.encodeToString(CreateActivityRequestDto.serializer(), request),
                createdAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun enqueueDelete(remoteActivityId: Long) {
        dao.enqueue(
            PendingActivityOpEntity(
                operation = PendingActivityOpEntity.OPERATION_DELETE,
                remoteActivityId = remoteActivityId,
                createdAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun peek(): PendingActivityOpEntity? = dao.peek()

    suspend fun remove(id: Long) = dao.delete(id)

    suspend fun count(): Int = dao.count()
}
