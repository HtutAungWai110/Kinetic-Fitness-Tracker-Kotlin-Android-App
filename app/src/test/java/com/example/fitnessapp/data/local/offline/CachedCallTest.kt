package com.example.fitnessapp.data.local.offline

import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.Outcome
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import java.io.IOException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Response

class CachedCallTest {

    @Serializable
    private data class Payload(val value: Int = 0)

    private val cache = mockk<OfflineCache>()

    @Test
    fun `a successful get is saved and mapped`() = runTest {
        every { cache.isOnline() } returns true
        coEvery { cache.save("key", any()) } returns Unit

        val outcome = runCached(cache, "key", map = { it.value }) {
            Response.success(Payload(3))
        }

        assertEquals(Outcome.Success(3), outcome)
        coVerify(exactly = 1) { cache.save("key", """{"value":3}""") }
    }

    @Test
    fun `a network failure falls back to the saved copy`() = runTest {
        every { cache.isOnline() } returns true
        coEvery { cache.read("key") } returns """{"value":7}"""

        val outcome = runCached<Payload, Int>(cache, "key", map = { it.value }) {
            throw IOException("offline")
        }

        assertEquals(Outcome.Success(7), outcome)
    }

    @Test
    fun `a network failure without a saved copy stays a failure`() = runTest {
        every { cache.isOnline() } returns true
        coEvery { cache.read("key") } returns null

        val outcome = runCached<Payload, Int>(cache, "key", map = { it.value }) {
            throw IOException("offline")
        }

        assertEquals(Outcome.Failure(AuthFailure.Network), outcome)
    }

    @Test
    fun `offline reads the saved copy without calling the api`() = runTest {
        every { cache.isOnline() } returns false
        coEvery { cache.read("key") } returns """{"value":9}"""
        var apiCalled = false

        val outcome = runCached<Payload, Int>(cache, "key", map = { it.value }) {
            apiCalled = true
            Response.success(Payload(1))
        }

        assertEquals(Outcome.Success(9), outcome)
        assertEquals(false, apiCalled)
    }

    @Test
    fun `offline without a saved copy fails immediately`() = runTest {
        every { cache.isOnline() } returns false
        coEvery { cache.read("key") } returns null

        val outcome = runCached<Payload, Int>(cache, "key", map = { it.value }) {
            Response.success(Payload(1))
        }

        assertEquals(Outcome.Failure(AuthFailure.Network), outcome)
    }
}
