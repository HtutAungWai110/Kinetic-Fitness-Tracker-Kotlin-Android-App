package com.example.fitnessapp.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.fitnessapp.R
import com.example.fitnessapp.domain.model.User
import com.example.fitnessapp.ui.theme.KineticHeaderControl
import com.example.fitnessapp.ui.theme.KineticHeaderControlBorder
import com.example.fitnessapp.ui.theme.KineticHeaderControlContent
import com.example.fitnessapp.ui.theme.KineticSpacing

/** The destinations in the KINETIC bottom bar. */
internal enum class KineticTab {
    Home,
    Personalize,
    History,
    Goals,
    Profile,
}

/** Brand mark and wordmark used at the top of the Home and goal headers. */
@Composable
internal fun KineticBrandRow() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(R.drawable.ic_kinetic_bolt),
            contentDescription = null,
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape),
        )
        Spacer(Modifier.width(KineticSpacing.sm))
        Text(
            text = stringResource(R.string.home_brand),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onPrimary,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
        )
    }
}

/** The signed-in account pill; tapping it opens the Profile page. */
@Composable
internal fun KineticAccountPill(
    user: User?,
    onClick: () -> Unit,
) {
    val name = user?.name?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.home_default_name)
    val email = user?.email?.takeIf { it.isNotBlank() }
        ?: stringResource(R.string.home_no_email)
    val avatar = user?.avatarUrl
    val initials = name.trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar()?.toString() }
        .joinToString("")
        .ifBlank { "?" }

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .background(KineticHeaderControl)
            .border(1.dp, KineticHeaderControlBorder.copy(alpha = 0.5f), CircleShape)
            .padding(start = 6.dp, end = 14.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(KineticHeaderControl)
                .border(1.dp, KineticHeaderControlContent, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (!avatar.isNullOrBlank()) {
                AsyncImage(
                    model = avatar,
                    contentDescription = stringResource(R.string.home_avatar_content_description),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .padding(1.dp)
                        .fillMaxSize()
                        .clip(CircleShape),
                )
            } else {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.labelMedium,
                    color = KineticHeaderControlContent,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        Spacer(Modifier.width(KineticSpacing.sm))
        Column {
            Text(
                text = name.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = KineticHeaderControlContent,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = email,
                style = MaterialTheme.typography.labelSmall,
                color = KineticHeaderControlContent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Header action circle (currently the notification bell). */
@Composable
internal fun KineticHeaderAction(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = KineticHeaderControl,
        contentColor = KineticHeaderControlContent,
        border = BorderStroke(1.dp, KineticHeaderControlBorder.copy(alpha = 0.5f)),
        modifier = Modifier.size(44.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/** The notification button, with an optional unread badge. */
@Composable
internal fun KineticNotificationButton(
    onClick: () -> Unit = {},
    unreadCount: Int = 0,
) {
    val description = if (unreadCount > 0) {
        stringResource(R.string.home_notifications_unread, unreadCount)
    } else {
        stringResource(R.string.home_notifications)
    }
    Box {
        KineticHeaderAction(
            icon = Icons.Rounded.Notifications,
            contentDescription = description,
            onClick = onClick,
        )
        if (unreadCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.error),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (unreadCount > 9) "9+" else unreadCount.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onError,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

/**
 * KINETIC bottom bar.
 */
@Composable
internal fun KineticBottomBar(
    current: KineticTab,
    onHome: () -> Unit,
    onPersonalize: () -> Unit,
    onHistory: () -> Unit,
    onGoals: () -> Unit,
    onProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 10.dp,
    ) {
        Row(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = KineticSpacing.lg, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(KineticSpacing.sm),
        ) {
            BottomBarItem(
                label = stringResource(R.string.nav_home),
                icon = Icons.Rounded.Home,
                selected = current == KineticTab.Home,
                onClick = onHome,
                modifier = Modifier.weight(1f),
            )
            BottomBarItem(
                label = stringResource(R.string.nav_personalize),
                icon = Icons.Rounded.Tune,
                selected = current == KineticTab.Personalize,
                onClick = onPersonalize,
                modifier = Modifier.weight(1f),
            )
            BottomBarItem(
                label = stringResource(R.string.nav_history),
                icon = Icons.Rounded.History,
                selected = current == KineticTab.History,
                onClick = onHistory,
                modifier = Modifier.weight(1f),
            )
            BottomBarItem(
                label = stringResource(R.string.nav_goals),
                icon = Icons.Rounded.LocalFireDepartment,
                selected = current == KineticTab.Goals,
                onClick = onGoals,
                modifier = Modifier.weight(1f),
            )
            BottomBarItem(
                label = stringResource(R.string.nav_profile),
                icon = Icons.Rounded.Person,
                selected = current == KineticTab.Profile,
                onClick = onProfile,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun BottomBarItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String? = null,
) {
    val background = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerLowest
    val content = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Column(
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .background(background)
            .padding(vertical = 8.dp, horizontal = KineticSpacing.xs)
            .semantics { role = Role.Tab },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = content,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (tag != null) {
            Text(
                text = tag.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) content.copy(alpha = 0.9f) else MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
