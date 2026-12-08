package com.example.fitnessapp.ui.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitnessapp.R
import com.example.fitnessapp.domain.model.AppNotification
import com.example.fitnessapp.domain.model.GoalDates
import com.example.fitnessapp.ui.auth.bannerMessage
import com.example.fitnessapp.ui.theme.KineticSpacing
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.delay

/** Time a row stays on screen before it is auto-marked read. */
private const val AUTO_MARK_DELAY_MILLIS = 800L

private enum class NotificationFilter { All, Goals }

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
    var filter by rememberSaveable { mutableStateOf(NotificationFilter.All) }
    val unreadCount = state.notifications.count { !it.isRead }
    val visible = state.notifications.filter { notification ->
        filter == NotificationFilter.All || notification.type.contains("goal", ignoreCase = true)
    }
    val today = GoalDates.today()
    val todayItems = visible.filter { it.createdAt?.take(10) == today || it.createdAt == null }
    val earlierItems = visible.filterNot { it.createdAt?.take(10) == today || it.createdAt == null }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            NotificationsHeader(
                unreadCount = unreadCount,
                isMarkingAll = state.isMarkingAll,
                onBack = onBack,
                onMarkAllRead = onMarkAllRead,
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = KineticSpacing.lg)
                    .padding(top = KineticSpacing.md),
                verticalArrangement = Arrangement.spacedBy(KineticSpacing.md),
            ) {
                FilterTabs(
                    selected = filter,
                    onSelect = { filter = it },
                )

                state.failure?.let { failure ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(KineticSpacing.md),
                            verticalArrangement = Arrangement.spacedBy(KineticSpacing.xs),
                        ) {
                            Text(failure.bannerMessage(), style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = stringResource(R.string.retry).uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                    .clickableNoRipple(onClick = onRefresh),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(KineticSpacing.md))

            when {
                state.isLoading && state.notifications.isEmpty() -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = KineticSpacing.section),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }

                visible.isEmpty() -> EmptyNotifications()

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = KineticSpacing.lg,
                        end = KineticSpacing.lg,
                        bottom = KineticSpacing.xl,
                    ),
                    verticalArrangement = Arrangement.spacedBy(KineticSpacing.sm),
                ) {
                    if (todayItems.isNotEmpty()) {
                        item(key = "today") {
                            SectionHeader(
                                title = stringResource(R.string.notifications_today),
                                trailing = formatSectionTime(today),
                            )
                        }
                        items(todayItems, key = { it.id }) { notification ->
                            NotificationCard(
                                notification = notification,
                                isMarking = notification.id in state.markingIds,
                                onClick = { onMarkRead(notification.id) },
                                onVisible = { onNotificationVisible(notification.id) },
                            )
                        }
                    }

                    if (earlierItems.isNotEmpty()) {
                        item(key = "earlier") {
                            SectionHeader(
                                title = stringResource(R.string.notifications_earlier),
                                trailing = null,
                            )
                        }
                        items(earlierItems, key = { it.id }) { notification ->
                            NotificationCard(
                                notification = notification,
                                isMarking = notification.id in state.markingIds,
                                onClick = { onMarkRead(notification.id) },
                                onVisible = { onNotificationVisible(notification.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationsHeader(
    unreadCount: Int,
    isMarkingAll: Boolean,
    onBack: () -> Unit,
    onMarkAllRead: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = KineticSpacing.lg)
            .padding(top = KineticSpacing.lg, bottom = KineticSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(KineticSpacing.md),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Surface(
                onClick = onMarkAllRead,
                enabled = !isMarkingAll && unreadCount > 0,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DoneAll,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.notifications_mark_all).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(KineticSpacing.sm),
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = stringResource(R.string.notifications_title).uppercase(),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.weight(1f),
            )
            if (unreadCount > 0) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,
                ) {
                    Text(
                        text = stringResource(R.string.notifications_unread_badge, unreadCount)
                            .uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterTabs(
    selected: NotificationFilter,
    onSelect: (NotificationFilter) -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            FilterTab(
                label = stringResource(R.string.notifications_filter_all),
                selected = selected == NotificationFilter.All,
                onClick = { onSelect(NotificationFilter.All) },
                modifier = Modifier.weight(1f),
            )
            FilterTab(
                label = stringResource(R.string.notifications_filter_goals),
                selected = selected == NotificationFilter.Goals,
                onClick = { onSelect(NotificationFilter.Goals) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun FilterTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        contentColor = if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        modifier = modifier,
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 8.dp),
        )
    }
}

@Composable
private fun SectionHeader(title: String, trailing: String?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = KineticSpacing.sm, bottom = KineticSpacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (trailing != null) {
            Text(
                text = trailing.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun NotificationCard(
    notification: AppNotification,
    isMarking: Boolean,
    onClick: () -> Unit,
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

    // Stitch: unread cards sit on the lightest surface with a stronger shadow,
    // read cards recede into the tinted container with a soft one.
    Surface(
        onClick = onClick,
        enabled = !isMarking && !notification.isRead,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (notification.isRead) {
            MaterialTheme.colorScheme.surfaceContainerLow
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        shadowElevation = if (notification.isRead) 1.dp else 4.dp,
    ) {
        Row(
            modifier = Modifier.padding(KineticSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(KineticSpacing.md),
            verticalAlignment = Alignment.Top,
        ) {
            Surface(
                shape = CircleShape,
                color = if (notification.isRead) {
                    MaterialTheme.colorScheme.surfaceContainerHighest
                } else {
                    MaterialTheme.colorScheme.primary
                },
                contentColor = if (notification.isRead) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onPrimary
                },
                modifier = Modifier.size(44.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = notification.type.icon(),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(KineticSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = notification.title
                            ?.takeIf { it.isNotBlank() }
                            ?: notification.type.label(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    notification.createdAt?.let { createdAt ->
                        Text(
                            text = relativeTime(createdAt),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (!notification.isRead) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                        )
                    }
                }
                Text(
                    text = notification.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (isMarking) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary,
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
            .padding(horizontal = KineticSpacing.lg)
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

private fun String.label(): String = when {
    isBlank() -> "Update"
    contains("goal") -> "Goal update"
    contains("achievement") || contains("best") -> "Achievement"
    contains("routine") -> "Routine"
    contains("account") || contains("email") || contains("auth") -> "Account"
    else -> replace('.', ' ').replace('_', ' ')
}

private fun String.icon(): ImageVector = when {
    contains("goal") -> Icons.Filled.LocalFireDepartment
    contains("routine") -> Icons.Filled.DateRange
    contains("account") || contains("email") || contains("auth") -> Icons.Filled.MarkEmailRead
    contains("achievement") || contains("best") -> Icons.Filled.Bolt
    contains("week") || contains("summary") || contains("analytics") -> Icons.Filled.Insights
    else -> Icons.Rounded.Notifications
}

@Composable
private fun formatSectionTime(today: String): String {
    val parsed = runCatching {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(today)
    }.getOrNull() ?: return today
    return SimpleDateFormat("MMM d", Locale.US).format(parsed).uppercase(Locale.US)
}

/**
 * `2026-12-07T12:00:00+00:00` -> `2m`, `1h`, `3d`.
 *
 * Parsed without `java.time` (minSdk 24) from the UTC instant the API sends.
 */
@Composable
private fun relativeTime(createdAt: String): String {
    if (createdAt.length < 19) return ""
    val parsed = runCatching {
        val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
        format.timeZone = TimeZone.getTimeZone("UTC")
        format.parse(createdAt.take(19))?.time
    }.getOrNull() ?: return ""

    val minutes = ((System.currentTimeMillis() - parsed).coerceAtLeast(0)) / 60_000
    return when {
        minutes < 1 -> stringResource(R.string.notifications_time_now)
        minutes < 60 -> stringResource(R.string.notifications_time_minutes, minutes)
        minutes < 24 * 60 -> stringResource(R.string.notifications_time_hours, minutes / 60)
        else -> stringResource(R.string.notifications_time_days, minutes / (24 * 60))
    }
}

/** Clickable without the ripple, for inline text actions. */
@Composable
private fun Modifier.clickableNoRipple(onClick: () -> Unit): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    return clickable(
        interactionSource = interactionSource,
        indication = null,
        onClick = onClick,
    )
}