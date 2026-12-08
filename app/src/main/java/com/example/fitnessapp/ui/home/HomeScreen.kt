package com.example.fitnessapp.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fitnessapp.R
import com.example.fitnessapp.domain.model.ActivityType
import com.example.fitnessapp.domain.model.CalorieGoalType
import com.example.fitnessapp.domain.model.DailyCalorieSummary
import com.example.fitnessapp.domain.model.ResolvedGoal
import com.example.fitnessapp.domain.model.User
import com.example.fitnessapp.ui.auth.bannerMessage
import com.example.fitnessapp.ui.components.AuthBanner
import com.example.fitnessapp.ui.components.KineticAccountPill
import com.example.fitnessapp.ui.components.KineticBottomBar
import com.example.fitnessapp.ui.components.KineticBrandRow
import com.example.fitnessapp.ui.components.KineticNotificationButton
import com.example.fitnessapp.ui.components.KineticPrimaryButton
import com.example.fitnessapp.ui.components.KineticTab
import com.example.fitnessapp.ui.theme.FitnessAppTheme
import com.example.fitnessapp.notifications.InAppNotification
import com.example.fitnessapp.notifications.InAppNotificationAction
import com.example.fitnessapp.notifications.InAppNotificationBus
import com.example.fitnessapp.notifications.NotificationPermissionPrompt
import com.example.fitnessapp.ui.theme.KineticSpacing
import com.example.fitnessapp.ui.theme.KineticTypography
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

@Composable
internal fun HomeRoute(
    onProfileClick: () -> Unit,
    onGoalsClick: () -> Unit,
    onHistoryClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onActivityClick: (com.example.fitnessapp.domain.model.ActivityType) -> Unit = {},
    onPersonalizeClick: () -> Unit = {},
    viewModel: HomeViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Ask once, after login, so "allow notifications" has visible context.
    NotificationPermissionPrompt()

    // The daily welcome summary is produced once by the ViewModel; this turns
    // it into a pill and clears it so a resume does not show it again.
    val context = LocalContext.current
    LaunchedEffect(state.welcomeToast) {
        val toast = state.welcomeToast ?: return@LaunchedEffect
        val firstName = state.user?.name
            ?.trim()
            ?.substringBefore(' ')
            ?.takeIf { it.isNotBlank() }
            ?: context.getString(R.string.home_default_name)
        val message = when (toast) {
            is HomeWelcomeToast.Remaining -> context.getString(
                R.string.home_welcome_remaining,
                firstName,
                toast.kcalLeft,
            )
            HomeWelcomeToast.GoalMet -> context.getString(R.string.home_welcome_goal_met)
            HomeWelcomeToast.NoGoal -> context.getString(R.string.home_welcome_no_goal)
        }
        InAppNotificationBus.emit(
            InAppNotification(
                id = System.currentTimeMillis(),
                message = message,
                action = if (toast is HomeWelcomeToast.NoGoal) {
                    InAppNotificationAction.OpenCalorieGoals
                } else {
                    null
                },
            ),
        )
        viewModel.consumeWelcomeToast()
    }

    // Reload on every resume: returning from the goal editor must show the new
    // target without a manual refresh.
    LifecycleResumeEffect(Unit) {
        viewModel.reload()
        onPauseOrDispose { }
    }

    HomeScreen(
        state = state,
        onProfileClick = onProfileClick,
        onGoalsClick = onGoalsClick,
        onHistoryClick = onHistoryClick,
        onNotificationsClick = onNotificationsClick,
        onActivityClick = onActivityClick,
        onRetry = viewModel::reload,
        onRoutineClick = viewModel::onRoutineClick,
        onRoutineMark = viewModel::markRoutineDone,
        onUndoRoutine = viewModel::undoRoutineDone,
        onRoutineDismiss = viewModel::dismissRoutineAction,
        onAddRoutine = viewModel::addRoutineForActivity,
        onPersonalizeClick = onPersonalizeClick,
    )
}

@Composable
internal fun HomeScreen(
    state: HomeUiState,
    onProfileClick: () -> Unit = {},
    onGoalsClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onActivityClick: (com.example.fitnessapp.domain.model.ActivityType) -> Unit = {},
    onRetry: () -> Unit = {},
    onRoutineClick: (com.example.fitnessapp.domain.model.RoutineItem) -> Unit = {},
    onRoutineMark: (com.example.fitnessapp.domain.model.RoutineItem) -> Unit = {},
    onUndoRoutine: (com.example.fitnessapp.domain.model.RoutineItem) -> Unit = {},
    onRoutineDismiss: () -> Unit = {},
    onAddRoutine: (com.example.fitnessapp.domain.model.ActivityType) -> Unit = {},
    onPersonalizeClick: () -> Unit = {},
) {
    val undoRoutine: (com.example.fitnessapp.domain.model.RoutineItem) -> Unit = onUndoRoutine
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            KineticBottomBar(
                current = KineticTab.Home,
                onHome = {},
                onPersonalize = onPersonalizeClick,
                onHistory = onHistoryClick,
                onGoals = onGoalsClick,
                onProfile = onProfileClick,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
        ) {
            HomeHeader(
                user = state.user,
                state = state,
                onProfileClick = onProfileClick,
                onNotificationsClick = onNotificationsClick,
            )
            HomeBody(
                state = state,
                onGoalsClick = onGoalsClick,
                onActivityClick = onActivityClick,
                onRetry = onRetry,
                onRoutineClick = onRoutineClick,
                onRoutineMark = onRoutineMark,
                onRoutineUndo = undoRoutine,
                onRoutineDismiss = onRoutineDismiss,
                onAddRoutine = onAddRoutine,
                onPersonalizeClick = onPersonalizeClick,
            )
        }
    }
}

@Composable
private fun HomeHeader(
    user: User?,
    state: HomeUiState,
    onProfileClick: () -> Unit,
    onNotificationsClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = KineticSpacing.lg)
            .padding(top = KineticSpacing.lg, bottom = KineticSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(KineticSpacing.lg),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KineticAccountPill(user = user, onClick = onProfileClick)
            KineticNotificationButton(
                onClick = onNotificationsClick,
                unreadCount = state.unreadNotifications,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(KineticSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(KineticSpacing.sm),
            ) {
                KineticBrandRow()
                Column(verticalArrangement = Arrangement.spacedBy(KineticSpacing.xs)) {
                    Text(
                        text = buildString {
                            append(stringResource(R.string.home_welcome_uppercase))
                            append('\n')
                            append(
                                user?.name
                                    ?.trim()
                                    ?.split(Regex("\\s+"))
                                    ?.firstOrNull()
                                    ?.takeIf { it.isNotBlank() }
                                    ?.uppercase()
                                    ?: stringResource(R.string.home_default_name).uppercase(),
                            )
                            append('.')
                        },
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp,
                    )
                    Text(
                        text = stringResource(R.string.home_welcome_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                    )
                }
            }

            CalorieRing(
                burned = state.burnedCalories,
                target = state.primaryGoal?.targetCalories ?: 0,
            )
        }
    }
}

@Composable
internal fun CalorieRing(
    burned: Int,
    target: Int,
) {
    val progress = if (target > 0) {
        (burned.toFloat() / target).coerceIn(0f, 1f)
    } else {
        0f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "calorieRingProgress",
    )
    val percent = if (target > 0) (burned * 100f / target).roundToInt() else 0
    val ringColor = MaterialTheme.colorScheme.onPrimary

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier.size(112.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 8.dp.toPx()
                val inset = stroke / 2
                val arcSize = Size(size.width - stroke, size.height - stroke)
                drawArc(
                    color = ringColor.copy(alpha = 0.25f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
                if (animatedProgress > 0f) {
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = formatCount(burned),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = if (target > 0) {
                        stringResource(R.string.home_calories_target, formatCount(target))
                    } else {
                        stringResource(R.string.home_calories_no_goal)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                )
            }
        }

        Text(
            text = if (target > 0) {
                stringResource(R.string.home_today_progress, percent)
            } else {
                stringResource(R.string.home_today_no_goal)
            },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 10.dp, vertical = 2.dp),
        )
    }
}

@Composable
private fun HomeBody(
    state: HomeUiState,
    onGoalsClick: () -> Unit,
    onActivityClick: (com.example.fitnessapp.domain.model.ActivityType) -> Unit,
    onRetry: () -> Unit,
    onRoutineClick: (com.example.fitnessapp.domain.model.RoutineItem) -> Unit,
    onRoutineMark: (com.example.fitnessapp.domain.model.RoutineItem) -> Unit,
    onRoutineUndo: (com.example.fitnessapp.domain.model.RoutineItem) -> Unit,
    onRoutineDismiss: () -> Unit,
    onAddRoutine: (com.example.fitnessapp.domain.model.ActivityType) -> Unit,
    onPersonalizeClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = KineticSpacing.lg)
            .padding(top = KineticSpacing.lg, bottom = KineticSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(KineticSpacing.md),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = stringResource(R.string.home_calorie_goals_title).uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(
                    R.string.home_calories_burned,
                    formatCount(state.burnedCalories),
                ),
                style = KineticTypography.monoMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        state.failure?.let { failure ->
            AuthBanner(message = failure.bannerMessage(), isError = true)
            TextButton(onClick = onRetry) {
                Text(text = stringResource(R.string.retry).uppercase())
            }
        }

        when {
            state.isLoading && state.summary == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = KineticSpacing.xl),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }

            state.goals.isEmpty() -> EmptyGoalsCard(onSetGoal = onGoalsClick)

            else -> state.goals.forEach { goal ->
                GoalProgressCard(
                    goal = goal,
                    burned = state.burnedCalories,
                )
            }
        }

        RoutineSection(
            items = state.routineItems,
            goalTarget = state.primaryGoal?.targetCalories ?: 0,
            burnedCalories = state.burnedCalories,
            selectedRoutineId = state.selectedRoutineId,
            completedRoutineIds = state.completedRoutineIds,
            isLoading = state.isRoutineLoading,
            completingRoutineId = state.completingRoutineId,
            onRoutineClick = onRoutineClick,
            onMark = onRoutineMark,
            onUndo = { routine -> onRoutineUndo(routine) },
            onDismiss = onRoutineDismiss,
            onAddRoutine = onAddRoutine,
            onPersonalize = onPersonalizeClick,
        )

        ActivitiesSection(onActivityClick = onActivityClick)
    }
}

@Composable
private fun GoalProgressCard(
    goal: ResolvedGoal,
    burned: Int,
) {
    val target = goal.targetCalories
    val progress = if (target > 0) {
        (burned.toFloat() / target).coerceIn(0f, 1f)
    } else {
        0f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "goalCardProgress",
    )
    val percent = if (target > 0) (burned * 100f / target).roundToInt() else 0
    val left = (target - burned).coerceAtLeast(0)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier.padding(KineticSpacing.md),
            verticalArrangement = Arrangement.spacedBy(KineticSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(KineticSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = goalIcon(goal.type),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = goalTitle(goal.type),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Text(
                    text = stringResource(R.string.home_percent, percent),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(horizontal = 10.dp, vertical = 2.dp),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(
                        R.string.home_calories_ratio,
                        formatCount(burned),
                        formatCount(target),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = if (left == 0) {
                        stringResource(R.string.home_goal_met)
                    } else {
                        stringResource(R.string.home_goal_left, formatCount(left))
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun EmptyGoalsCard(onSetGoal: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier.padding(KineticSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(KineticSpacing.sm),
        ) {
            Text(
                text = stringResource(R.string.home_goals_empty_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.home_goals_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(KineticSpacing.xs))
            KineticPrimaryButton(
                text = stringResource(R.string.home_goals_empty_cta),
                onClick = onSetGoal,
            )
        }
    }
}

@Composable
private fun ActivitiesSection(
    onActivityClick: (ActivityType) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(KineticSpacing.md)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = stringResource(R.string.home_activities_title).uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.home_activities_count).uppercase(),
                style = KineticTypography.monoMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        val items = ActivityType.entries
        items.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(KineticSpacing.sm),
            ) {
                rowItems.forEach { type ->
                    ActivityCard(
                        type = type,
                        onClick = { onActivityClick(type) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ActivityCard(
    type: ActivityType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 4.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Image(
                painter = painterResource(activityArtwork(type)),
                contentDescription = null,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp)),
                contentScale = ContentScale.Crop,
            )
            Text(
                text = activityDisplayName(type).uppercase(),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

private fun activityArtwork(type: ActivityType): Int = when (type) {
    ActivityType.Walking -> R.drawable.activity_walking
    ActivityType.Running -> R.drawable.activity_running
    ActivityType.Cycling -> R.drawable.activity_cycling
    ActivityType.Swimming -> R.drawable.activity_swimming
    ActivityType.StrengthTraining -> R.drawable.activity_weight_lifting
    ActivityType.Hiit -> R.drawable.activity_hiit
    ActivityType.JumpRope -> R.drawable.activity_jump_rope
    ActivityType.Rowing -> R.drawable.activity_rowing
    ActivityType.Elliptical -> R.drawable.activity_elliptical
    ActivityType.Yoga -> R.drawable.activity_yoga
}

@Composable
private fun activityDisplayName(type: ActivityType): String = when (type) {
    ActivityType.Walking -> stringResource(R.string.activity_walking)
    ActivityType.Running -> stringResource(R.string.activity_running)
    ActivityType.Cycling -> stringResource(R.string.activity_cycling)
    ActivityType.Swimming -> stringResource(R.string.activity_swimming)
    ActivityType.StrengthTraining -> stringResource(R.string.activity_strength_training)
    ActivityType.Hiit -> stringResource(R.string.activity_hiit)
    ActivityType.JumpRope -> stringResource(R.string.activity_jump_rope)
    ActivityType.Rowing -> stringResource(R.string.activity_rowing)
    ActivityType.Elliptical -> stringResource(R.string.activity_elliptical)
    ActivityType.Yoga -> stringResource(R.string.activity_yoga)
}

@Composable
private fun goalTitle(type: CalorieGoalType?): String = when (type) {
    CalorieGoalType.Default -> stringResource(R.string.home_goal_type_default)
    CalorieGoalType.Weekday -> stringResource(R.string.home_goal_type_weekday)
    CalorieGoalType.SpecificDate -> stringResource(R.string.home_goal_type_specific)
    null -> stringResource(R.string.home_goal_type_unknown)
}

private fun goalIcon(type: CalorieGoalType?): ImageVector = when (type) {
    CalorieGoalType.Default -> Icons.Filled.LocalFireDepartment
    CalorieGoalType.Weekday -> Icons.Filled.DateRange
    CalorieGoalType.SpecificDate -> Icons.Filled.CalendarMonth
    null -> Icons.Filled.LocalFireDepartment
}

private fun formatCount(value: Int): String =
    NumberFormat.getIntegerInstance(Locale.getDefault()).format(value)

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    FitnessAppTheme {
        HomeScreen(
            state = HomeUiState(
                user = User(
                    id = 1,
                    name = "Maya Lin",
                    email = "maya.lin@kinetic.run",
                    avatarUrl = null,
                    emailVerified = true,
                ),
                summary = DailyCalorieSummary(
                    date = "2026-12-05",
                    totalCaloriesBurned = 2450,
                    goals = listOf(
                        ResolvedGoal(
                            id = 1,
                            targetCalories = 3000,
                            type = CalorieGoalType.SpecificDate,
                            achieved = false,
                        ),
                        ResolvedGoal(
                            id = 2,
                            targetCalories = 4000,
                            type = CalorieGoalType.Weekday,
                            achieved = false,
                        ),
                    ),
                ),
            ),
        )
    }
}

@Composable
private fun RoutineSection(
    items: List<com.example.fitnessapp.domain.model.RoutineItem>,
    goalTarget: Int,
    burnedCalories: Int,
    selectedRoutineId: Long?,
    completedRoutineIds: Set<Long>,
    isLoading: Boolean,
    completingRoutineId: Long?,
    onRoutineClick: (com.example.fitnessapp.domain.model.RoutineItem) -> Unit,
    onMark: (com.example.fitnessapp.domain.model.RoutineItem) -> Unit,
    onUndo: (com.example.fitnessapp.domain.model.RoutineItem) -> Unit,
    onDismiss: () -> Unit,
    onAddRoutine: (ActivityType) -> Unit,
    onPersonalize: () -> Unit = {},
) {
    Column(verticalArrangement = Arrangement.spacedBy(KineticSpacing.sm)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(KineticSpacing.sm)) {
            Text(
                text = stringResource(R.string.home_routine_title).uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                Text(
                    text = stringResource(R.string.home_routine_personalized).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }

        if (isLoading && items.isEmpty()) {
            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.primary)
        } else if (items.isEmpty()) {
            Text(
                text = stringResource(R.string.home_routine_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = onPersonalize) {
                Text(stringResource(R.string.home_routine_personalize).uppercase())
            }
        } else {
            val estimatedTotal = items.sumOf { estimateRoutineCalories(it) }
            val remaining = (goalTarget - burnedCalories).coerceAtLeast(0)
            if (goalTarget > 0) {
                RoutineGoalCompareRing(
                    estimated = estimatedTotal,
                    goal = goalTarget,
                    onTrack = estimatedTotal >= remaining,
                )
            } else {
                Text(
                    text = stringResource(R.string.home_routine_estimated) + ": ${formatCount(estimatedTotal)} kcal",
                    style = KineticTypography.monoMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items.forEach { item ->
                val selected = selectedRoutineId == item.id
                val done = completedRoutineIds.contains(item.id)
                RoutineRow(
                    item = item,
                    selected = selected,
                    done = done,
                    busy = completingRoutineId == item.id,
                    onClick = { onRoutineClick(item) },
                    onMark = { onMark(item) },
                    onUndo = { onUndo(item) },
                    onDismiss = onDismiss,
                )
            }
        }
    }


}

@Composable
private fun RoutineRow(
    item: com.example.fitnessapp.domain.model.RoutineItem,
    selected: Boolean,
    done: Boolean,
    busy: Boolean,
    onClick: () -> Unit,
    onMark: () -> Unit,
    onUndo: () -> Unit,
    onDismiss: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(enabled = !busy, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (done) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 3.dp,
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Image(
                        painter = painterResource(activityArtwork(item.activityType)),
                        contentDescription = null,
                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)),
                        contentScale = ContentScale.Crop,
                    )
                    Column {
                        Text(text = item.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            text = "${item.durationMinutes} min · ${formatCount(estimateRoutineCalories(item))} kcal",
                            style = KineticTypography.monoMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (done) {
                    Text(stringResource(R.string.home_routine_done).uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
            if (selected && !done) {
                Row(horizontalArrangement = Arrangement.spacedBy(KineticSpacing.sm)) {
                    Surface(
                        modifier = Modifier.weight(1f).clickable(enabled = !busy, onClick = onMark),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary,
                    ) {
                        Box(Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                            if (busy) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            else Text(stringResource(R.string.home_routine_mark_done).uppercase(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f).clickable(enabled = !busy, onClick = onDismiss),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Box(Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                            Text(stringResource(R.string.home_routine_cancel).uppercase(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
            if (selected && done) {
                Row(horizontalArrangement = Arrangement.spacedBy(KineticSpacing.sm)) {
                    Surface(
                        modifier = Modifier.weight(1f).clickable(enabled = !busy, onClick = onUndo),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary,
                    ) {
                        Box(Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                            if (busy) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            else Text(stringResource(R.string.home_routine_undo).uppercase(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f).clickable(enabled = !busy, onClick = onDismiss),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Box(Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                            Text(stringResource(R.string.home_routine_cancel).uppercase(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }
}

private fun estimateRoutineCalories(item: com.example.fitnessapp.domain.model.RoutineItem): Int {
    val met = when (item.activityType) {
        ActivityType.Walking -> 3.5
        ActivityType.Running -> 9.0
        ActivityType.Cycling -> 6.8
        ActivityType.Swimming -> 7.0
        ActivityType.StrengthTraining -> 5.0
        ActivityType.Hiit -> 8.0
        ActivityType.JumpRope -> 11.8
        ActivityType.Rowing -> 7.0
        ActivityType.Elliptical -> 5.0
        ActivityType.Yoga -> 3.0
    }
    // rough estimate using 70kg default when profile weight unknown on client; server computes real value on log.
    return kotlin.math.round((met * 70.0 * item.durationMinutes) / 60.0).toInt()
}

@Composable
private fun RoutineGoalCompareRing(
    estimated: Int,
    goal: Int,
    onTrack: Boolean,
) {
    val progress = if (goal > 0) (estimated.toFloat() / goal).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "routineCompareProgress",
    )
    val ringColor = if (onTrack) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
    val track = MaterialTheme.colorScheme.surfaceContainerHigh
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 4.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(modifier = Modifier.size(88.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 9.dp.toPx()
                    val inset = stroke / 2
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    drawArc(color = track, startAngle = -90f, sweepAngle = 360f, useCenter = false, topLeft = Offset(inset, inset), size = arcSize, style = Stroke(width = stroke, cap = StrokeCap.Round))
                    if (animatedProgress > 0f) {
                        drawArc(color = ringColor, startAngle = -90f, sweepAngle = 360f * animatedProgress, useCenter = false, topLeft = Offset(inset, inset), size = arcSize, style = Stroke(width = stroke, cap = StrokeCap.Round))
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "${(animatedProgress * 100).roundToInt()}%", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = stringResource(R.string.routine_compare_title).uppercase(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = "${formatCount(estimated)} / ${formatCount(goal)} kcal",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = if (onTrack) stringResource(R.string.home_routine_on_track) else stringResource(R.string.home_routine_remaining_to_goal, formatCount((goal - estimated).coerceAtLeast(0))),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (onTrack) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
