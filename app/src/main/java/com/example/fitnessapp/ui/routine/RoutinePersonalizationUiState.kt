package com.example.fitnessapp.ui.routine

import com.example.fitnessapp.domain.model.ActivityIntensity
import com.example.fitnessapp.domain.model.ActivityType
import com.example.fitnessapp.domain.model.AuthFailure

internal enum class DistanceUnit(val label: String, val toKmFactor: Double) { Km("km", 1.0), Mi("mi", 1.60934) }
internal enum class SpeedUnit(val label: String, val toKmhFactor: Double) { Kmh("km/h", 1.0), Mph("mph", 1.60934) }
internal enum class WeightUnit(val label: String, val toKgFactor: Double) { Kg("kg", 1.0), Lb("lb", 0.45359237) }

internal data class RoutineDraft(
    val existingId: Long? = null,
    val activityType: ActivityType,
    val selected: Boolean = false,
    val title: String = "",
    val durationMinutes: String = "30",
    val intensity: ActivityIntensity = ActivityIntensity.Medium,
    val distance: String = "",
    val distanceUnit: DistanceUnit = DistanceUnit.Km,
    val speed: String = "",
    val speedUnit: SpeedUnit = SpeedUnit.Kmh,
    val sets: String = "",
    val repsPerSet: String = "",
    val weightPerRep: String = "",
    val weightUnit: WeightUnit = WeightUnit.Kg,
)

internal data class RoutinePersonalizationUiState(
    val drafts: List<RoutineDraft> = ActivityType.entries.map { RoutineDraft(activityType = it, title = defaultRoutineTitle(it)) },
    val originalIds: Set<Long> = emptySet(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val failure: AuthFailure? = null,
    val saved: Boolean = false,
    val goalCalories: Int = 0,
    val burnedCalories: Int = 0,
    val weightKg: Double = 70.0,
    val editingType: ActivityType? = null,
) {
    val selectedDrafts: List<RoutineDraft> get() = drafts.filter { it.selected }
    val estimatedTotal: Int get() = selectedDrafts.sumOf { estimateCalories(it, weightKg) }
}

internal fun defaultRoutineTitle(type: ActivityType): String = when (type) {
    ActivityType.Walking -> "Walking"
    ActivityType.Running -> "Running"
    ActivityType.Cycling -> "Cycling"
    ActivityType.Swimming -> "Swimming"
    ActivityType.StrengthTraining -> "Weight lifting"
    ActivityType.Hiit -> "HIIT"
    ActivityType.JumpRope -> "Jump rope"
    ActivityType.Rowing -> "Rowing"
    ActivityType.Elliptical -> "Elliptical"
    ActivityType.Yoga -> "Yoga"
}

internal fun defaultMet(type: ActivityType): Double = when (type) {
    ActivityType.Walking -> 3.5
    ActivityType.Running -> 9.0
    ActivityType.Cycling -> 6.8
    ActivityType.Swimming -> 7.0
    ActivityType.StrengthTraining -> 5.0
    ActivityType.Hiit -> 8.0
    ActivityType.JumpRope -> 11.8
    ActivityType.Rowing -> 7.0
    ActivityType.Elliptical -> 5.0
    ActivityType.Yoga -> 3.0
}

internal fun estimateCalories(draft: RoutineDraft, weightKg: Double): Int {
    val minutes = draft.durationMinutes.toIntOrNull() ?: return 0
    return kotlin.math.round((defaultMet(draft.activityType) * weightKg * minutes) / 60.0).toInt()
}

internal sealed interface RoutinePersonalizationEvent {
    data class ToggleActivity(val type: ActivityType) : RoutinePersonalizationEvent
    data class EditActivity(val type: ActivityType?) : RoutinePersonalizationEvent
    data class TitleChanged(val type: ActivityType, val value: String) : RoutinePersonalizationEvent
    data class DurationChanged(val type: ActivityType, val value: String) : RoutinePersonalizationEvent
    data class IntensityChanged(val type: ActivityType, val value: ActivityIntensity) : RoutinePersonalizationEvent
    data class DistanceChanged(val type: ActivityType, val value: String) : RoutinePersonalizationEvent
    data class DistanceUnitChanged(val type: ActivityType, val value: DistanceUnit) : RoutinePersonalizationEvent
    data class SpeedChanged(val type: ActivityType, val value: String) : RoutinePersonalizationEvent
    data class SpeedUnitChanged(val type: ActivityType, val value: SpeedUnit) : RoutinePersonalizationEvent
    data class SetsChanged(val type: ActivityType, val value: String) : RoutinePersonalizationEvent
    data class RepsChanged(val type: ActivityType, val value: String) : RoutinePersonalizationEvent
    data class WeightChanged(val type: ActivityType, val value: String) : RoutinePersonalizationEvent
    data class WeightUnitChanged(val type: ActivityType, val value: WeightUnit) : RoutinePersonalizationEvent
    data object AutoConfigure : RoutinePersonalizationEvent
    data object Save : RoutinePersonalizationEvent
}
