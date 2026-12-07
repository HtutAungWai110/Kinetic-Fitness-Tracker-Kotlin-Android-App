package com.example.fitnessapp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import android.util.Log
import com.example.fitnessapp.R
import com.example.fitnessapp.domain.model.AppNotification
import com.example.fitnessapp.notifications.IncomingNotificationBus
import com.example.fitnessapp.ui.theme.KineticSpacing
import kotlinx.coroutines.delay

private const val TOAST_MILLIS = 5_000L
private const val EXIT_MILLIS = 300L
private const val MAX_VISIBLE_TOASTS = 4

/**
 * In-app notification toaster.
 *
 * Toasts enter from the right edge at the top of the screen, stack downwards in
 * arrival order, fade out after a few seconds and can be closed by hand.
 * Rendered above the navigation host so it is visible on every screen.
 */
@Composable
internal fun NotificationToastHost(modifier: Modifier = Modifier) {
    val items = remember { mutableStateListOf<ToastItem>() }
    var nextKey by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        IncomingNotificationBus.events.collect { notification ->
            Log.d("NotificationToast", "Showing toast ${notification.id}")
            nextKey += 1
            items.add(ToastItem(key = nextKey, notification = notification))
            while (items.size > MAX_VISIBLE_TOASTS) {
                items.removeAt(0)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = KineticSpacing.lg, vertical = KineticSpacing.sm),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(KineticSpacing.sm),
    ) {
        items.forEach { item ->
            NotificationToast(
                key = item.key,
                notification = item.notification,
                onDismiss = { items.removeAll { it.key == item.key } },
            )
        }
    }
}

private data class ToastItem(val key: Long, val notification: AppNotification)

@Composable
private fun NotificationToast(
    key: Long,
    notification: AppNotification,
    onDismiss: () -> Unit,
) {
    val visibleState = remember(key) { MutableTransitionState(false) }

    LaunchedEffect(key) {
        visibleState.targetState = true
        delay(TOAST_MILLIS)
        visibleState.targetState = false
    }

    LaunchedEffect(key, visibleState.targetState) {
        if (!visibleState.targetState && visibleState.currentState) {
            delay(EXIT_MILLIS)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visibleState = visibleState,
        enter = slideInHorizontally(
            initialOffsetX = { it },
            animationSpec = tween(300),
        ) + fadeIn(tween(300)),
        exit = fadeOut(tween(EXIT_MILLIS.toInt())),
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 360.dp),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            shadowElevation = 10.dp,
        ) {
            Row(
                modifier = Modifier.padding(
                    start = KineticSpacing.md,
                    top = KineticSpacing.sm,
                    end = KineticSpacing.xs,
                    bottom = KineticSpacing.sm,
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(KineticSpacing.sm),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = notification.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = { visibleState.targetState = false }) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.notification_toast_close),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
