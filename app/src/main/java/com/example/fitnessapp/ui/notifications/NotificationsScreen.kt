package com.example.fitnessapp.ui.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitnessapp.R
import com.example.fitnessapp.domain.model.AppNotification
import com.example.fitnessapp.ui.auth.bannerMessage
import com.example.fitnessapp.ui.components.AuthBanner
import com.example.fitnessapp.ui.theme.KineticSpacing
import kotlinx.coroutines.delay

/** Time a row stays on screen before it is auto-marked read. */
private const val AUTO_MARK_DELAY_MILLIS = 800L

@Composable
internal fun NotificationsRoute(
    onBack: () -> Unit,
    viewModel: NotificationsViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    NotificationsScreen(
        state = state,
        onBack = onBack,
        onRefresh = viewModel::refresh,
        onMarkRead = viewModel::markRead,
        onMarkAllRead = viewModel::markAllRead,
        onNotificationVisible = viewModel::onNotificationVisible,
    )
}

@Composable
internal fun NotificationsScreen(
    state: NotificationsUiState,
    onBack: () -> Unit = {},
    onRefresh: () -> Unit = {},
    onMarkRead: (Long) -> Unit = {},
    onMarkAllRead: () -> Unit = {},
    onNotificationVisible: (Long) -> Unit = {},
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = KineticSpacing.lg),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = KineticSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(KineticSpacing.sm),
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                    )
                }
                Text(
                    text = stringResource(R.string.notifications_title).uppercase(),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                if (state.notifications.any { !it.isRead }) {
                    TextButton(onClick = onMarkAllRead, enabled = !state.isMarkingAll) {
                        Text(
                            text = stringResource(R.string.notifications_mark_all),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            Spacer(Modifier.height(KineticSpacing.sm))

            state.failure?.let { failure ->
                AuthBanner(message = failure.bannerMessage(), isError = true)
                TextButton(onClick = onRefresh) {
                    Text(text = stringResource(R.string.retry).uppercase())
                }
                Spacer(Modifier.height(KineticSpacing.sm))
            }

            when {
                state.isLoading && state.notifications.isEmpty() -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = KineticSpacing.section),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }

                state.notifications.isEmpty() -> EmptyNotifications()

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = KineticSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(KineticSpacing.sm),
                ) {
                    items(state.notifications, key = { it.id }) { notification ->
                        NotificationCard(
                            notification = notification,
                            isMarking = notification.id in state.markingIds,
                            onMarkRead = { onMarkRead(notification.id) },
                            onVisible = { onNotificationVisible(notification.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationCard(
    notification: AppNotification,
    isMarking: Boolean,
    onMarkRead: () -> Unit,
    onVisible: () -> Unit,
) {
    // Composed means visible in the lazy list: mark it read after a beat, like
    // social apps clear their badge when the row is on screen.
    LaunchedEffect(notification.id) {
        if (!notification.isRead) {
            delay(AUTO_MARK_DELAY_MILLIS)
            onVisible()
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = if (notification.isRead) {
            MaterialTheme.colorScheme.surfaceContainerLow
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        shadowElevation = if (notification.isRead) 1.dp else 4.dp,
        onClick = onMarkRead,
        enabled = !isMarking && !notification.isRead,
    ) {
        Row(
            modifier = Modifier.padding(KineticSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(KineticSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary.copy(
                    alpha = if (notification.isRead) 0.06f else 0.12f,
                ),
                contentColor = if (notification.isRead) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.primary
                },
            ) {
                Box(
                    modifier = Modifier.size(42.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Notifications,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = notification.type.takeIf { it.isNotBlank() }
                            ?.replace('.', ' ')
                            ?.uppercase()
                            ?: stringResource(R.string.notifications_generic_type),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (notification.isRead) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                    )
                    if (!notification.isRead) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                        )
                    }
                }
                Text(
                    text = notification.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (notification.isRead) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
                notification.createdAt?.let { createdAt ->
                    Text(
                        text = formatTimestamp(createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            when {
                isMarking -> CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
                )

                notification.isRead -> Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = stringResource(R.string.notifications_read),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )

                else -> Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = stringResource(R.string.notifications_mark_read),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun EmptyNotifications() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = KineticSpacing.section),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(KineticSpacing.sm),
    ) {
        Icon(
            imageVector = Icons.Rounded.Notifications,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(40.dp),
        )
        Text(
            text = stringResource(R.string.notifications_empty_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.notifications_empty_body),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/** `2026-12-07T12:00:00+00:00` -> `2026-12-07 12:00` without java.time (minSdk 24). */
private fun formatTimestamp(raw: String): String =
    raw.take(16).replace('T', ' ')
