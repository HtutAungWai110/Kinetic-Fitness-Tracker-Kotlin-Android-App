package com.example.fitnessapp.data.repository

import com.example.fitnessapp.data.local.StoredNotification
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationMergeTest {

    private fun notification(id: Long, isRead: Boolean = false) =
        StoredNotification(id = id, type = "goal.achieved", message = "n$id", isRead = isRead)

    @Test
    fun `keeps locally saved rows the api page no longer returns`() {
        val merged = mergeNotifications(
            local = listOf(notification(1), notification(2)),
            remote = listOf(notification(3)),
        )

        assertEquals(listOf(3L, 2L, 1L), merged.map { it.id })
    }

    @Test
    fun `read rows stay in the cache as history`() {
        val merged = mergeNotifications(
            local = listOf(notification(5, isRead = true)),
            remote = emptyList(),
        )

        assertEquals(1, merged.size)
        assertTrue(merged.single().isRead)
    }

    @Test
    fun `an unread remote row wins over a read local copy`() {
        val merged = mergeNotifications(
            local = listOf(notification(4, isRead = true)),
            remote = listOf(notification(4, isRead = false)),
        )

        assertEquals(1, merged.size)
        assertEquals(false, merged.single().isRead)
    }

    @Test
    fun `deduplicates by id`() {
        val merged = mergeNotifications(
            local = listOf(notification(7), notification(7)),
            remote = listOf(notification(7)),
        )

        assertEquals(listOf(7L), merged.map { it.id })
    }

    @Test
    fun `caps the cache size`() {
        val many = (1L..(MAX_SAVED_NOTIFICATIONS + 20L)).map { notification(it) }

        val merged = mergeNotifications(local = many, remote = emptyList())

        assertEquals(MAX_SAVED_NOTIFICATIONS, merged.size)
        assertEquals(MAX_SAVED_NOTIFICATIONS + 20L, merged.first().id)
    }
}
