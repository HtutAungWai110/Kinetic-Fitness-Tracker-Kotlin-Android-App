package com.example.fitnessapp.domain.model

import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.round

/** A height split into whole feet plus the leftover inches. */
data class FeetInches(
    val feet: Int,
    val inches: Double,
)

/**
 * Conversions between the units the app displays.
 *
 * The backend stores height as centimetres or inches (see [HeightUnit]) and
 * weight as kilograms. Feet, feet-inches, and pounds are derived for display,
 * so these are pure functions with no Android or formatting concerns.
 */
object UnitConversion {

    /** International inch, exact by definition. */
    const val CENTIMETRES_PER_INCH = 2.54

    const val INCHES_PER_FOOT = 12.0

    /** International avoirdupois pound, exact by definition. */
    const val KILOGRAMS_PER_POUND = 0.45359237

    fun centimetresToInches(centimetres: Double): Double =
        centimetres / CENTIMETRES_PER_INCH

    fun inchesToCentimetres(inches: Double): Double =
        inches * CENTIMETRES_PER_INCH

    fun kilogramsToPounds(kilograms: Double): Double =
        kilograms / KILOGRAMS_PER_POUND

    fun poundsToKilograms(pounds: Double): Double =
        pounds * KILOGRAMS_PER_POUND

    /** Rounds to [decimals] places, e.g. `68.8976` -> `68.9`. */
    fun roundTo(value: Double, decimals: Int = 1): Double {
        require(decimals >= 0) { "decimals must not be negative" }
        val factor = 10.0.pow(decimals)
        return round(value * factor) / factor
    }

    /**
     * Splits [inches] into feet and the remaining inches, rounded to [decimals].
     *
     * Rounding the leftover can reach a full foot (`11.96 in` -> `12.0 in`), so
     * the result is normalised to `feet + 1` and `0 in` instead of `5 ft 12 in`.
     */
    fun inchesToFeetInches(inches: Double, decimals: Int = 1): FeetInches {
        val total = roundTo(inches, decimals)
        val feet = floor(total / INCHES_PER_FOOT).toInt()
        val remainder = roundTo(total - feet * INCHES_PER_FOOT, decimals)
        return if (remainder >= INCHES_PER_FOOT) {
            FeetInches(feet + 1, 0.0)
        } else {
            FeetInches(feet, remainder)
        }
    }
}

/**
 * The stored height expressed in centimetres, or `null` when it is unknown.
 *
 * A missing [HeightUnit] means the server sent a number without a unit, so it
 * cannot be converted safely and the caller should show the raw value.
 */
fun UserProfile.heightInCentimetres(): Double? = when (heightUnit) {
    HeightUnit.Centimetres -> height
    HeightUnit.Inches -> height?.let(UnitConversion::inchesToCentimetres)
    null -> null
}
