package com.example.fitnessapp.notifications

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/** What tapping an in-app notification should do. */
enum class InAppNotificationAction {
    OpenCalorieGoals,
}

/**
 * A message for the in-app toaster.
 *
 * Unlike [com.example.fitnessapp.domain.model.AppNotification] this is not
 * persisted: it is a transient pill, either forwarded from FCM or generated
 * locally by a screen (e.g. the welcome summary on Home).
 */
data class InAppNotification(
    val id: Long,
    val message: String,
    val action: InAppNotificationAction? = null,
)

/**
 * Process-wide stream of in-app notifications, consumed by the toaster.
 *
 * The FCM service and the Compose UI have no other link (the service is created
 * by the system), so a tiny singleton is the least machinery that works. It is
 * `tryEmit` with a buffered flow so producers never block on the UI.
 */
internal object InAppNotificationBus {

    private val _events = MutableSharedFlow<InAppNotification>(
        extraBufferCapacity = 16,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    val events: SharedFlow<InAppNotification> = _events.asSharedFlow()

    fun emit(notification: InAppNotification) {
        _events.tryEmit(notification)
    }
}
