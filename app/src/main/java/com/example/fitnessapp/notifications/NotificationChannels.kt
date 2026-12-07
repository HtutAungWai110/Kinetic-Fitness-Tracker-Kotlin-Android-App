package com.example.fitnessapp.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.example.fitnessapp.R

/** Notification channels required from Android O (API 26). */
internal object NotificationChannels {

    const val DEFAULT = "kinetic_default"

    fun ensure(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            DEFAULT,
            context.getString(R.string.notification_channel_default),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.notification_channel_default_description)
        }
        manager.createNotificationChannel(channel)
    }
}
