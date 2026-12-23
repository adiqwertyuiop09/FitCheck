package com.example.fitcheck.ui.screens.log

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitcheck.data.local.ExemptionEntity
import com.example.fitcheck.data.local.SeedData
import com.example.fitcheck.data.local.StudentEntity
import com.example.fitcheck.model.ViolationType
import com.example.fitcheck.ui.components.ExemptedBadge
import com.example.fitcheck.ui.components.OffenseBadge
import com.example.fitcheck.ui.theme.FitCheckTheme

@Composable
fun LogViolationScreen(
    viewModel: LogViolationViewModel,
    onNavigateBack: () -> Unit,
    onViolationSaved: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val latestOnViolationSaved by rememberUpdatedState(onViolationSaved)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                LogViolationEvent.Saved -> latestOnViolationSaved()
            }
        }
    }

    LogViolationContent(
        state = uiState,
        onNavigateBack = onNavigateBack,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onStudentSelected = viewModel::onStudentSelected,
        onClearSelectedStudent = viewModel::onClearSelectedStudent,
        onViolationTypeSelected = viewModel::onViolationTypeSelected,
        onNotesChange = viewModel::onNotesChange,
        onSaveClick = viewModel::onSaveClick,
        onDismissExemptionDialog = viewModel::onDismissExemptionDialog,
        onConfirmLogExemptedStudent = viewModel::onConfirmLogExemptedStudent,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LogViolationContent(
    state: LogViolationUiState,
    onNavigateBack: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onStudentSelected: (StudentEntity) -> Unit,
    onClearSelectedStudent: () -> Unit,
    onViolationTypeSelected: (ViolationType) -> Unit,
    onNotesChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onDismissExemptionDialog: () -> Unit,
    onConfirmLogExemptedStudent: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Log Violation",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = state.schoolTerm,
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
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(innerPadding)
                .imePadding(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 12.dp,
                bottom = innerPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (state.selectedStudent == null) {
                item(key = "student_search_bar", contentType = "search") {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Search Student") },
                        placeholder = { Text("Student number or full name") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                            )
                        },
                        trailingIcon = if (state.searchQuery.isNotEmpty()) {
                            {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear search",
                                    )
                                }
                            }
                        } else {
                            null
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                    )
                }

                item(key = "search_results_header", contentType = "header") {
                    Text(
                        text = if (state.searchQuery.isBlank()) {
                            "Students (${state.searchResults.size})"
                        } else {
                            "Matching Students (${state.searchResults.size})"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (state.searchResults.isEmpty()) {
                    item(key = "empty_search_results", contentType = "empty") {
                        OutlinedCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "No matching students found",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "Check the student number or try searching by last name.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                } else {
                    items(
                        items = state.searchResults,
                        key = { it.studentNo },
                        contentType = { "student_result" },
                    ) { student ->
                        StudentSearchResultRow(
                            student = student,
                            onClick = { onStudentSelected(student) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            } else {
                item(key = "selected_student_preview", contentType = "student_preview") {
                    SelectedStudentPreviewCard(
                        student = state.selectedStudent,
                        activeExemption = state.activeExemption,
                        currentTermOffenseCount = state.currentTermOffenseCount,
                        onChangeStudentClick = onClearSelectedStudent,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                item(key = "violation_type_selector", contentType = "violation_type") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "Violation Type",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ViolationType.entries.forEach { type ->
                                val selected = state.selectedViolationType == type
                                FilterChip(
                                    selected = selected,
                                    onClick = { onViolationTypeSelected(type) },
                                    label = { Text(type.label) },
                                    leadingIcon = if (selected) {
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
                        }
                    }
                }

                item(key = "notes_field", contentType = "notes") {
                    OutlinedTextField(
                        value = state.notes,
                        onValueChange = onNotesChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Short Note (Optional)") },
                        placeholder = { Text("e.g., Wearing slippers, forgot ID lanyard") },
                        supportingText = {
                            Text("${state.notes.length}/${LogViolationViewModel.MAX_NOTES_LENGTH}")
                        },
                        minLines = 2,
                        maxLines = 3,
                        shape = RoundedCornerShape(14.dp),
                    )
                }

                if (state.errorMessage != null) {
                    item(key = "error_message", contentType = "error") {
                        Text(
                            text = state.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }

                item(key = "save_button", contentType = "actions") {
                    Button(
                        onClick = onSaveClick,
                        enabled = state.canSave,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        if (state.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = if (state.isExemptedToday) {
                                "Save Violation (Exempted Student)"
                            } else {
                                "Save Violation"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }

    if (state.showExemptionConfirmDialog && state.selectedStudent != null && state.activeExemption != null) {
        ExemptionWarningDialog(
            studentName = state.selectedStudent.fullName,
            exemption = state.activeExemption,
            onDismiss = onDismissExemptionDialog,
            onConfirm = onConfirmLogExemptedStudent,
        )
    }
}

@Composable
private fun StudentSearchResultRow(
    student: StudentEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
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
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(40.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    modifier = Modifier.padding(8.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = student.fullName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${student.studentNo} • ${student.program} • ${student.section}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SelectedStudentPreviewCard(
    student: StudentEntity,
    activeExemption: ExemptionEntity?,
    currentTermOffenseCount: Int,
    onChangeStudentClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FitCheckTheme.colors

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (activeExemption != null) {
                colors.exempted.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
            },
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = student.fullName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = student.studentNo,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${student.program} • Year ${student.yearLevel} • ${student.section}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                TextButton(onClick = onChangeStudentClick) {
                    Text("Change")
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (currentTermOffenseCount > 0) {
                    OffenseBadge(offenseCount = currentTermOffenseCount)
                } else {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ) {
                        Text(
                            text = "0 Offenses This Term",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                if (activeExemption != null) {
                    ExemptedBadge(label = "Exempted Today")
                }
            }

            if (activeExemption != null) {
                HorizontalDivider(color = colors.exempted.copy(alpha = 0.2f))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = colors.warningContainer,
                    contentColor = colors.onWarningContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Active Uniform Exemption",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = activeExemption.reason,
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Text(
                                text = "Valid ${activeExemption.validFrom} to ${activeExemption.validUntil}",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExemptionWarningDialog(
    studentName: String,
    exemption: ExemptionEntity,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = FitCheckTheme.colors.warning,
            )
        },
        title = { Text("Student Is Exempted Today") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "$studentName has an active uniform exemption today:",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "\"${exemption.reason}\" (${exemption.validFrom} – ${exemption.validUntil})",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Are you sure you want to record a violation anyway?",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
            ) {
                Text("Log Anyway")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Preview(name = "Log Violation - Student Selected (Exempted)")
@Preview(name = "Log Violation - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LogViolationSelectedPreview() {
    FitCheckTheme {
        LogViolationContent(
            state = LogViolationUiState(
                selectedStudent = SeedData.sampleStudents[1],
                activeExemption = SeedData.sampleExemption(),
                currentTermOffenseCount = 2,
                selectedViolationType = ViolationType.IMPROPER_FOOTWEAR,
                notes = "Wearing open sandals",
            ),
            onNavigateBack = {},
            onSearchQueryChange = {},
            onStudentSelected = {},
            onClearSelectedStudent = {},
            onViolationTypeSelected = {},
            onNotesChange = {},
            onSaveClick = {},
            onDismissExemptionDialog = {},
            onConfirmLogExemptedStudent = {},
        )
    }
}

@Preview(name = "Log Violation - Search Students")
@Composable
private fun LogViolationSearchPreview() {
    FitCheckTheme {
        LogViolationContent(
            state = LogViolationUiState(
                searchQuery = "BSIT",
                searchResults = SeedData.sampleStudents.filter { it.program == "BSIT" },
            ),
            onNavigateBack = {},
            onSearchQueryChange = {},
            onStudentSelected = {},
            onClearSelectedStudent = {},
            onViolationTypeSelected = {},
            onNotesChange = {},
            onSaveClick = {},
            onDismissExemptionDialog = {},
            onConfirmLogExemptedStudent = {},
        )
    }
}
