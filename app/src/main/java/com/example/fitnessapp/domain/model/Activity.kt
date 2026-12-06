package com.example.fitnessapp.domain.model

/**
 * One of the 10 activity types supported by the backend calorie engine.
 *
 * [wireValue] matches the Laravel `activity_logs.activity_type` / catalog type.
 */
enum class ActivityType(
    val wireValue: String,
) {
    Walking("walking"),
    Running("running"),
    Cycling("cycling"),
    Swimming("swimming"),
    StrengthTraining("strength_training"),
    Hiit("hiit"),
    JumpRope("jump_rope"),
    Rowing("rowing"),
    Elliptical("elliptical"),
    Yoga("yoga"),
    ;

    companion object {
        fun fromWire(value: String?): ActivityType? =
            entries.firstOrNull { it.wireValue == value }
    }
}

/** Intensity tier sent to the backend. The server also accepts the tier keys. */
enum class ActivityIntensity(val wireValue: String) {
    Low("low"),
    Medium("medium"),
    High("high"),
}

/** Values needed to log an activity. The server computes calories when omitted. */
data class NewActivityLog(
    val activityDate: String,
    val activityType: ActivityType,
    val title: String,
    val durationMinutes: Int,
    val intensity: ActivityIntensity? = null,
    val metadata: Map<String, String>? = null,
)

/** A logged activity as returned by the API. */
data class ActivityLog(
    val id: Long,
    val activityDate: String,
    val activityType: ActivityType?,
    val title: String,
    val durationMinutes: Int,
    val caloriesBurned: Int,
    val metValue: Double?,
    val intensity: String?,
)
