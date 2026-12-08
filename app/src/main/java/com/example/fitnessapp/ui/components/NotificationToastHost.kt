package com.example.fitnessapp.ui.components

import android.content.Context
import android.media.AudioManager
import android.media.Ringtone
import android.media.RingtoneManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.fitnessapp.notifications.InAppNotification
import com.example.fitnessapp.notifications.InAppNotificationAction
import com.example.fitnessapp.notifications.InAppNotificationBus
import com.example.fitnessapp.ui.theme.KineticSpacing
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

/** How long a pill stays fully visible before sliding back up. */
private const val SHOW_MILLIS = 5_000L

/**
 * In-app notification toaster.
 *
 * Notifications are queued in arrival order and shown one at a time: a pill
 * slides down from the top centre, stays briefly, then slides back up before
 * the next one is dequeued. Backend arrivals play the system notification sound
 * (unless the device is silenced); locally generated summaries stay quiet.
 */
@Composable
internal fun NotificationToastHost(
    modifier: Modifier = Modifier,
    onAction: (InAppNotificationAction) -> Unit = {},
) {
    val context = LocalContext.current
    val pending = remember { mutableStateListOf<ToastMessage>() }
    var current by remember { mutableStateOf<ToastMessage?>(null) }
    var nextKey by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        InAppNotificationBus.events.collect { notification ->
            NotificationSoundPlayer.play(context)
            nextKey += 1
            pending.add(ToastMessage(key = nextKey, notification = notification))
        }
    }

    // Dequeue the next pill only once the previous one has slid away.
    LaunchedEffect(current, pending.size) {
        if (current == null && pending.isNotEmpty()) {
            current = pending.removeAt(0)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(top = KineticSpacing.sm),
        contentAlignment = Alignment.TopCenter,
    ) {
        val toast = current
        if (toast != null) {
            ToastPill(
                toast = toast,
                onAction = onAction,
                onDismissed = { current = null },
            )
        }
    }
}

private data class ToastMessage(val key: Long, val notification: InAppNotification)

@Composable
private fun ToastPill(
    toast: ToastMessage,
    onAction: (InAppNotificationAction) -> Unit,
    onDismissed: () -> Unit,
) {
    val notification = toast.notification
    val visibleState = remember(toast.key) { MutableTransitionState(false) }
    var dismissedEarly by remember(toast.key) { mutableStateOf(false) }

    LaunchedEffect(toast.key) {
        visibleState.targetState = true
        withTimeoutOrNull(SHOW_MILLIS) {
            snapshotFlow { dismissedEarly }.first { it }
        }
        visibleState.targetState = false
        // Advance the queue only after the slide-up animation has settled.
        snapshotFlow { visibleState.isIdle }.first { it }
        onDismissed()
    }

    AnimatedVisibility(
        visibleState = visibleState,
        enter = slideInVertically(
            initialOffsetY = { -it },
            animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
        ),
        exit = slideOutVertically(
            targetOffsetY = { -it },
            animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        ),
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .padding(horizontal = KineticSpacing.lg)
                .then(
                    if (notification.action != null) {
                        Modifier.clickable {
                            dismissedEarly = true
                            onAction(notification.action)
                        }
                    } else {
                        Modifier
                    },
                ),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.inverseSurface,
            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            shadowElevation = 10.dp,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = KineticSpacing.md, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(KineticSpacing.sm),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.inversePrimary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = notification.message,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Plays the system notification sound, one at a time. */
private object NotificationSoundPlayer {

    private var ringtone: Ringtone? = null

    fun play(context: Context) {
        val audioManager = context.getSystemService(AudioManager::class.java) ?: return
        if (audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL) return

        runCatching {
            ringtone?.stop()
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION) ?: return
            ringtone = RingtoneManager.getRingtone(context.applicationContext, uri)?.also { it.play() }
        }
    }
}
