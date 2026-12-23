package com.example.fitcheck.ui.screens.dashboard

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.fitcheck.data.local.ViolationWithStudent
import com.example.fitcheck.data.repository.AuthRepository
import com.example.fitcheck.data.repository.ScheduleRepository
import com.example.fitcheck.data.repository.ViolationRepository
import com.example.fitcheck.model.SyncState
import com.example.fitcheck.model.UserRole
import com.example.fitcheck.model.ViolationStatus
import com.example.fitcheck.model.ViolationType
import com.example.fitcheck.model.WashDayStatus
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Immutable
data class ViolationLogItem(
    val id: String,
    val studentNo: String,
    val studentName: String,
    val programSection: String,
    val violationType: ViolationType,
    val status: ViolationStatus,
    val syncState: SyncState,
    val notes: String,
    val formattedTime: String,
)

@Immutable
data class DashboardUiState(
    val officerName: String = "",
    val officerRole: UserRole = UserRole.OSA_OFFICER,
    val todayLabel: String = "",
    val washDayStatus: WashDayStatus = WashDayStatus(
        isWashDay = false,
        label = ScheduleRepository.DEFAULT_REGULAR_DAY_LABEL,
    ),
    val todaysViolationCount: Int = 0,
    val pendingSyncCount: Int = 0,
    val recentLogs: List<ViolationLogItem> = emptyList(),
    val isLoading: Boolean = true,
) {
    val isAdmin: Boolean
        get() = officerRole == UserRole.OSA_ADMIN
}

sealed interface DashboardEvent {
    data object SignedOut : DashboardEvent
}

class DashboardViewModel(
    private val authRepository: AuthRepository,
    private val scheduleRepository: ScheduleRepository,
    private val violationRepository: ViolationRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        DashboardUiState(todayLabel = formatTodayLabel()),
    )
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private val _events = Channel<DashboardEvent>(Channel.BUFFERED)
    val events: Flow<DashboardEvent> = _events.receiveAsFlow()

    init {
        observeDashboard()
    }

    private fun observeDashboard() {
        viewModelScope.launch {
            combine(
                authRepository.currentOfficer,
                scheduleRepository.observeWashDayStatus(),
                violationRepository.observeTodaysViolations(),
                violationRepository.observePendingSyncCount(),
            ) { officer, washDayStatus, todaysViolations, pendingSyncCount ->
                DashboardSnapshot(
                    officerName = officer?.fullName ?: "OSA Officer",
                    officerRole = officer?.role ?: UserRole.OSA_OFFICER,
                    washDayStatus = washDayStatus,
                    todaysViolations = todaysViolations,
                    pendingSyncCount = pendingSyncCount,
                )
            }.collect { snapshot ->
                val items = snapshot.todaysViolations.map { it.toLogItem() }
                _uiState.update { current ->
                    current.copy(
                        officerName = snapshot.officerName,
                        officerRole = snapshot.officerRole,
                        todayLabel = formatTodayLabel(),
                        washDayStatus = snapshot.washDayStatus,
                        todaysViolationCount = items.size,
                        pendingSyncCount = snapshot.pendingSyncCount,
                        recentLogs = items,
                        isLoading = false,
                    )
                }
            }
        }
    }

    fun onSignOutClick() {
        authRepository.signOut()
        viewModelScope.launch {
            _events.send(DashboardEvent.SignedOut)
        }
    }

    private data class DashboardSnapshot(
        val officerName: String,
        val officerRole: UserRole,
        val washDayStatus: WashDayStatus,
        val todaysViolations: List<ViolationWithStudent>,
        val pendingSyncCount: Int,
    )

    companion object {
        private const val DATE_PATTERN = "EEE, MMM d"
        private const val TIME_PATTERN = "h:mm a"

        private fun formatTodayLabel(date: LocalDate = LocalDate.now()): String =
            date.format(DateTimeFormatter.ofPattern(DATE_PATTERN, Locale.getDefault()))

        private fun ViolationWithStudent.toLogItem(): ViolationLogItem {
            val formattedTime = Instant.ofEpochMilli(violation.loggedAt)
                .atZone(ZoneId.systemDefault())
                .toLocalTime()
                .format(DateTimeFormatter.ofPattern(TIME_PATTERN, Locale.getDefault()))
            val programSection = student?.let { "${it.program} • ${it.section}" } ?: "Unknown Student"
            return ViolationLogItem(
                id = violation.id,
                studentNo = violation.studentNo,
                studentName = student?.fullName ?: violation.studentNo,
                programSection = programSection,
                violationType = violation.violationType,
                status = violation.status,
                syncState = violation.syncState,
                notes = violation.notes,
                formattedTime = formattedTime,
            )
        }

        fun factory(
            authRepository: AuthRepository,
            scheduleRepository: ScheduleRepository,
            violationRepository: ViolationRepository,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                DashboardViewModel(
                    authRepository = authRepository,
                    scheduleRepository = scheduleRepository,
                    violationRepository = violationRepository,
                )
            }
        }
    }
}
