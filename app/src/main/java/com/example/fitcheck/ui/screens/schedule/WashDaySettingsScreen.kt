package com.example.fitcheck.ui.screens.schedule

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitcheck.model.WashDayStatus
import com.example.fitcheck.ui.components.WashDayBanner
import com.example.fitcheck.ui.theme.FitCheckTheme
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun WashDaySettingsScreen(
    viewModel: WashDaySettingsViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    WashDaySettingsContent(
        state = uiState,
        onNavigateBack = onNavigateBack,
        onToggleWeeklyDay = viewModel::onToggleWeeklyDay,
        onOpenAddOverrideDialog = viewModel::onOpenAddOverrideDialog,
        onDismissAddOverrideDialog = viewModel::onDismissAddOverrideDialog,
        onOpenDatePicker = viewModel::onOpenDatePicker,
        onDismissDatePicker = viewModel::onDismissDatePicker,
        onDateSelected = viewModel::onDateSelected,
        onOverrideTypeSelected = viewModel::onOverrideTypeSelected,
        onOverrideLabelChange = viewModel::onOverrideLabelChange,
        onSaveDateOverride = viewModel::onSaveDateOverride,
        onRequestDeleteOverride = viewModel::onRequestDeleteOverride,
        onDismissDeleteOverride = viewModel::onDismissDeleteOverride,
        onConfirmDeleteOverride = viewModel::onConfirmDeleteOverride,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WashDaySettingsContent(
    state: WashDaySettingsUiState,
    onNavigateBack: () -> Unit,
    onToggleWeeklyDay: (DayOfWeek, Boolean) -> Unit,
    onOpenAddOverrideDialog: () -> Unit,
    onDismissAddOverrideDialog: () -> Unit,
    onOpenDatePicker: () -> Unit,
    onDismissDatePicker: () -> Unit,
    onDateSelected: (Long) -> Unit,
    onOverrideTypeSelected: (Boolean) -> Unit,
    onOverrideLabelChange: (String) -> Unit,
    onSaveDateOverride: () -> Unit,
    onRequestDeleteOverride: (DateOverrideItem) -> Unit,
    onDismissDeleteOverride: () -> Unit,
    onConfirmDeleteOverride: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Wash Day Settings",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "OSA Admin Schedule Rules",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Navigate back",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
        floatingActionButton = {
            if (state.isAdmin) {
                ExtendedFloatingActionButton(
                    onClick = onOpenAddOverrideDialog,
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                        )
                    },
                    text = { Text("Add Override") },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                )
            }
        },
    ) { innerPadding ->
        if (!state.isAdmin) {
            AdminOnlyNotice(
                onNavigateBack = onNavigateBack,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .consumeWindowInsets(innerPadding),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = innerPadding.calculateTopPadding() + 12.dp,
                    bottom = innerPadding.calculateBottomPadding() + 92.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item(key = "today_status_banner", contentType = "banner") {
                    WashDayBanner(
                        status = state.todayStatus,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                if (state.errorMessage != null) {
                    item(key = "schedule_error", contentType = "error") {
                        Text(
                            text = state.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }

                item(key = "weekly_section_header", contentType = "section_header") {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Weekly Wash Days",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Toggle recurring campus wash days (Monday to Saturday).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                item(key = "weekly_rules_card", contentType = "weekly_card") {
                    WeeklyWashDayCard(
                        days = state.weeklyDays,
                        onToggleDay = onToggleWeeklyDay,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                item(key = "overrides_section_header", contentType = "section_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "Specific Date Overrides",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "Overrides take priority over weekly wash day rules.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${state.upcomingOverrides.size} active",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                if (state.upcomingOverrides.isEmpty()) {
                    item(key = "empty_overrides", contentType = "empty_state") {
                        EmptyOverridesCard(
                            onAddOverrideClick = onOpenAddOverrideDialog,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                } else {
                    items(
                        items = state.upcomingOverrides,
                        key = { it.id },
                        contentType = { "date_override" },
                    ) { item ->
                        DateOverrideRow(
                            item = item,
                            onDeleteClick = { onRequestDeleteOverride(item) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }

    state.addDialog?.let { dialog ->
        AddDateOverrideDialog(
            dialog = dialog,
            isSaving = state.isSaving,
            onDismiss = onDismissAddOverrideDialog,
            onOpenDatePicker = onOpenDatePicker,
            onOverrideTypeSelected = onOverrideTypeSelected,
            onLabelChange = onOverrideLabelChange,
            onSave = onSaveDateOverride,
        )

        if (dialog.showDatePicker) {
            OverrideDatePickerDialog(
                initialSelectedDateMillis = dialog.selectedDateMillis,
                onDismiss = onDismissDatePicker,
                onDateSelected = onDateSelected,
            )
        }
    }

    state.overridePendingDelete?.let { target ->
        DeleteOverrideConfirmationDialog(
            item = target,
            onDismiss = onDismissDeleteOverride,
            onConfirm = onConfirmDeleteOverride,
        )
    }
}

@Composable
private fun AdminOnlyNotice(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Icon(
            imageVector = Icons.Rounded.Lock,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(44.dp),
        )
        Text(
            text = "OSA Admin Access Required",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Only OSA Administrators can modify weekly wash days and specific date overrides.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Button(onClick = onNavigateBack) {
            Text("Back to Dashboard")
        }
    }
}

@Composable
private fun WeeklyWashDayCard(
    days: List<WeeklyDayToggleItem>,
    onToggleDay: (DayOfWeek, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FitCheckTheme.colors

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            days.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = item.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = if (item.isWashDay) "Wash Day" else "Regular Uniform Day",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (item.isWashDay) {
                                colors.washDay
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            fontWeight = if (item.isWashDay) FontWeight.Medium else FontWeight.Normal,
                        )
                    }

                    Switch(
                        checked = item.isWashDay,
                        onCheckedChange = { checked -> onToggleDay(item.dayOfWeek, checked) },
                    )
                }

                if (index < days.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f),
                    )
                }
            }
        }
    }
}

@Composable
private fun DateOverrideRow(
    item: DateOverrideItem,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FitCheckTheme.colors
    val containerColor = if (item.isWashDay) colors.washDayContainer else colors.regularDayContainer
    val contentColor = if (item.isWashDay) colors.onWashDayContainer else colors.onRegularDayContainer
    val typeText = if (item.isWashDay) "Wash Day" else "Force Regular Uniform"
    val typeIcon = if (item.isWashDay) Icons.Rounded.Checkroom else Icons.Rounded.School

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = item.formattedDate,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )

                Surface(
                    shape = CircleShape,
                    color = containerColor,
                    contentColor = contentColor,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = typeIcon,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = typeText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                if (item.label.isNotBlank()) {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete override",
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun EmptyOverridesCard(
    onAddOverrideClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.EventNote,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp),
            )
            Text(
                text = "No upcoming date overrides",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Add a date override for Foundation Week, exam days, or special campus events.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            TextButton(onClick = onAddOverrideClick) {
                Text("Add Date Override")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddDateOverrideDialog(
    dialog: AddOverrideDialogState,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onOpenDatePicker: () -> Unit,
    onOverrideTypeSelected: (Boolean) -> Unit,
    onLabelChange: (String) -> Unit,
    onSave: () -> Unit,
) {
    val presetLabels = if (dialog.isWashDay) {
        listOf("Foundation Week", "Campus Event", "Special Wash Day")
    } else {
        listOf("Exam Day", "General Assembly", "Thesis Defense")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Date Override") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Date",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )

                OutlinedCard(
                    onClick = onOpenDatePicker,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = WashDaySettingsViewModel.formatDisplayDate(dialog.selectedLocalDate),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                        Text(
                            text = "Pick",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                Text(
                    text = "Override Rule",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterChip(
                        selected = dialog.isWashDay,
                        onClick = { onOverrideTypeSelected(true) },
                        label = { Text("Wash Day") },
                        leadingIcon = if (dialog.isWashDay) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        } else {
                            null
                        },
                    )
                    FilterChip(
                        selected = !dialog.isWashDay,
                        onClick = { onOverrideTypeSelected(false) },
                        label = { Text("Force Regular Uniform Day") },
                        leadingIcon = if (!dialog.isWashDay) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        } else {
                            null
                        },
                    )
                }

                OutlinedTextField(
                    value = dialog.label,
                    onValueChange = onLabelChange,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Label") },
                    placeholder = { Text("e.g., Foundation Week or Exam Day") },
                    supportingText = {
                        Text("${dialog.label.length}/${WashDaySettingsViewModel.MAX_LABEL_LENGTH}")
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    presetLabels.forEach { preset ->
                        AssistChip(
                            onClick = { onLabelChange(preset) },
                            label = { Text(preset, style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onSave,
                enabled = !isSaving,
            ) {
                Text("Save Override")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OverrideDatePickerDialog(
    initialSelectedDateMillis: Long,
    onDismiss: () -> Unit,
    onDateSelected: (Long) -> Unit,
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialSelectedDateMillis,
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val selected = datePickerState.selectedDateMillis
                    if (selected != null) {
                        onDateSelected(selected)
                    } else {
                        onDismiss()
                    }
                },
            ) {
                Text("Select")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    ) {
        DatePicker(state = datePickerState)
    }
}

@Composable
private fun DeleteOverrideConfirmationDialog(
    item: DateOverrideItem,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete Date Override?") },
        text = {
            Text("Remove the override on ${item.formattedDate} (${item.label})? That date will fall back to the weekly wash day schedule.")
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
            ) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Preview(name = "Wash Day Settings - Admin (Light)")
@Preview(name = "Wash Day Settings - Admin (Dark)", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun WashDaySettingsAdminPreview() {
    FitCheckTheme {
        WashDaySettingsContent(
            state = WashDaySettingsUiState(
                isAdmin = true,
                todayStatus = WashDayStatus(
                    isWashDay = true,
                    label = "Wednesday Wash Day",
                ),
                weeklyDays = listOf(
                    WeeklyDayToggleItem(DayOfWeek.MONDAY, "Monday", false, "Regular Uniform Day"),
                    WeeklyDayToggleItem(DayOfWeek.TUESDAY, "Tuesday", false, "Regular Uniform Day"),
                    WeeklyDayToggleItem(DayOfWeek.WEDNESDAY, "Wednesday", true, "Wednesday Wash Day"),
                    WeeklyDayToggleItem(DayOfWeek.THURSDAY, "Thursday", false, "Regular Uniform Day"),
                    WeeklyDayToggleItem(DayOfWeek.FRIDAY, "Friday", false, "Regular Uniform Day"),
                    WeeklyDayToggleItem(DayOfWeek.SATURDAY, "Saturday", true, "Saturday Wash Day"),
                ),
                upcomingOverrides = listOf(
                    DateOverrideItem(
                        id = "date_2026-12-28",
                        isoDate = "2026-12-28",
                        formattedDate = "Mon, Dec 28, 2026",
                        isWashDay = true,
                        label = "Foundation Week",
                    ),
                    DateOverrideItem(
                        id = "date_2026-12-30",
                        isoDate = "2026-12-30",
                        formattedDate = "Wed, Dec 30, 2026",
                        isWashDay = false,
                        label = "Exam Day",
                    ),
                ),
            ),
            onNavigateBack = {},
            onToggleWeeklyDay = { _, _ -> },
            onOpenAddOverrideDialog = {},
            onDismissAddOverrideDialog = {},
            onOpenDatePicker = {},
            onDismissDatePicker = {},
            onDateSelected = {},
            onOverrideTypeSelected = {},
            onOverrideLabelChange = {},
            onSaveDateOverride = {},
            onRequestDeleteOverride = {},
            onDismissDeleteOverride = {},
            onConfirmDeleteOverride = {},
        )
    }
}

@Preview(name = "Wash Day Settings - Add Override Dialog")
@Composable
private fun WashDaySettingsDialogPreview() {
    val todayMillis = LocalDate.of(2026, 12, 28)
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()
    FitCheckTheme {
        WashDaySettingsContent(
            state = WashDaySettingsUiState(
                isAdmin = true,
                addDialog = AddOverrideDialogState(
                    selectedDateMillis = todayMillis,
                    isWashDay = true,
                    label = "Foundation Week",
                ),
            ),
            onNavigateBack = {},
            onToggleWeeklyDay = { _, _ -> },
            onOpenAddOverrideDialog = {},
            onDismissAddOverrideDialog = {},
            onOpenDatePicker = {},
            onDismissDatePicker = {},
            onDateSelected = {},
            onOverrideTypeSelected = {},
            onOverrideLabelChange = {},
            onSaveDateOverride = {},
            onRequestDeleteOverride = {},
            onDismissDeleteOverride = {},
            onConfirmDeleteOverride = {},
        )
    }
}
