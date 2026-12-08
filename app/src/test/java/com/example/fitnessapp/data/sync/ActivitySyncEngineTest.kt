package com.example.fitnessapp.data.sync

import com.example.fitnessapp.data.local.SessionStore
import com.example.fitnessapp.data.local.offline.OfflineCache
import com.example.fitnessapp.data.local.offline.PendingActivityOpEntity
import com.example.fitnessapp.data.local.offline.PendingActivityQueue
import com.example.fitnessapp.data.remote.api.FitnessApi
import com.example.fitnessapp.data.remote.dto.ActivityResponseDto
import com.example.fitnessapp.data.remote.dto.CreateActivityRequestDto
import com.example.fitnessapp.data.remote.fitnessJson
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Response

class ActivitySyncEngineTest {

    private val api = mockk<FitnessApi>()
    private val sessionStore = mockk<SessionStore>()
    private val queue = mockk<PendingActivityQueue>(relaxed = true)
    private val cache = mockk<OfflineCache>(relaxed = true)
    private val engine = ActivitySyncEngine(api, sessionStore, queue, cache)

    private val createRequest = CreateActivityRequestDto(
        activityDate = "2026-12-08",
        activityType = "running",
        title = "Morning run",
        durationMinutes = 30,
    )
    private val createOp = PendingActivityOpEntity(
        id = 1,
        operation = PendingActivityOpEntity.OPERATION_CREATE,
        payload = fitnessJson.encodeToString(CreateActivityRequestDto.serializer(), createRequest),
        createdAt = 0,
    )

    @Test
    fun `drains a create, dequeues it and invalidates the cached reads`() = runTest {
        coEvery { sessionStore.currentToken() } returns "token"
        coEvery { queue.peek() } returnsMany listOf(createOp, null)
        coEvery { api.createActivity(any(), any()) } returns Response.success(ActivityResponseDto())

        assertEquals(SyncResult.Done, engine.drain())
        coVerify(exactly = 1) { queue.remove(1) }
        coVerify(exactly = 1) { cache.invalidateAll() }
    }

    @Test
    fun `keeps the operation queued when the network is down`() = runTest {
        coEvery { sessionStore.currentToken() } returns "token"
        coEvery { queue.peek() } returns createOp
        coEvery { api.createActivity(any(), any()) } throws IOException("offline")

        assertEquals(SyncResult.Retry, engine.drain())
        coVerify(exactly = 0) { queue.remove(any()) }
    }

    @Test
    fun `drops a permanently rejected operation so the queue can continue`() = runTest {
        coEvery { sessionStore.currentToken() } returns "token"
        coEvery { queue.peek() } returnsMany listOf(createOp, null)
        coEvery { api.createActivity(any(), any()) } returns Response.error(
            422,
            "{}".toResponseBody("application/json".toMediaType()),
        )

        assertEquals(SyncResult.Done, engine.drain())
        coVerify(exactly = 1) { queue.remove(1) }
    }

    @Test
    fun `signed out stops without calling the api`() = runTest {
        coEvery { sessionStore.currentToken() } returns null

        assertEquals(SyncResult.SignedOut, engine.drain())
        coVerify(exactly = 0) { api.createActivity(any(), any()) }
    }
}
