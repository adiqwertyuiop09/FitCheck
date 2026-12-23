package com.example.fitcheck.ui.screens.history

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.fitcheck.model.SyncState
import com.example.fitcheck.model.ViolationStatus
import com.example.fitcheck.model.ViolationType
import com.example.fitcheck.ui.components.ExemptedBadge
import com.example.fitcheck.ui.components.OffenseBadge
import com.example.fitcheck.ui.theme.FitCheckTheme

@Composable
fun StudentHistoryScreen(
    viewModel: StudentHistoryViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    StudentHistoryContent(
        state = uiState,
        onNavigateBack = onNavigateBack,
        onRequestStatusAction = viewModel::onRequestStatusAction,
        onDismissConfirmation = viewModel::onDismissConfirmation,
        onConfirmStatusAction = viewModel::onConfirmStatusAction,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentHistoryContent(
    state: StudentHistoryUiState,
    onNavigateBack: () -> Unit,
    onRequestStatusAction: (StudentViolationItem, ViolationStatusAction) -> Unit,
    onDismissConfirmation: () -> Unit,
    onConfirmStatusAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Student History",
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
                .consumeWindowInsets(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 12.dp,
                bottom = innerPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "student_profile_card", contentType = "student_profile") {
                StudentProfileCard(
                    studentNo = state.studentNo,
                    student = state.student,
                    activeExemption = state.activeExemption,
                    activeOffenseCount = state.activeOffenseCount,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (state.errorMessage != null) {
                item(key = "history_error", contentType = "error") {
                    Text(
                        text = state.errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }

            item(key = "violations_section_header", contentType = "section_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Uniform Violations",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "${state.violations.size} record(s)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (state.violations.isEmpty() && !state.isLoading) {
                item(key = "empty_history", contentType = "empty_state") {
                    EmptyHistoryCard(modifier = Modifier.fillMaxWidth())
                }
            } else {
                items(
                    items = state.violations,
                    key = { it.id },
                    contentType = { "violation_history_row" },
                ) { item ->
                    ViolationHistoryRow(
                        item = item,
                        isAdmin = state.isAdmin,
                        isUpdatingStatus = state.isUpdatingStatus,
                        onMarkExcusedClick = {
                            onRequestStatusAction(item, ViolationStatusAction.MARK_EXCUSED)
                        },
                        onMarkResolvedClick = {
                            onRequestStatusAction(item, ViolationStatusAction.MARK_RESOLVED)
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }

    state.pendingConfirmation?.let { confirmation ->
        StatusActionConfirmationDialog(
            confirmation = confirmation,
            onDismiss = onDismissConfirmation,
            onConfirm = onConfirmStatusAction,
        )
    }
}

@Composable
private fun StudentProfileCard(
    studentNo: String,
    student: StudentEntity?,
    activeExemption: ExemptionEntity?,
    activeOffenseCount: Int,
    modifier: Modifier = Modifier,
) {
    val colors = FitCheckTheme.colors

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        modifier = Modifier.padding(10.dp),
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = student?.fullName ?: "Student $studentNo",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = studentNo,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (student != null) {
                        Text(
                            text = "${student.program} • Year ${student.yearLevel} • ${student.section}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Active Term Offenses",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Excludes excused violations",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (activeOffenseCount > 0) {
                    OffenseBadge(offenseCount = activeOffenseCount)
                } else {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ) {
                        Text(
                            text = "0 Offenses",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            if (activeExemption != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = colors.exemptedContainer,
                    contentColor = colors.onExemptedContainer,
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ExemptedBadge(label = "Active Exemption")
                            Text(
                                text = "Approved by ${activeExemption.approvedBy}",
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = activeExemption.reason,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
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

@Composable
private fun ViolationHistoryRow(
    item: StudentViolationItem,
    isAdmin: Boolean,
    isUpdatingStatus: Boolean,
    onMarkExcusedClick: () -> Unit,
    onMarkResolvedClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FitCheckTheme.colors

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = item.violationType.label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                ViolationStatusPill(status = item.status)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = item.formattedTimestamp,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SyncStateInlineBadge(
                    syncState = item.syncState,
                    pendingTint = colors.warning,
                    syncedTint = colors.washDay,
                )
            }

            if (item.notes.isNotBlank()) {
                Text(
                    text = item.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Text(
                text = "Logged by ${item.loggedBy}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (isAdmin) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onMarkExcusedClick,
                        enabled = !isUpdatingStatus && item.status != ViolationStatus.EXCUSED,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EventAvailable,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Mark Excused",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    FilledTonalButton(
                        onClick = onMarkResolvedClick,
                        enabled = !isUpdatingStatus && item.status != ViolationStatus.RESOLVED,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircleOutline,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Mark Resolved",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ViolationStatusPill(
    status: ViolationStatus,
    modifier: Modifier = Modifier,
) {
    val colors = FitCheckTheme.colors
    val label = when (status) {
        ViolationStatus.RECORDED -> "Recorded"
        ViolationStatus.EXCUSED -> "Excused"
        ViolationStatus.RESOLVED -> "Resolved"
    }
    val containerColor = when (status) {
        ViolationStatus.RECORDED -> colors.warningContainer
        ViolationStatus.EXCUSED -> colors.exemptedContainer
        ViolationStatus.RESOLVED -> colors.washDayContainer
    }
    val contentColor = when (status) {
        ViolationStatus.RECORDED -> colors.onWarningContainer
        ViolationStatus.EXCUSED -> colors.onExemptedContainer
        ViolationStatus.RESOLVED -> colors.onWashDayContainer
    }

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun SyncStateInlineBadge(
    syncState: SyncState,
    pendingTint: androidx.compose.ui.graphics.Color,
    syncedTint: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    val isPending = syncState == SyncState.PENDING
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = if (isPending) Icons.Rounded.CloudUpload else Icons.Rounded.CloudDone,
            contentDescription = null,
            tint = if (isPending) pendingTint else syncedTint,
            modifier = Modifier.size(15.dp),
        )
        Text(
            text = if (isPending) "Pending sync" else "Synced",
            style = MaterialTheme.typography.labelSmall,
            color = if (isPending) pendingTint else syncedTint,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun EmptyHistoryCard(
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
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.AssignmentTurnedIn,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp),
            )
            Text(
                text = "No uniform violations this term",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "All recorded violations for the current term will appear here.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StatusActionConfirmationDialog(
    confirmation: PendingStatusConfirmation,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val isExcused = confirmation.action == ViolationStatusAction.MARK_EXCUSED
    val title = if (isExcused) "Mark as Excused?" else "Mark as Resolved?"
    val description = if (isExcused) {
        "Excusing \"${confirmation.violationType.label}\" (${confirmation.formattedTimestamp}) excludes it from this student's active term offense count and marks it pending sync."
    } else {
        "Resolving \"${confirmation.violationType.label}\" (${confirmation.formattedTimestamp}) records that OSA action is complete and marks it pending sync."
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = if (isExcused) Icons.Rounded.Verified else Icons.Rounded.CheckCircleOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        title = { Text(title) },
        text = { Text(description) },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text(if (isExcused) "Mark Excused" else "Mark Resolved")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Preview(name = "Student History - Admin (Light)")
@Preview(name = "Student History - Admin (Dark)", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun StudentHistoryAdminPreview() {
    FitCheckTheme {
        StudentHistoryContent(
            state = StudentHistoryUiState(
                studentNo = SeedData.sampleStudents[1].studentNo,
                student = SeedData.sampleStudents[1],
                activeExemption = SeedData.sampleExemption(),
                activeOffenseCount = 2,
                isAdmin = true,
                isLoading = false,
                violations = listOf(
                    StudentViolationItem(
                        id = "v-1",
                        violationType = ViolationType.IMPROPER_FOOTWEAR,
                        formattedTimestamp = "Dec 23, 2026 • 8:15 AM",
                        notes = "Wearing open sandals",
                        status = ViolationStatus.RECORDED,
                        syncState = SyncState.PENDING,
                        loggedBy = "OSA Officer",
                    ),
                    StudentViolationItem(
                        id = "v-2",
                        violationType = ViolationType.NO_ID_LANYARD,
                        formattedTimestamp = "Dec 18, 2026 • 9:05 AM",
                        notes = "Verified medical clinic pass",
                        status = ViolationStatus.EXCUSED,
                        syncState = SyncState.SYNCED,
                        loggedBy = "OSA Admin",
                    ),
                    StudentViolationItem(
                        id = "v-3",
                        violationType = ViolationType.INCOMPLETE_UNIFORM,
                        formattedTimestamp = "Dec 10, 2026 • 7:45 AM",
                        notes = "Missing necktie",
                        status = ViolationStatus.RESOLVED,
                        syncState = SyncState.SYNCED,
                        loggedBy = "OSA Officer",
                    ),
                ),
            ),
            onNavigateBack = {},
            onRequestStatusAction = { _, _ -> },
            onDismissConfirmation = {},
            onConfirmStatusAction = {},
        )
    }
}

@Preview(name = "Student History - Officer")
@Composable
private fun StudentHistoryOfficerPreview() {
    FitCheckTheme {
        StudentHistoryContent(
            state = StudentHistoryUiState(
                studentNo = SeedData.sampleStudents[0].studentNo,
                student = SeedData.sampleStudents[0],
                activeOffenseCount = 1,
                isAdmin = false,
                isLoading = false,
                violations = listOf(
                    StudentViolationItem(
                        id = "v-4",
                        violationType = ViolationType.CIVILIAN_CLOTHES,
                        formattedTimestamp = "Dec 23, 2026 • 8:10 AM",
                        notes = "",
                        status = ViolationStatus.RECORDED,
                        syncState = SyncState.PENDING,
                        loggedBy = "OSA Officer",
                    ),
                ),
            ),
            onNavigateBack = {},
            onRequestStatusAction = { _, _ -> },
            onDismissConfirmation = {},
            onConfirmStatusAction = {},
        )
    }
}
