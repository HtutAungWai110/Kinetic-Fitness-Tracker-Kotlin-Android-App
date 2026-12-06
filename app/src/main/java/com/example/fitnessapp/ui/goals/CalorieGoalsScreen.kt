package com.example.fitnessapp.ui.goals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fitnessapp.R
import com.example.fitnessapp.domain.model.CalorieGoal
import com.example.fitnessapp.domain.model.CalorieGoalType
import com.example.fitnessapp.domain.model.GoalDates
import com.example.fitnessapp.domain.model.GoalField
import com.example.fitnessapp.domain.model.User
import com.example.fitnessapp.ui.auth.bannerMessage
import com.example.fitnessapp.ui.auth.goalFieldMessage
import com.example.fitnessapp.ui.components.AuthBanner
import com.example.fitnessapp.ui.components.KineticAccountPill
import com.example.fitnessapp.ui.components.KineticBottomBar
import com.example.fitnessapp.ui.components.KineticBrandRow
import com.example.fitnessapp.ui.components.KineticNotificationButton
import com.example.fitnessapp.ui.components.KineticTab
import com.example.fitnessapp.ui.components.KineticTextField
import com.example.fitnessapp.ui.theme.FitnessAppTheme
import com.example.fitnessapp.ui.theme.KineticSpacing
import com.example.fitnessapp.ui.theme.KineticTypography

@Composable
internal fun CalorieGoalsRoute(
    onHome: () -> Unit,
    onPersonalize: () -> Unit = {},
    onHistory: () -> Unit = {},
    onProfile: () -> Unit,
    viewModel: CalorieGoalsViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    CalorieGoalsScreen(
        state = state,
        onEvent = viewModel::onEvent,
        onHome = onHome,
        onPersonalize = onPersonalize,
        onHistory = onHistory,
        onProfile = onProfile,
    )
}

@Composable
internal fun CalorieGoalsScreen(
    state: CalorieGoalsUiState,
    onEvent: (CalorieGoalsEvent) -> Unit,
    onHome: () -> Unit = {},
    onPersonalize: () -> Unit = {},
    onHistory: () -> Unit = {},
    onProfile: () -> Unit = {},
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                KineticBottomBar(
                    current = KineticTab.Goals,
                    onHome = onHome,
                    onPersonalize = onPersonalize,
                    onHistory = onHistory,
                    onGoals = {},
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
                GoalsHeader(
                    user = state.user,
                    onProfile = onProfile,
                )
                GoalsBody(
                    state = state,
                    onEvent = onEvent,
                )
            }
        }

        state.editor?.let { editor ->
            GoalEditorSheet(
                editor = editor,
                onEvent = onEvent,
            )
        }

        state.deleteCandidate?.let { goal ->
            DeleteGoalDialog(
                onDismiss = { onEvent(CalorieGoalsEvent.CancelDelete) },
                onConfirm = { onEvent(CalorieGoalsEvent.ConfirmDelete) },
                isDeleting = state.editor?.isDeleting == true,
                goal = goal,
            )
        }
    }
}

@Composable
private fun GoalsHeader(
    user: User?,
    onProfile: () -> Unit,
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
            KineticAccountPill(user = user, onClick = onProfile)
            KineticNotificationButton()
        }

        Column(verticalArrangement = Arrangement.spacedBy(KineticSpacing.sm)) {
            KineticBrandRow()
            Text(
                text = stringResource(R.string.goals_title),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = stringResource(R.string.goals_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
            )
        }
    }
}

@Composable
private fun GoalsBody(
    state: CalorieGoalsUiState,
    onEvent: (CalorieGoalsEvent) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = KineticSpacing.lg)
            .padding(top = KineticSpacing.lg, bottom = KineticSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(KineticSpacing.lg),
    ) {
        Button(
            onClick = { onEvent(CalorieGoalsEvent.OpenCreate) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = CircleShape,
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(KineticSpacing.sm))
            Text(
                text = stringResource(R.string.goals_create).uppercase(),
                style = MaterialTheme.typography.titleLarge,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = stringResource(R.string.goals_active_title).uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.goals_count, state.goals.size),
                style = KineticTypography.monoMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        state.failure?.let { failure ->
            AuthBanner(message = failure.bannerMessage(), isError = true)
            TextButton(onClick = { onEvent(CalorieGoalsEvent.Reload) }) {
                Text(text = stringResource(R.string.retry).uppercase())
            }
        }

        when {
            state.isLoading && state.goals.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = KineticSpacing.xl),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }

            state.goals.isEmpty() -> EmptyGoalsCard(
                onCreate = { onEvent(CalorieGoalsEvent.OpenCreate) },
            )

            else -> state.goals.forEach { goal ->
                GoalCard(
                    goal = goal,
                    onEdit = { onEvent(CalorieGoalsEvent.OpenEdit(goal)) },
                )
            }
        }
    }
}

@Composable
private fun EmptyGoalsCard(onCreate: () -> Unit) {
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
                text = stringResource(R.string.goals_empty_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.goals_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TextButton(onClick = onCreate) {
                Text(text = stringResource(R.string.goals_empty_cta).uppercase())
            }
        }
    }
}

@Composable
private fun GoalCard(
    goal: CalorieGoal,
    onEdit: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 4.dp,
    ) {
        Row(
            modifier = Modifier.padding(KineticSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(KineticSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(KineticSpacing.xs),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(KineticSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GoalTypeBadge(type = goal.type)
                    Text(
                        text = goalScopeLabel(goal),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = stringResource(
                        R.string.goals_kcal,
                        GoalFormatting.calories(goal.calorieTarget),
                    ),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = goalEffectiveLabel(goal),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Surface(
                onClick = onEdit,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = stringResource(R.string.cd_edit_goal),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun GoalTypeBadge(type: CalorieGoalType) {
    val isSpecific = type == CalorieGoalType.SpecificDate
    val container = if (isSpecific) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }
    val content = if (isSpecific) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Text(
        text = stringResource(type.badgeLabel()).uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = content,
        modifier = Modifier
            .clip(CircleShape)
            .background(container)
            .padding(horizontal = 10.dp, vertical = 2.dp),
    )
}

private fun CalorieGoalType.badgeLabel(): Int = when (this) {
    CalorieGoalType.Default -> R.string.goals_type_default_badge
    CalorieGoalType.Weekday -> R.string.goals_type_weekday_badge
    CalorieGoalType.SpecificDate -> R.string.goals_type_specific_badge
}

@Composable
private fun goalScopeLabel(goal: CalorieGoal): String = when (goal.type) {
    CalorieGoalType.Default -> stringResource(R.string.goals_every_day)
    CalorieGoalType.Weekday -> stringResource(
        R.string.goals_every_weekday,
        weekdayLabel(goal.dayOfWeek ?: 0),
    )

    CalorieGoalType.SpecificDate -> goal.specificDate
        ?.let(GoalFormatting::date)
        ?: stringResource(R.string.goals_every_day)
}

@Composable
private fun goalEffectiveLabel(goal: CalorieGoal): String = when {
    goal.type == CalorieGoalType.SpecificDate && goal.specificDate != null ->
        stringResource(R.string.goals_effective_on, GoalFormatting.date(goal.specificDate))

    goal.effectiveTo != null ->
        stringResource(R.string.goals_effective_until, GoalFormatting.date(goal.effectiveTo))

    else -> stringResource(R.string.goals_effective_from, GoalFormatting.date(goal.effectiveFrom))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GoalEditorSheet(
    editor: GoalEditorState,
    onEvent: (CalorieGoalsEvent) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { onEvent(CalorieGoalsEvent.CloseEditor) },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        GoalEditorForm(editor = editor, onEvent = onEvent)
    }
}

@Composable
private fun GoalEditorForm(
    editor: GoalEditorState,
    onEvent: (CalorieGoalsEvent) -> Unit,
) {
    var showSpecificPicker by rememberSaveable { mutableStateOf(false) }
    var showEffectivePicker by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = KineticSpacing.lg)
            .padding(bottom = KineticSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(KineticSpacing.md),
    ) {
        Text(
            text = stringResource(
                if (editor.isEditing) R.string.goal_editor_edit else R.string.goal_editor_new,
            ),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold,
        )

        editor.failure?.let { failure ->
            AuthBanner(message = failure.bannerMessage(), isError = true)
        }

        Text(
            text = stringResource(R.string.goal_field_type).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(KineticSpacing.sm)) {
            CalorieGoalType.entries.forEach { type ->
                FilterChip(
                    selected = editor.type == type,
                    onClick = { onEvent(CalorieGoalsEvent.TypeChanged(type)) },
                    label = { Text(text = stringResource(type.editorLabel())) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                )
            }
        }

        if (editor.type == CalorieGoalType.Weekday) {
            val dayError = editor.failure?.goalFieldMessage(GoalField.DayOfWeek)
            Text(
                text = stringResource(R.string.goal_field_day).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(KineticSpacing.xs),
            ) {
                (0..6).forEach { day ->
                    FilterChip(
                        selected = editor.dayOfWeek == day,
                        onClick = { onEvent(CalorieGoalsEvent.DayChanged(day)) },
                        label = { Text(text = weekdayLabel(day)) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    )
                }
            }
            dayError?.let { GoalFieldErrorText(it) }
        }

        if (editor.type == CalorieGoalType.SpecificDate) {
            val dateError = editor.failure?.goalFieldMessage(GoalField.SpecificDate)
            GoalDateField(
                label = stringResource(R.string.goal_field_specific_date),
                value = GoalFormatting.date(editor.specificDate),
                isError = dateError != null,
                onClick = { showSpecificPicker = true },
            )
            dateError?.let { GoalFieldErrorText(it) }
        }

        val targetError = editor.failure?.goalFieldMessage(GoalField.CalorieTarget)
        KineticTextField(
            value = editor.calorieTarget,
            onValueChange = { onEvent(CalorieGoalsEvent.TargetChanged(it)) },
            label = stringResource(R.string.goal_field_target),
            placeholder = stringResource(R.string.goal_placeholder_target),
            leadingIcon = Icons.Filled.LocalFireDepartment,
            enabled = !editor.isBusy,
            isError = targetError != null,
            supportingText = targetError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        )

        val fromError = editor.failure?.goalFieldMessage(GoalField.EffectiveFrom)
        GoalDateField(
            label = stringResource(R.string.goal_field_effective_from),
            value = GoalFormatting.date(editor.effectiveFrom),
            isError = fromError != null,
            onClick = { showEffectivePicker = true },
        )
        fromError?.let { GoalFieldErrorText(it) }

        Button(
            onClick = { onEvent(CalorieGoalsEvent.Save) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = !editor.isBusy,
            shape = CircleShape,
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
            if (editor.isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            } else {
                Text(
                    text = stringResource(
                        if (editor.isEditing) R.string.goal_save_edit else R.string.goal_save,
                    ).uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }

        if (editor.isEditing) {
            OutlinedButton(
                onClick = { onEvent(CalorieGoalsEvent.RequestDelete) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = !editor.isBusy,
                shape = CircleShape,
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.error),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
            ) {
                Text(
                    text = stringResource(R.string.goal_delete).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }

    if (showSpecificPicker) {
        GoalDatePickerDialog(
            initialIso = editor.specificDate,
            onDismiss = { showSpecificPicker = false },
            onConfirm = { onEvent(CalorieGoalsEvent.SpecificDateChanged(it)) },
        )
    }

    if (showEffectivePicker) {
        GoalDatePickerDialog(
            initialIso = editor.effectiveFrom,
            onDismiss = { showEffectivePicker = false },
            onConfirm = { onEvent(CalorieGoalsEvent.EffectiveFromChanged(it)) },
        )
    }
}

@Composable
private fun GoalFieldErrorText(message: String) {
    Text(
        text = message,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
    )
}

@Composable
private fun GoalDateField(
    label: String,
    value: String,
    isError: Boolean,
    onClick: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Surface(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(
                1.dp,
                if (isError) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.outlineVariant
                },
            ),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = KineticSpacing.md, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(KineticSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = null,
                    tint = if (isError) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GoalDatePickerDialog(
    initialIso: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = GoalDates.isoToUtcMillis(initialIso),
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    pickerState.selectedDateMillis?.let { onConfirm(GoalDates.utcMillisToIso(it)) }
                    onDismiss()
                },
                enabled = pickerState.selectedDateMillis != null,
            ) {
                Text(text = stringResource(R.string.action_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.action_cancel))
            }
        },
    ) {
        DatePicker(state = pickerState)
    }
}

@Composable
private fun DeleteGoalDialog(
    goal: CalorieGoal,
    isDeleting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.goal_delete_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(KineticSpacing.sm)) {
                Text(text = stringResource(R.string.goal_delete_body))
                Text(
                    text = stringResource(
                        R.string.goals_kcal,
                        GoalFormatting.calories(goal.calorieTarget),
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !isDeleting) {
                Text(
                    text = stringResource(R.string.goal_delete_confirm).uppercase(),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isDeleting) {
                Text(text = stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
private fun weekdayLabel(dayOfWeek: Int): String = stringResource(
    when (dayOfWeek) {
        0 -> R.string.day_sun
        1 -> R.string.day_mon
        2 -> R.string.day_tue
        3 -> R.string.day_wed
        4 -> R.string.day_thu
        5 -> R.string.day_fri
        else -> R.string.day_sat
    },
)

private fun CalorieGoalType.editorLabel(): Int = when (this) {
    CalorieGoalType.Default -> R.string.goal_type_default
    CalorieGoalType.Weekday -> R.string.goal_type_weekday
    CalorieGoalType.SpecificDate -> R.string.goal_type_specific
}

@Preview(showBackground = true)
@Composable
private fun CalorieGoalsScreenPreview() {
    FitnessAppTheme {
        CalorieGoalsScreen(
            state = CalorieGoalsUiState(
                user = User(
                    id = 1,
                    name = "Maya Lin",
                    email = "maya.lin@kinetic.run",
                    avatarUrl = null,
                    emailVerified = true,
                ),
                goals = listOf(
                    CalorieGoal(
                        id = 1,
                        type = CalorieGoalType.SpecificDate,
                        dayOfWeek = null,
                        specificDate = "2026-12-04",
                        calorieTarget = 3000,
                        effectiveFrom = "2026-12-04",
                        effectiveTo = null,
                    ),
                    CalorieGoal(
                        id = 2,
                        type = CalorieGoalType.Weekday,
                        dayOfWeek = 4,
                        specificDate = null,
                        calorieTarget = 4000,
                        effectiveFrom = "2026-11-01",
                        effectiveTo = null,
                    ),
                    CalorieGoal(
                        id = 3,
                        type = CalorieGoalType.Default,
                        dayOfWeek = null,
                        specificDate = null,
                        calorieTarget = 5000,
                        effectiveFrom = "2024-03-12",
                        effectiveTo = null,
                    ),
                ),
            ),
            onEvent = {},
        )
    }
}
