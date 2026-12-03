package com.example.fitnessapp.domain.model

/** Unit the server uses for a stored height. */
enum class HeightUnit(val wireValue: String) {
    Centimetres("cm"),
    Inches("in"),
    ;

    companion object {
        /** Returns `null` for an unknown wire value instead of guessing. */
        fun fromWire(value: String?): HeightUnit? =
            entries.firstOrNull { it.wireValue == value }
    }
}

/**
 * The body measurements the backend stores per user.
 *
 * Every value is nullable because the server accepts partial updates; a profile
 * only counts as complete for onboarding when the three core values are present.
 * `age` is read-only and derived from [dateOfBirth] by the server.
 */
data class UserProfile(
    val dateOfBirth: String?,
    val age: Int?,
    val height: Double?,
    val heightUnit: HeightUnit?,
    val weight: Double?,
) {
    val isComplete: Boolean
        get() = !dateOfBirth.isNullOrBlank() && height != null && weight != null
}

/** A complete set of values the app sends when saving the onboarding form. */
data class ProfileUpdate(
    val dateOfBirth: String,
    val height: Double,
    val heightUnit: HeightUnit,
    val weight: Double,
)

/** The profile form fields a validation error can point at. */
enum class ProfileField {
    DateOfBirth,
    Height,
    Weight,
}

/**
 * Why a profile form value is not acceptable. Like [FieldError], these are codes
 * so the domain stays free of user-facing text.
 */
enum class ProfileFieldError {
    DateRequired,
    DateInvalid,
    DateInFuture,
    DateTooOld,
    HeightRequired,
    HeightInvalid,
    HeightOutOfRangeCm,
    HeightOutOfRangeIn,
    WeightRequired,
    WeightInvalid,
    WeightOutOfRange,
}
