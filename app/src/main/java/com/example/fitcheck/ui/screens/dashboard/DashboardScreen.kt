package com.example.fitcheck.ui.screens.dashboard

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fitcheck.model.SyncState
import com.example.fitcheck.model.UserRole
import com.example.fitcheck.model.ViolationStatus
import com.example.fitcheck.model.ViolationType
import com.example.fitcheck.model.WashDayStatus
import com.example.fitcheck.ui.components.SyncStatusChip
import com.example.fitcheck.ui.components.WashDayBanner
import com.example.fitcheck.ui.theme.FitCheckTheme

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onLogViolationClick: () -> Unit,
    onStudentClick: (String) -> Unit,
    onWashDaySettingsClick: () -> Unit,
    onSignedOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val latestOnSignedOut by rememberUpdatedState(onSignedOut)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                DashboardEvent.SignedOut -> latestOnSignedOut()
            }
        }
    }

    DashboardContent(
        state = uiState,
        onLogViolationClick = onLogViolationClick,
        onStudentClick = onStudentClick,
        onWashDaySettingsClick = onWashDaySettingsClick,
        onSignOutConfirm = viewModel::onSignOutClick,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardContent(
    state: DashboardUiState,
    onLogViolationClick: () -> Unit,
    onStudentClick: (String) -> Unit,
    onWashDaySettingsClick: () -> Unit,
    onSignOutConfirm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showSignOutDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "FitCheck",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        val roleLabel = if (state.isAdmin) "OSA Admin" else "OSA Officer"
                        Text(
                            text = "${state.officerName} • $roleLabel",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    if (state.isAdmin) {
                        IconButton(onClick = onWashDaySettingsClick) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Wash Day Settings",
                            )
                        }
                    }
                    IconButton(onClick = { showSignOutDialog = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "Sign out",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
        floatingActionButton = {
            LogViolationFab(
                enabled = !state.washDayStatus.isWashDay,
                onClick = onLogViolationClick,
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
                bottom = innerPadding.calculateBottomPadding() + 92.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "wash_day_banner", contentType = "banner") {
                WashDayBanner(
                    status = state.washDayStatus,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (state.washDayStatus.isWashDay) {
                item(key = "wash_day_notice", contentType = "notice") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = FitCheckTheme.colors.washDayContainer.copy(alpha = 0.55f),
                        contentColor = FitCheckTheme.colors.onWashDayContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Block,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Violation logging is disabled while Wash Day is active.",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
            }

            item(key = "summary_card", contentType = "summary") {
                TodaySummaryCard(
                    todayLabel = state.todayLabel,
                    todaysViolationCount = state.todaysViolationCount,
                    pendingSyncCount = state.pendingSyncCount,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item(key = "recent_logs_header", contentType = "section_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Today's Recent Logs",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "${state.recentLogs.size} total",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (state.recentLogs.isEmpty() && !state.isLoading) {
                item(key = "empty_logs", contentType = "empty_state") {
                    EmptyLogsCard(
                        isWashDay = state.washDayStatus.isWashDay,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            } else {
                items(
                    items = state.recentLogs,
                    key = { it.id },
                    contentType = { "violation_log" },
                ) { item ->
                    ViolationLogRow(
                        item = item,
                        onClick = { onStudentClick(item.studentNo) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            title = { Text("Sign Out") },
            text = { Text("Sign out of FitCheck on this device?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutDialog = false
                        onSignOutConfirm()
                    },
                ) {
                    Text("Sign Out")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun LogViolationFab(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor = if (enabled) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = if (enabled) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
    }

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .heightIn(min = 56.dp)
            .then(if (!enabled) Modifier.semantics { disabled() } else Modifier),
        shape = FloatingActionButtonDefaults.extendedFabShape,
        color = containerColor,
        contentColor = contentColor,
        shadowElevation = if (enabled) 6.dp else 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = "Log Violation",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun TodaySummaryCard(
    todayLabel: String,
    todaysViolationCount: Int,
    pendingSyncCount: Int,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Violations Today",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = todaysViolationCount.toString(),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    if (todayLabel.isNotBlank()) {
                        Text(
                            text = todayLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 6.dp),
                        )
                    }
                }
            }

            SyncStatusChip(pendingCount = pendingSyncCount)
        }
    }
}

@Composable
private fun ViolationLogRow(
    item: ViolationLogItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = FitCheckTheme.colors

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
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = item.studentName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Text(
                        text = item.formattedTime,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Text(
                    text = "${item.studentNo} • ${item.programSection}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ) {
                        Text(
                            text = item.violationType.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }

                    val syncIcon = if (item.syncState == SyncState.PENDING) {
                        Icons.Rounded.CloudUpload
                    } else {
                        Icons.Rounded.CloudDone
                    }
                    val syncTint = if (item.syncState == SyncState.PENDING) {
                        colors.warning
                    } else {
                        colors.washDay
                    }
                    Icon(
                        imageVector = syncIcon,
                        contentDescription = if (item.syncState == SyncState.PENDING) {
                            "Pending sync"
                        } else {
                            "Synced"
                        },
                        tint = syncTint,
                        modifier = Modifier.size(15.dp),
                    )

                    if (item.status != ViolationStatus.RECORDED) {
                        Text(
                            text = item.status.name.lowercase().replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                if (item.notes.isNotBlank()) {
                    Text(
                        text = item.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "View student history",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EmptyLogsCard(
    isWashDay: Boolean,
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
                text = "No violations logged today",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = if (isWashDay) {
                    "Civilian attire is permitted today. Logging resumes on the next regular uniform day."
                } else {
                    "Tap + Log Violation whenever a student arrives out of uniform."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(name = "Dashboard - Regular Day (Admin)")
@Preview(name = "Dashboard - Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DashboardRegularPreview() {
    FitCheckTheme {
        DashboardContent(
            state = DashboardUiState(
                officerName = "OSA Admin",
                officerRole = UserRole.OSA_ADMIN,
                todayLabel = "Thu, Dec 24",
                washDayStatus = WashDayStatus(
                    isWashDay = false,
                    label = "Regular Uniform Day",
                ),
                todaysViolationCount = 2,
                pendingSyncCount = 1,
                recentLogs = listOf(
                    ViolationLogItem(
                        id = "v-1",
                        studentNo = "02000314501",
                        studentName = "Juan Dela Cruz",
                        programSection = "BSCS • BSCS-3A",
                        violationType = ViolationType.INCOMPLETE_UNIFORM,
                        status = ViolationStatus.RECORDED,
                        syncState = SyncState.PENDING,
                        notes = "Missing necktie",
                        formattedTime = "8:15 AM",
                    ),
                    ViolationLogItem(
                        id = "v-2",
                        studentNo = "02000314503",
                        studentName = "Carlo Mendoza",
                        programSection = "BSBA • BSBA-4A",
                        violationType = ViolationType.NO_ID_LANYARD,
                        status = ViolationStatus.RECORDED,
                        syncState = SyncState.SYNCED,
                        notes = "",
                        formattedTime = "7:50 AM",
                    ),
                ),
                isLoading = false,
            ),
            onLogViolationClick = {},
            onStudentClick = {},
            onWashDaySettingsClick = {},
            onSignOutConfirm = {},
        )
    }
}

@Preview(name = "Dashboard - Wash Day (Officer)")
@Composable
private fun DashboardWashDayPreview() {
    FitCheckTheme {
        DashboardContent(
            state = DashboardUiState(
                officerName = "OSA Officer",
                officerRole = UserRole.OSA_OFFICER,
                todayLabel = "Wed, Dec 23",
                washDayStatus = WashDayStatus(
                    isWashDay = true,
                    label = "Wednesday Wash Day",
                ),
                todaysViolationCount = 0,
                pendingSyncCount = 0,
                recentLogs = emptyList(),
                isLoading = false,
            ),
            onLogViolationClick = {},
            onStudentClick = {},
            onWashDaySettingsClick = {},
            onSignOutConfirm = {},
        )
    }
}
