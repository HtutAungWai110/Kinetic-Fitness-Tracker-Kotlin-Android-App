package com.example.fitnessapp.ui.notifications

import com.example.fitnessapp.domain.model.AppNotification
import com.example.fitnessapp.domain.model.AuthFailure

internal data class NotificationsUiState(
    val notifications: List<AppNotification> = emptyList(),
    val isLoading: Boolean = true,
    val failure: AuthFailure? = null,
    val markingIds: Set<Long> = emptySet(),
    val isMarkingAll: Boolean = false,
)
