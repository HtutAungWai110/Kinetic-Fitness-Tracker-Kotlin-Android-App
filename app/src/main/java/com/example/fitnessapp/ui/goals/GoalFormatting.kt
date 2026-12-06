package com.example.fitnessapp.ui.goals

import com.example.fitnessapp.domain.model.GoalDates
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/**
 * Display formatting for goal values.
 *
 * Dates are parsed by [GoalDates] (strict ISO, UTC) and formatted here in UTC so
 * a date-only value never shifts a day in a negative-offset time zone.
 */
internal object GoalFormatting {

    private const val DISPLAY_PATTERN = "dd MMM yyyy"

    fun date(iso: String): String {
        val parsed = GoalDates.parseIso(iso) ?: return iso
        return SimpleDateFormat(DISPLAY_PATTERN, Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(parsed)
    }

    fun calories(value: Int): String =
        NumberFormat.getIntegerInstance(Locale.getDefault()).format(value)
}
