package com.example.fitnessapp.domain.model

/**
 * The scope a calorie-burn goal applies to.
 *
 * The wire values match the Laravel `user_calorie_goals.goal_type` column. The
 * server resolves a date by precedence: specific date, then weekday, then the
 * everyday default.
 */
enum class CalorieGoalType(val wireValue: String) {
    Default("default"),
    Weekday("weekday"),
    SpecificDate("specific_date"),
    ;

    companion object {
        /** Returns `null` for an unknown wire value instead of guessing. */
        fun fromWire(value: String?): CalorieGoalType? =
            entries.firstOrNull { it.wireValue == value }
    }
}

/**
 * A calorie-burn goal rule as the app understands it.
 *
 * Dates stay in ISO `YYYY-MM-DD` form: the API sends and accepts that shape, and
 * lexicographic comparison is a correct date comparison for it. `dayOfWeek`
 * follows the backend convention, `0` = Sunday through `6` = Saturday.
 */
data class CalorieGoal(
    val id: Long,
    val type: CalorieGoalType,
    val dayOfWeek: Int?,
    val specificDate: String?,
    val calorieTarget: Int,
    val effectiveFrom: String,
    val effectiveTo: String?,
)

/** The values needed to create a goal rule; the server assigns the id. */
data class NewCalorieGoal(
    val type: CalorieGoalType,
    val dayOfWeek: Int?,
    val specificDate: String?,
    val calorieTarget: Int,
    val effectiveFrom: String,
)

/** The values the backend accepts for updating an existing goal rule. */
data class UpdateCalorieGoal(
    val calorieTarget: Int,
    val effectiveFrom: String,
    val effectiveTo: String? = null,
)

/**
 * One resolved goal attached to a day's summary.
 *
 * [id] is the daily evaluation row, not the goal rule, and it is `null` when the
 * server resolved the goal for a day it has not stored yet. [type] is nullable
 * because a future server goal type the app does not know yet must not be
 * mistaken for the everyday default.
 */
data class ResolvedGoal(
    val id: Long?,
    val targetCalories: Int,
    val type: CalorieGoalType?,
    val achieved: Boolean,
    val achievedAt: String? = null,
)

/** An activity entry included in a daily analytics breakdown. */
data class DailyActivity(
    val id: Long,
    val activityType: ActivityType?,
    val title: String,
    val durationMinutes: Int,
    val caloriesBurned: Int,
    val metadata: Map<String, String>? = null,
    val startedAt: String? = null,
)

/** A day's burn total plus the goals and activities the server resolved for it. */
data class DailyCalorieSummary(
    val date: String,
    val totalCaloriesBurned: Int,
    val goals: List<ResolvedGoal>,
    val activities: List<DailyActivity> = emptyList(),
)

/** The goal form fields a validation error can point at. */
enum class GoalField {
    DayOfWeek,
    SpecificDate,
    CalorieTarget,
    EffectiveFrom,
}

/**
 * Why a goal form value is not acceptable. Like [FieldError], these are codes so
 * the domain stays free of user-facing text.
 */
enum class GoalFieldError {
    DayRequired,
    DayInvalid,
    DateRequired,
    DateInvalid,
    TargetRequired,
    TargetInvalid,
    TargetOutOfRange,
}
