package com.example.fitnessapp.ui.activity

import com.example.fitnessapp.domain.model.ActivityIntensity
import com.example.fitnessapp.domain.model.ActivityLog
import com.example.fitnessapp.domain.model.ActivityType
import com.example.fitnessapp.domain.model.AuthFailure

internal enum class DistanceUnit(val label: String, val toKmFactor: Double) {
    Km("km", 1.0),
    Mi("mi", 1.60934),
}

internal enum class SpeedUnit(val label: String, val toKmhFactor: Double) {
    Kmh("km/h", 1.0),
    Mph("mph", 1.60934),
}

internal enum class WeightUnit(val label: String, val toKgFactor: Double) {
    Kg("kg", 1.0),
    Lb("lb", 0.45359237),
}

internal data class LogActivityUiState(
    val activityType: ActivityType = ActivityType.Walking,
    val title: String = "",
    val durationMinutes: String = "30",
    val intensity: ActivityIntensity = ActivityIntensity.Medium,
    // cardio distance/speed
    val distance: String = "",
    val distanceUnit: DistanceUnit = DistanceUnit.Km,
    val speed: String = "",
    val speedUnit: SpeedUnit = SpeedUnit.Kmh,
    // swimming
    val laps: String = "",
    val poolLengthM: String = "25",
    val stroke: String = "freestyle",
    // strength
    val sets: String = "",
    val repsPerSet: String = "",
    val weightPerRep: String = "",
    val weightUnit: WeightUnit = WeightUnit.Kg,
    // hiit
    val rounds: String = "",
    val workSeconds: String = "40",
    val restSeconds: String = "20",
    // jump rope
    val jumpCount: String = "",
    // rowing
    val rowingDistanceM: String = "",
    val strokesPerMin: String = "",
    // elliptical
    val resistanceLevel: String = "",
    val stepsPerMin: String = "",
    // yoga
    val yogaStyle: String = "hatha",
    val isSubmitting: Boolean = false,
    val failure: AuthFailure? = null,
    val logged: ActivityLog? = null,
) {
    val canSubmit: Boolean
        get() = !isSubmitting && durationMinutes.toIntOrNull()?.let { it > 0 } == true
}

internal sealed interface LogActivityEvent {
    data class TitleChanged(val value: String) : LogActivityEvent
    data class DurationChanged(val value: String) : LogActivityEvent
    data class IntensitySelected(val value: ActivityIntensity) : LogActivityEvent
    data class DistanceChanged(val value: String) : LogActivityEvent
    data class DistanceUnitChanged(val value: DistanceUnit) : LogActivityEvent
    data class SpeedChanged(val value: String) : LogActivityEvent
    data class SpeedUnitChanged(val value: SpeedUnit) : LogActivityEvent
    data class LapsChanged(val value: String) : LogActivityEvent
    data class PoolLengthChanged(val value: String) : LogActivityEvent
    data class StrokeChanged(val value: String) : LogActivityEvent
    data class SetsChanged(val value: String) : LogActivityEvent
    data class RepsPerSetChanged(val value: String) : LogActivityEvent
    data class WeightPerRepChanged(val value: String) : LogActivityEvent
    data class WeightUnitChanged(val value: WeightUnit) : LogActivityEvent
    data class RoundsChanged(val value: String) : LogActivityEvent
    data class WorkSecondsChanged(val value: String) : LogActivityEvent
    data class RestSecondsChanged(val value: String) : LogActivityEvent
    data class JumpCountChanged(val value: String) : LogActivityEvent
    data class RowingDistanceChanged(val value: String) : LogActivityEvent
    data class StrokesPerMinChanged(val value: String) : LogActivityEvent
    data class ResistanceLevelChanged(val value: String) : LogActivityEvent
    data class StepsPerMinChanged(val value: String) : LogActivityEvent
    data class YogaStyleChanged(val value: String) : LogActivityEvent
    data object Submit : LogActivityEvent
    data object DismissMessage : LogActivityEvent
}
