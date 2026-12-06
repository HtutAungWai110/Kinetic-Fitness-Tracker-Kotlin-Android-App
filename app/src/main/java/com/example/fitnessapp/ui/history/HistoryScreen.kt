package com.example.fitnessapp.ui.history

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons

import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitnessapp.R
import com.example.fitnessapp.domain.model.ActivityType
import com.example.fitnessapp.domain.model.DailyActivity
import com.example.fitnessapp.domain.model.DailyCalorieSummary
import com.example.fitnessapp.domain.model.ResolvedGoal
import com.example.fitnessapp.ui.auth.bannerMessage
import com.example.fitnessapp.ui.components.AuthBanner
import com.example.fitnessapp.ui.components.KineticBottomBar
import com.example.fitnessapp.ui.components.KineticPrimaryButton
import com.example.fitnessapp.ui.components.KineticTab
import com.example.fitnessapp.ui.theme.KineticSpacing
import com.example.fitnessapp.ui.theme.KineticTypography
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

@Composable
internal fun HistoryRoute(
    onHome: () -> Unit,
    onPersonalize: () -> Unit = {},
    onGoals: () -> Unit,
    onProfile: () -> Unit,
    onLogActivity: () -> Unit,
    viewModel: HistoryViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HistoryScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onHome = onHome,
        onPersonalize = onPersonalize,
        onGoals = onGoals,
        onProfile = onProfile,
        onLogActivity = onLogActivity,
    )
}

@Composable
internal fun HistoryScreen(
    state: HistoryUiState,
    onEvent: (HistoryEvent) -> Unit,
    onHome: () -> Unit = {},
    onPersonalize: () -> Unit = {},
    onGoals: () -> Unit = {},
    onProfile: () -> Unit = {},
    onLogActivity: () -> Unit = {},
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            KineticBottomBar(
                current = KineticTab.History,
                onHome = onHome,
                onPersonalize = onPersonalize,
                onHistory = {},
                onGoals = onGoals,
                onProfile = onProfile,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
        ) {
            HistoryHeader(
                dateLabel = formatDateLabel(state.selectedDate),
                onPrevious = { onEvent(HistoryEvent.PreviousDay) },
                onNext = { onEvent(HistoryEvent.NextDay) },
            )

            Column(
                modifier = Modifier.padding(horizontal = KineticSpacing.lg, vertical = KineticSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(KineticSpacing.lg),
            ) {
                when {
                    state.isLoading -> {
                        Box(Modifier.fillMaxWidth().padding(top = KineticSpacing.xl), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    state.failure != null -> {
                        AuthBanner(message = state.failure.bannerMessage(), isError = true)
                        KineticPrimaryButton(text = stringResource(R.string.retry), onClick = { onEvent(HistoryEvent.Retry) })
                    }
                    else -> {
                        val summary = state.summary
                        val activities = summary?.activities.orEmpty()
                        val goals = summary?.goals.orEmpty()
                        val total = summary?.totalCaloriesBurned ?: 0
                        val isEmpty = activities.isEmpty() && total == 0

                        if (isEmpty) {
                            EmptyHistoryCard(onLogActivity = onLogActivity)
                        } else {
                            DailySummaryCard(summary = summary)
                            GoalsSection(goals = goals, totalBurned = total)
                            if (state.actionError != null) {
                                AuthBanner(message = state.actionError.bannerMessage(), isError = true)
                            }
                            ActivitiesSection(
                                activities = activities,
                                selectedActivityId = state.selectedActivityId,
                                deletingActivityId = state.deletingActivityId,
                                onSelect = { onEvent(HistoryEvent.SelectActivity(it)) },
                                onDelete = { onEvent(HistoryEvent.DeleteActivity(it)) },
                                onDismiss = { onEvent(HistoryEvent.DismissAction) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryHeader(
    dateLabel: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = KineticSpacing.lg, vertical = KineticSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(KineticSpacing.sm),
    ) {
        Text(
            text = stringResource(R.string.history_title).uppercase(),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onPrimary,
        )
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onPrevious, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Filled.ChevronLeft, contentDescription = stringResource(R.string.history_prev_day))
                }
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 6.dp),
                )
                IconButton(onClick = onNext, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Filled.ChevronRight, contentDescription = stringResource(R.string.history_next_day))
                }
            }
        }
    }
}

@Composable
private fun DailySummaryCard(summary: DailyCalorieSummary?) {
    val total = summary?.totalCaloriesBurned ?: 0
    val goals = summary?.goals.orEmpty()
    val highestTarget = goals.maxOfOrNull { it.targetCalories }
    val percent = if (highestTarget != null && highestTarget > 0) ((total * 100f) / highestTarget).roundToInt().coerceAtLeast(0) else 0

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 4.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(KineticSpacing.lg),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.history_daily_summary).uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.history_kcal_value, formatCount(total)),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.history_calories_burned),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
                    Text(
                        text = if (highestTarget != null) {
                            stringResource(R.string.history_goal_percent, percent, formatCount(highestTarget))
                        } else {
                            stringResource(R.string.history_no_goal)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
            HistoryRing(burned = total, target = highestTarget ?: 0)
        }
    }
}

@Composable
private fun GoalsSection(goals: List<ResolvedGoal>, totalBurned: Int) {
    val achieved = goals.count { it.achieved }
    Column(verticalArrangement = Arrangement.spacedBy(KineticSpacing.sm)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
            Text(
                text = stringResource(R.string.history_todays_goals).uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (goals.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.history_goals_progress, achieved, goals.size).uppercase(),
                    style = KineticTypography.monoMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        goals.forEach { goal ->
            GoalRow(goal = goal, totalBurned = totalBurned)
        }
    }
}

@Composable
private fun GoalRow(goal: ResolvedGoal, totalBurned: Int) {
    val remaining = (goal.targetCalories - totalBurned).coerceAtLeast(0)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = if (goal.achieved) MaterialTheme.colorScheme.surfaceContainerLowest else MaterialTheme.colorScheme.surfaceContainerLow,
        shadowElevation = 3.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(KineticSpacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(KineticSpacing.sm), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(if (goal.achieved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (goal.achieved) Icons.Rounded.CheckCircle else Icons.Filled.Flag,
                        contentDescription = null,
                        tint = if (goal.achieved) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.history_goal_target, formatCount(goal.targetCalories)),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = when {
                            goal.achieved && !goal.achievedAt.isNullOrBlank() -> stringResource(R.string.history_achieved_at, formatTime(goal.achievedAt))
                            goal.achieved -> stringResource(R.string.history_achieved)
                            else -> stringResource(R.string.history_remaining, formatCount(remaining))
                        },
                        style = KineticTypography.monoMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Surface(shape = CircleShape, color = if (goal.achieved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest) {
                Text(
                    text = stringResource(if (goal.achieved) R.string.history_achieved else R.string.history_in_progress).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (goal.achieved) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun ActivitiesSection(
    activities: List<DailyActivity>,
    selectedActivityId: Long?,
    deletingActivityId: Long?,
    onSelect: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(KineticSpacing.sm)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
            Text(
                text = stringResource(R.string.history_activities).uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = if (activities.size == 1) stringResource(R.string.history_activity_count_one).uppercase()
                else stringResource(R.string.history_activities_count, activities.size).uppercase(),
                style = KineticTypography.monoMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        activities.forEach { activity ->
            ActivityHistoryCard(
                activity = activity,
                selected = selectedActivityId == activity.id,
                busy = deletingActivityId == activity.id,
                onClick = { onSelect(activity.id) },
                onDelete = { onDelete(activity.id) },
                onDismiss = onDismiss,
            )
        }
    }
}

@Composable
private fun ActivityHistoryCard(
    activity: DailyActivity,
    selected: Boolean,
    busy: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(enabled = !busy, onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = if (selected) 6.dp else 3.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(KineticSpacing.md), verticalArrangement = Arrangement.spacedBy(KineticSpacing.sm)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(KineticSpacing.sm), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Image(
                        painter = painterResource(activityArtwork(activity.activityType)),
                        contentDescription = null,
                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop,
                    )
                    Column {
                        Text(text = activity.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            text = activity.activityType?.let { activityTypeName(it) } ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = stringResource(R.string.history_kcal_value, formatCount(activity.caloriesBurned)), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    activity.startedAt?.let {
                        Text(text = formatTime(it), style = KineticTypography.monoMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatMeta(activity),
                    style = KineticTypography.monoMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${activity.durationMinutes} min",
                    style = KineticTypography.monoMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            AnimatedVisibility(visible = selected) {
                Row(horizontalArrangement = Arrangement.spacedBy(KineticSpacing.sm)) {
                    Button(onClick = onDelete, enabled = !busy, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                        if (busy) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                        else Text(stringResource(R.string.history_delete_activity).uppercase(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary)
                    }
                    TextButton(onClick = onDismiss, enabled = !busy, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.action_cancel).uppercase())
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyHistoryCard(onLogActivity: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(KineticSpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(KineticSpacing.md),
        ) {
            Box(
                modifier = Modifier.size(64.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.AutoMirrored.Rounded.DirectionsRun, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Text(text = stringResource(R.string.history_empty_title).uppercase(), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(text = stringResource(R.string.history_empty_body), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            KineticPrimaryButton(text = stringResource(R.string.history_empty_cta), onClick = onLogActivity)
        }
    }
}

private fun activityArtwork(type: ActivityType?): Int = when (type) {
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
    null -> R.drawable.activity_walking
}

@Composable
private fun activityTypeName(type: ActivityType): String = when (type) {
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

private fun formatMeta(activity: DailyActivity): String {
    val m = activity.metadata.orEmpty()
    val parts = mutableListOf<String>()
    m["distance_km"]?.let { parts += "${trimNum(it)} km" }
    m["avg_speed_kmh"]?.let { parts += "${trimNum(it)} km/h" }
    m["laps"]?.let { parts += "$it laps" }
    m["pool_length_m"]?.let { parts += "${trimNum(it)} m pool" }
    m["stroke_type"]?.let { parts += it.replace('_', ' ') }
    m["total_sets"]?.let { parts += "$it sets" }
    m["total_reps"]?.let { parts += "$it reps" }
    m["total_volume_kg"]?.let { parts += "${trimNum(it)} kg" }
    m["rounds"]?.let { parts += "$it rounds" }
    m["work_seconds"]?.let { parts += "${it}s work" }
    m["rest_seconds"]?.let { parts += "${it}s rest" }
    m["jumps_count"]?.let { parts += "$it jumps" }
    m["distance_m"]?.let { parts += "${trimNum(it)} m" }
    m["strokes_per_min"]?.let { parts += "$it spm" }
    m["resistance_level"]?.let { parts += "R$it" }
    m["steps_per_min"]?.let { parts += "$it steps/min" }
    m["style"]?.let { parts += it.replaceFirstChar { c -> c.uppercase() } }
    return if (parts.isEmpty()) "" else parts.joinToString(" â€¢ ")
}

private fun trimNum(value: String): String = value.toDoubleOrNull()?.let {
    if (it % 1.0 == 0.0) it.toInt().toString() else String.format(Locale.US, "%.2f", it).trimEnd('0').trimEnd('.')
} ?: value

private fun formatCount(value: Int): String = NumberFormat.getIntegerInstance(Locale.US).format(value)

private fun formatDateLabel(isoDate: String): String {
    val input = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
    val output = SimpleDateFormat("EEE, MMM d", Locale.US)
    val date = runCatching { input.parse(isoDate) }.getOrNull() ?: return isoDate
    return output.format(date)
}

private fun formatTime(value: String): String {
    val patterns = listOf("yyyy-MM-dd'T'HH:mm:ss.SSSSSSXXX", "yyyy-MM-dd'T'HH:mm:ssXXX", "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", "yyyy-MM-dd'T'HH:mm:ss'Z'", "yyyy-MM-dd HH:mm:ss")
    for (pattern in patterns) {
        val fmt = SimpleDateFormat(pattern, Locale.US).apply { isLenient = false; if (pattern.endsWith("'Z'")) timeZone = TimeZone.getTimeZone("UTC") }
        val parsed = runCatching { fmt.parse(value) }.getOrNull()
        if (parsed != null) return SimpleDateFormat("hh:mm a", Locale.US).format(parsed)
    }
    return value
}

@Composable
private fun HistoryRing(burned: Int, target: Int) {
    val progress = if (target > 0) (burned.toFloat() / target).coerceIn(0f, 1f) else 0f
    val percent = if (target > 0) ((burned * 100f) / target).roundToInt() else 0
    val ringColor = MaterialTheme.colorScheme.primary
    val track = MaterialTheme.colorScheme.surfaceContainerHigh
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(96.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 9.dp.toPx()
                val inset = stroke / 2
                val arcSize = Size(size.width - stroke, size.height - stroke)
                drawArc(color = track, startAngle = -90f, sweepAngle = 360f, useCenter = false, topLeft = Offset(inset, inset), size = arcSize, style = Stroke(width = stroke, cap = StrokeCap.Round))
                if (progress > 0f) {
                    drawArc(color = ringColor, startAngle = -90f, sweepAngle = 360f * progress, useCenter = false, topLeft = Offset(inset, inset), size = arcSize, style = Stroke(width = stroke, cap = StrokeCap.Round))
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "$percent%", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
                if (target > 0) {
                    Text(text = stringResource(R.string.history_kcal_value, formatCount(target)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
