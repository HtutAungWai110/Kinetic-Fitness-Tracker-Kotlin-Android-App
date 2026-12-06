package com.example.fitnessapp.domain.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Date helpers for calorie goals.
 *
 * The API works in local calendar dates (`YYYY-MM-DD`) with no time or zone, and
 * `minSdk` is 24, so this stays on `java.text`/`java.util` instead of
 * `java.time`. Parsing is strict and round-trips the input, which rejects dates
 * like `2026-02-30` that `SimpleDateFormat` would otherwise roll forward.
 */
object GoalDates {

    private const val ISO_PATTERN = "yyyy-MM-dd"

    /** Today in the device's local calendar, as `YYYY-MM-DD`. */
    fun today(): String = localFormat().format(Date())

    /** Today's weekday in the backend convention: `0` Sunday .. `6` Saturday. */
    fun todayDayOfWeek(): Int = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1

    fun isValidIso(value: String): Boolean = parseIso(value) != null

    /** Formats [date] in UTC so a date-only value never shifts across a zone. */
    fun formatIso(date: Date): String = isoFormat().format(date)

    /** Parses a strict `YYYY-MM-DD` value, or returns `null`. */
    fun parseIso(value: String): Date? {
        if (value.length != ISO_PATTERN.length) return null
        val parsed = runCatching { isoFormat().parse(value) }.getOrNull() ?: return null
        return parsed.takeIf { formatIso(it) == value }
    }

    /** A date picker returns UTC midnight milliseconds; this turns it back into a date. */
    fun utcMillisToIso(millis: Long): String = formatIso(Date(millis))

    /** UTC midnight for a date, for seeding a Material date picker. */
    fun isoToUtcMillis(value: String): Long? = parseIso(value)?.time

    private fun isoFormat(): SimpleDateFormat =
        SimpleDateFormat(ISO_PATTERN, Locale.US).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("UTC")
        }

    private fun localFormat(): SimpleDateFormat =
        SimpleDateFormat(ISO_PATTERN, Locale.US).apply {
            isLenient = false
        }
}
