package com.example.fitnessapp.ui.home

import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.DailyCalorieSummary
import com.example.fitnessapp.domain.model.ResolvedGoal
import com.example.fitnessapp.domain.model.RoutineItem
import com.example.fitnessapp.domain.model.User

/**
 * The Home screen: the signed-in user plus today's burn total and goal tiers.
 *
 * [primaryGoal] is the lowest resolved target, which is the one the header ring
 * measures against; the cards list every tier the server returned.
 */
internal data class HomeUiState(
    val user: User? = null,
    val summary: DailyCalorieSummary? = null,
    val isLoading: Boolean = false,
    val failure: AuthFailure? = null,
    val routineItems: List<RoutineItem> = emptyList(),
    val isRoutineLoading: Boolean = false,
    val selectedRoutineId: Long? = null,
    val completedRoutineLogIds: Map<Long, Long> = emptyMap(), // routineId -> activityLogId
    val routineActionError: AuthFailure? = null,
    val completingRoutineId: Long? = null,
    val unreadNotifications: Int = 0,
    /** One-shot welcome summary; the route shows it and calls `consumeWelcomeToast`. */
    val welcomeToast: HomeWelcomeToast? = null,
) {
    val completedRoutineIds: Set<Long> get() = completedRoutineLogIds.keys
    val burnedCalories: Int get() = summary?.totalCaloriesBurned ?: 0

    val goals: List<ResolvedGoal>
        get() = summary?.goals.orEmpty().sortedBy { it.targetCalories }

    val primaryGoal: ResolvedGoal? get() = goals.firstOrNull()
}

/**
 * The once-a-day welcome summary shown as an in-app toaster after the goals
 * load. Structured rather than pre-formatted so the ViewModel stays free of
 * `strings.xml` and the composable owns the wording.
 */
internal sealed interface HomeWelcomeToast {
    data class Remaining(val kcalLeft: Int) : HomeWelcomeToast
    data object GoalMet : HomeWelcomeToast
    data object NoGoal : HomeWelcomeToast
}
