package com.example.fitnessapp.ui.history

import com.example.fitnessapp.domain.model.AuthFailure
import com.example.fitnessapp.domain.model.DailyCalorieSummary

internal data class HistoryUiState(
    val selectedDate: String = "",
    val isLoading: Boolean = true,
    val summary: DailyCalorieSummary? = null,
    val failure: AuthFailure? = null,
    val selectedActivityId: Long? = null,
    val deletingActivityId: Long? = null,
    val actionError: AuthFailure? = null,
)

internal sealed interface HistoryEvent {
    data object PreviousDay : HistoryEvent
    data object NextDay : HistoryEvent
    data object Retry : HistoryEvent
    data class SelectActivity(val activityId: Long) : HistoryEvent
    data object DismissAction : HistoryEvent
    data class DeleteActivity(val activityId: Long) : HistoryEvent
}
