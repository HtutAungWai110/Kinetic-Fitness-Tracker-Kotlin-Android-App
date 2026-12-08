package com.example.fitnessapp

import android.app.Application
import android.util.Log
import com.example.fitnessapp.data.local.FcmTokenStore
import com.example.fitnessapp.di.AppContainer
import com.example.fitnessapp.di.DefaultAppContainer
import com.example.fitnessapp.data.sync.ActivitySyncScheduler
import com.example.fitnessapp.notifications.NotificationChannels
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

/**
 * Owns the dependency container for the process lifetime.
 *
 * [container] is `internal var` rather than `val` so instrumented tests can swap
 * in a fake without touching production wiring.
 */
class FitnessApplication : Application() {

    internal lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
        NotificationChannels.ensure(this)
        cacheFcmToken()
        registerPushTokenOnSession()
        // Drain anything queued in a previous run as soon as the network is back.
        ActivitySyncScheduler.schedule(this)
    }

    /**
     * Registers the device token whenever a session exists: on a restored
     * session at launch and again right after login. Failures are ignored here;
     * the token rotation listener and the next login retry.
     */
    private fun registerPushTokenOnSession() {
        appScope.launch {
            container.authRepository.observeSessionToken()
                .filterNotNull()
                .collect { container.notificationRepository.registerPushToken() }
        }
    }

    /**
     * The token service only fires when Firebase rotates the token, so the
     * current value is read once per process and cached for later registration.
     */
    private fun cacheFcmToken() {
        runCatching { FirebaseMessaging.getInstance() }
            .onFailure { error ->
                Log.w("FcmToken", "Firebase is not available on this device", error)
                return
            }
            .getOrNull()
            ?.token
            ?.addOnSuccessListener { token ->
                appScope.launch {
                    FcmTokenStore(this@FitnessApplication).saveToken(token)
                    container.notificationRepository.registerPushToken()
                }
            }
            ?.addOnFailureListener { error ->
                Log.w("FcmToken", "FCM token unavailable on this device", error)
            }
    }
}
