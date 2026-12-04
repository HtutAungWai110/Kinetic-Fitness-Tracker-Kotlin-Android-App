package com.example.fitnessapp.ui.profile

import com.example.fitnessapp.domain.model.UnitConversion
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Formats the API's `YYYY-MM-DD` date of birth for display, for example
 * `1995-06-15` -> `15 Jun 1995`.
 *
 * Returns `null` when the value is missing or not a real ISO date, so callers can
 * show their "not set" placeholder instead of echoing a broken value.
 */
internal fun formatProfileDate(
    isoDate: String?,
    locale: Locale = Locale.getDefault(),
): String? {
    val value = isoDate?.trim().orEmpty()
    if (value.isEmpty()) return null

    val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        isLenient = false
    }
    val parsed = try {
        isoFormat.parse(value)
    } catch (_: ParseException) {
        null
    } ?: return null

    // SimpleDateFormat accepts trailing text and short components, so require a
    // strict round trip before trusting the value.
    if (isoFormat.format(parsed) != value) return null

    return SimpleDateFormat("d MMM yyyy", locale).format(parsed)
}

/**
 * Formats a metric for display with at most one decimal place: `72.0` -> `72`,
 * `69.14` -> `69.1`. Converted values are rounded first so floating-point noise
 * never reaches the screen.
 */
internal fun formatMetric(value: Double?): String? {
    if (value == null) return null

    val rounded = UnitConversion.roundTo(value)
    val whole = rounded.toLong()
    return if (rounded == whole.toDouble()) whole.toString() else rounded.toString()
}
