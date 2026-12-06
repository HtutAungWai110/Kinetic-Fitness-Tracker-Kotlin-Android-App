package com.example.fitnessapp.data.remote

import com.example.fitnessapp.data.remote.dto.DailyAnalyticsResponseDto
import com.example.fitnessapp.data.remote.mapper.toDomain
import com.example.fitnessapp.domain.model.CalorieGoalType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Decoding tests for `GET /api/analytics/daily`.
 *
 * The payloads below are copied from `DailyAnalyticsController` in the Laravel
 * repository, including the `"id": null` it sends for a day it has not stored
 * yet. That null previously broke decoding and showed a generic error on Home,
 * so it is pinned here.
 */
class DailyAnalyticsDecodingTest {

    @Test
    fun `a day without a stored summary decodes goals with a null id`() {
        val raw = """
            {
              "start_date": "2026-12-05",
              "end_date": "2026-12-05",
              "days": [
                {
                  "activity_date": "2026-12-05",
                  "total_calories_burned": 0,
                  "goals": [
                    {
                      "id": null,
                      "target_calories": 2000,
                      "source_type": "default",
                      "achieved": false,
                      "achieved_at": null
                    }
                  ],
                  "activities": []
                }
              ]
            }
        """.trimIndent()

        val summary = requireNotNull(
            fitnessJson.decodeFromString<DailyAnalyticsResponseDto>(raw).days.single().toDomain("2026-12-05"),
        )

        assertEquals("2026-12-05", summary.date)
        assertEquals(0, summary.totalCaloriesBurned)
        val goal = summary.goals.single()
        assertNull(goal.id)
        assertEquals(2000, goal.targetCalories)
        assertEquals(CalorieGoalType.Default, goal.type)
        assertTrue(!goal.achieved)
    }

    @Test
    fun `a stored summary decodes its evaluation id and burn total`() {
        val raw = """
            {
              "start_date": "2026-12-04",
              "end_date": "2026-12-04",
              "days": [
                {
                  "activity_date": "2026-12-04",
                  "total_calories_burned": 1250,
                  "goals": [
                    {
                      "id": 42,
                      "target_calories": 3000,
                      "source_type": "specific_date",
                      "achieved": true,
                      "achieved_at": "2026-12-04T18:30:00.000000Z"
                    }
                  ],
                  "activities": [
                    {
                      "id": 9,
                      "activity_type": "running",
                      "title": "Morning run",
                      "duration_minutes": 30,
                      "calories_burned": 320,
                      "metadata": null,
                      "started_at": "2026-12-04T06:10:00.000000Z"
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val summary = requireNotNull(
            fitnessJson.decodeFromString<DailyAnalyticsResponseDto>(raw).days.single().toDomain("2026-12-04"),
        )

        assertEquals(1250, summary.totalCaloriesBurned)
        val goal = summary.goals.single()
        assertEquals(42L, goal.id)
        assertEquals(CalorieGoalType.SpecificDate, goal.type)
        assertTrue(goal.achieved)
    }

    @Test
    fun `a day with no goals decodes to an empty list`() {
        val raw = """
            {
              "start_date": "2026-12-05",
              "end_date": "2026-12-05",
              "days": [
                { "activity_date": "2026-12-05", "total_calories_burned": 0, "goals": [], "activities": [] }
              ]
            }
        """.trimIndent()

        val summary = requireNotNull(
            fitnessJson.decodeFromString<DailyAnalyticsResponseDto>(raw).days.single().toDomain("2026-12-05"),
        )

        assertTrue(summary.goals.isEmpty())
    }

    @Test
    fun `an unknown goal type is dropped instead of defaulted`() {
        val raw = """
            {
              "start_date": "2026-12-05",
              "end_date": "2026-12-05",
              "days": [
                {
                  "activity_date": "2026-12-05",
                  "total_calories_burned": 0,
                  "goals": [
                    { "id": null, "target_calories": 1500, "source_type": "monthly", "achieved": false, "achieved_at": null }
                  ],
                  "activities": []
                }
              ]
            }
        """.trimIndent()

        val summary = requireNotNull(
            fitnessJson.decodeFromString<DailyAnalyticsResponseDto>(raw).days.single().toDomain("2026-12-05"),
        )

        assertTrue(summary.goals.isEmpty())
    }
}
