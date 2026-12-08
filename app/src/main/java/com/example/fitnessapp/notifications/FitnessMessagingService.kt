package com.example.fitnessapp.notifications

import android.util.Log
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import com.example.fitnessapp.FitnessApplication
import com.example.fitnessapp.data.local.FcmTokenStore
import com.example.fitnessapp.domain.model.AppNotification
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Receives FCM messages and registration-token rotations.
 *
 * In the foreground the message is shown as an in-app toaster (and cached);
 * otherwise it becomes a system notification. Both paths also cache it so the
 * notifications screen lists it until it is marked read.
 */
class FitnessMessagingService : FirebaseMessagingService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        scope.launch {
            FcmTokenStore(applicationContext).saveToken(token)
            (application as? FitnessApplication)?.container?.notificationRepository?.registerPushToken()
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val title = message.notification?.title ?: message.data[TITLE_KEY]
        val body = message.notification?.body
            ?: message.data[BODY_KEY]
            ?: message.data[MESSAGE_KEY]
            ?: return
        val notificationId = message.data[ID_KEY]?.toLongOrNull() ?: System.currentTimeMillis()
        val notification = AppNotification(
            id = notificationId,
            type = message.data[TYPE_KEY].orEmpty(),
            title = title,
            message = body,
            isRead = false,
            createdAt = null,
        )

        val app = application as? FitnessApplication
        val inForeground = ProcessLifecycleOwner.get().lifecycle.currentState
            .isAtLeast(Lifecycle.State.STARTED)
        Log.d(TAG, "Received $notificationId (foreground=$inForeground)")

        if (inForeground) {
            InAppNotificationBus.emit(
                InAppNotification(id = notificationId, message = body),
            )
        } else {
            runCatching { AppNotifier.show(applicationContext, title, body) }
                .onFailure { Log.w(TAG, "Could not post notification", it) }
        }

        if (app != null) {
            scope.launch { app.container.notificationRepository.saveIncoming(notification) }
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private companion object {
        const val TAG = "FitnessMessaging"
        const val TITLE_KEY = "title"
        const val BODY_KEY = "body"
        const val MESSAGE_KEY = "message"
        const val ID_KEY = "notification_id"
        const val TYPE_KEY = "type"
    }
}
