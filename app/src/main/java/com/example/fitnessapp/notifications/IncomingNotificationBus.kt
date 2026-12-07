package com.example.fitnessapp.notifications

import com.example.fitnessapp.domain.model.AppNotification
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Process-wide stream of notifications received while the app is in the
 * foreground, consumed by the in-app toaster.
 *
 * The FCM service and the Compose UI have no other link (the service is created
 * by the system), so a tiny singleton is the least machinery that works. It is
 * `tryEmit` with a buffered flow so the service never blocks on the UI.
 */
internal object IncomingNotificationBus {

    private val _events = MutableSharedFlow<AppNotification>(
        extraBufferCapacity = 16,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    val events: SharedFlow<AppNotification> = _events.asSharedFlow()

    fun emit(notification: AppNotification) {
        _events.tryEmit(notification)
    }
}
