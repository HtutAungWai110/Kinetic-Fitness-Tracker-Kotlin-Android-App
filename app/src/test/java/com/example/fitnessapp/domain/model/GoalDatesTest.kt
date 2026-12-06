package com.example.fitnessapp.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GoalDatesTest {

    @Test
    fun `valid iso dates round trip`() {
        assertTrue(GoalDates.isValidIso("2026-12-05"))

        val parsed = requireNotNull(GoalDates.parseIso("2026-12-05"))
        assertEquals("2026-12-05", GoalDates.formatIso(parsed))
    }

    @Test
    fun `impossible or malformed dates are rejected`() {
        assertFalse(GoalDates.isValidIso("2026-02-30"))
        assertFalse(GoalDates.isValidIso("05-12-2026"))
        assertFalse(GoalDates.isValidIso("2026-1-5"))
        assertFalse(GoalDates.isValidIso(""))
    }

    @Test
    fun `utc millis round trip a date without shifting it`() {
        val millis = requireNotNull(GoalDates.isoToUtcMillis("2026-12-05"))
        assertEquals("2026-12-05", GoalDates.utcMillisToIso(millis))
    }

    @Test
    fun `today is a valid iso date`() {
        assertTrue(GoalDates.isValidIso(GoalDates.today()))
    }

    @Test
    fun `day of week stays in the backend range`() {
        assertTrue(GoalDates.todayDayOfWeek() in 0..6)
    }
}
