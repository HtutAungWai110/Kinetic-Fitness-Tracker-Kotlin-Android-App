package com.example.fitnessapp.domain.validation

import com.example.fitnessapp.domain.model.HeightUnit
import com.example.fitnessapp.domain.model.ProfileFieldError
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Client-side mirrors of the backend's profile rules.
 *
 * The server remains the authority; these checks only save a round trip and give
 * the form field-level messages. The date format is fixed at `YYYY-MM-DD`.
 */
object ProfileValidator {

    private const val MAX_AGE_YEARS = 120
    private const val MIN_HEIGHT_CM = 30.0
    private const val MAX_HEIGHT_CM = 300.0
    private const val MIN_HEIGHT_IN = 12.0
    private const val MAX_HEIGHT_IN = 120.0
    private const val MIN_WEIGHT_KG = 1.0
    private const val MAX_WEIGHT_KG = 500.0

    private val datePattern = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    fun validateDateOfBirth(value: String, now: Calendar = Calendar.getInstance()): ProfileFieldError? {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) return ProfileFieldError.DateRequired
        if (!datePattern.matches(trimmed)) return ProfileFieldError.DateInvalid

        val date = parseDate(trimmed) ?: return ProfileFieldError.DateInvalid
        if (date.after(now.time)) return ProfileFieldError.DateInFuture

        val oldestAllowed = (now.clone() as Calendar).apply {
            add(Calendar.YEAR, -MAX_AGE_YEARS)
        }
        if (date.before(oldestAllowed.time)) return ProfileFieldError.DateTooOld

        return null
    }

    fun validateHeight(value: String, unit: HeightUnit): ProfileFieldError? {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) return ProfileFieldError.HeightRequired

        val height = trimmed.toDoubleOrNull()
        if (height == null || !height.isFinite()) return ProfileFieldError.HeightInvalid

        return when (unit) {
            HeightUnit.Centimetres -> if (height !in MIN_HEIGHT_CM..MAX_HEIGHT_CM) {
                ProfileFieldError.HeightOutOfRangeCm
            } else {
                null
            }

            HeightUnit.Inches -> if (height !in MIN_HEIGHT_IN..MAX_HEIGHT_IN) {
                ProfileFieldError.HeightOutOfRangeIn
            } else {
                null
            }
        }
    }

    fun validateWeight(value: String): ProfileFieldError? {
        val trimmed = value.trim()
        if (trimmed.isEmpty()) return ProfileFieldError.WeightRequired

        val weight = trimmed.toDoubleOrNull()
        if (weight == null || !weight.isFinite()) return ProfileFieldError.WeightInvalid

        return if (weight !in MIN_WEIGHT_KG..MAX_WEIGHT_KG) {
            ProfileFieldError.WeightOutOfRange
        } else {
            null
        }
    }

    /**
     * Strict `YYYY-MM-DD` parse. Lenient parsing is disabled and the result is
     * round-tripped so impossible dates such as `2020-02-31` are rejected.
     */
    private fun parseDate(value: String): Date? {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val date = try {
            format.parse(value)
        } catch (_: ParseException) {
            return null
        } ?: return null
        return if (format.format(date) == value) date else null
    }
}
