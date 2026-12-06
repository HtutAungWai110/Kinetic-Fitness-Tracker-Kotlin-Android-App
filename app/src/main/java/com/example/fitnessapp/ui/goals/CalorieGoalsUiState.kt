package com.example.fitnessapp.ui.goals

import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.CalorieGoal
import com.example.fitnessapp.domain.model.CalorieGoalType
import com.example.fitnessapp.domain.model.GoalDates
import com.example.fitnessapp.domain.model.User

/**
 * The Calorie Goals page: every rule the user owns plus the optional editor.
 *
 * The list is not filtered to "active today" because a rule scheduled to start
 * later would otherwise be invisible and impossible to edit or delete. Each card
 * states its own effective window instead.
 */
internal data class CalorieGoalsUiState(
    val user: User? = null,
    val goals: List<CalorieGoal> = emptyList(),
    val isLoading: Boolean = false,
    val failure: AuthFailure? = null,
    val editor: GoalEditorState? = null,
    val deleteCandidate: CalorieGoal? = null,
)

/**
 * The create/edit form inside the modal sheet.
 *
 * A non-null [goalId] means the form is replacing an existing rule: the backend
 * has no update endpoint, so saving creates the new rule and then deletes the old
 * one (see [CalorieGoalsViewModel.save]).
 */
internal data class GoalEditorState(
    val goalId: Long? = null,
    val type: CalorieGoalType = CalorieGoalType.Default,
    val dayOfWeek: Int = GoalDates.todayDayOfWeek(),
    val specificDate: String = GoalDates.today(),
    val calorieTarget: String = "",
    val effectiveFrom: String = GoalDates.today(),
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    val failure: AuthFailure? = null,
) {
    val isEditing: Boolean get() = goalId != null

    val isBusy: Boolean get() = isSaving || isDeleting
}

/** Everything the Calorie Goals page can ask its ViewModel to do. */
internal sealed interface CalorieGoalsEvent {
    data object Reload : CalorieGoalsEvent

    data object OpenCreate : CalorieGoalsEvent

    data class OpenEdit(val goal: CalorieGoal) : CalorieGoalsEvent

    data object CloseEditor : CalorieGoalsEvent

    data class TypeChanged(val type: CalorieGoalType) : CalorieGoalsEvent

    data class DayChanged(val dayOfWeek: Int) : CalorieGoalsEvent

    data class SpecificDateChanged(val date: String) : CalorieGoalsEvent

    data class TargetChanged(val value: String) : CalorieGoalsEvent

    data class EffectiveFromChanged(val date: String) : CalorieGoalsEvent

    data object Save : CalorieGoalsEvent

    data object RequestDelete : CalorieGoalsEvent

    data object CancelDelete : CalorieGoalsEvent

    data object ConfirmDelete : CalorieGoalsEvent
}
