package com.example.fitcheck.ui.screens.history

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.fitcheck.data.local.ExemptionEntity
import com.example.fitcheck.data.local.StudentEntity
import com.example.fitcheck.data.local.ViolationEntity
import com.example.fitcheck.data.repository.AuthRepository
import com.example.fitcheck.data.repository.ScheduleRepository
import com.example.fitcheck.data.repository.ViolationRepository
import com.example.fitcheck.model.SchoolTerm
import com.example.fitcheck.model.SyncState
import com.example.fitcheck.model.UserRole
import com.example.fitcheck.model.ViolationStatus
import com.example.fitcheck.model.ViolationType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Immutable
data class StudentViolationItem(
    val id: String,
    val violationType: ViolationType,
    val formattedTimestamp: String,
    val notes: String,
    val status: ViolationStatus,
    val syncState: SyncState,
    val loggedBy: String,
)

enum class ViolationStatusAction {
    MARK_EXCUSED,
    MARK_RESOLVED,
}

@Immutable
data class PendingStatusConfirmation(
    val violationId: String,
    val violationType: ViolationType,
    val formattedTimestamp: String,
    val action: ViolationStatusAction,
)

@Immutable
data class StudentHistoryUiState(
    val studentNo: String,
    val student: StudentEntity? = null,
    val schoolTerm: String = SchoolTerm.current(),
    val activeExemption: ExemptionEntity? = null,
    val activeOffenseCount: Int = 0,
    val violations: List<StudentViolationItem> = emptyList(),
    val isAdmin: Boolean = false,
    val pendingConfirmation: PendingStatusConfirmation? = null,
    val isUpdatingStatus: Boolean = false,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
)

class StudentHistoryViewModel(
    private val studentNo: String,
    private val authRepository: AuthRepository,
    private val scheduleRepository: ScheduleRepository,
    private val violationRepository: ViolationRepository,
) : ViewModel() {

    private val schoolTerm = SchoolTerm.current()

    private val _uiState = MutableStateFlow(
        StudentHistoryUiState(
            studentNo = studentNo,
            schoolTerm = schoolTerm,
        ),
    )
    val uiState: StateFlow<StudentHistoryUiState> = _uiState.asStateFlow()

    init {
        observeStudentHistory()
    }

    private fun observeStudentHistory() {
        viewModelScope.launch {
            combine(
                authRepository.currentOfficer,
                violationRepository.observeStudent(studentNo),
                scheduleRepository.observeActiveExemption(studentNo),
                violationRepository.observeOffenseCount(studentNo, schoolTerm),
                violationRepository.observeStudentHistory(studentNo, schoolTerm),
            ) { officer, student, exemption, offenseCount, violations ->
                HistorySnapshot(
                    isAdmin = officer?.role == UserRole.OSA_ADMIN,
                    student = student,
                    activeExemption = exemption,
                    activeOffenseCount = offenseCount,
                    violations = violations,
                )
            }.collect { snapshot ->
                val items = snapshot.violations.map { it.toUiItem() }
                _uiState.update { current ->
                    current.copy(
                        student = snapshot.student,
                        activeExemption = snapshot.activeExemption,
                        activeOffenseCount = snapshot.activeOffenseCount,
                        violations = items,
                        isAdmin = snapshot.isAdmin,
                        isLoading = false,
                    )
                }
            }
        }
    }

    fun onRequestStatusAction(
        violation: StudentViolationItem,
        action: ViolationStatusAction,
    ) {
        if (!_uiState.value.isAdmin) return
        _uiState.update {
            it.copy(
                pendingConfirmation = PendingStatusConfirmation(
                    violationId = violation.id,
                    violationType = violation.violationType,
                    formattedTimestamp = violation.formattedTimestamp,
                    action = action,
                ),
                errorMessage = null,
            )
        }
    }

    fun onDismissConfirmation() {
        _uiState.update { it.copy(pendingConfirmation = null) }
    }

    fun onConfirmStatusAction() {
        val current = _uiState.value
        if (!current.isAdmin || current.isUpdatingStatus) return
        val confirmation = current.pendingConfirmation ?: return

        _uiState.update {
            it.copy(
                pendingConfirmation = null,
                isUpdatingStatus = true,
                errorMessage = null,
            )
        }

        viewModelScope.launch {
            val result = runCatching {
                when (confirmation.action) {
                    ViolationStatusAction.MARK_EXCUSED ->
                        violationRepository.markExcused(confirmation.violationId)

                    ViolationStatusAction.MARK_RESOLVED ->
                        violationRepository.markResolved(confirmation.violationId)
                }
            }

            if (result.isSuccess) {
                _uiState.update { it.copy(isUpdatingStatus = false) }
            } else {
                val error = result.exceptionOrNull()
                _uiState.update {
                    it.copy(
                        isUpdatingStatus = false,
                        errorMessage = error?.message ?: "Failed to update violation status.",
                    )
                }
            }
        }
    }

    private data class HistorySnapshot(
        val isAdmin: Boolean,
        val student: StudentEntity?,
        val activeExemption: ExemptionEntity?,
        val activeOffenseCount: Int,
        val violations: List<ViolationEntity>,
    )

    companion object {
        private const val TIMESTAMP_PATTERN = "MMM d, yyyy • h:mm a"

        private fun ViolationEntity.toUiItem(): StudentViolationItem {
            val formattedTimestamp = Instant.ofEpochMilli(loggedAt)
                .atZone(ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern(TIMESTAMP_PATTERN, Locale.getDefault()))
            return StudentViolationItem(
                id = id,
                violationType = violationType,
                formattedTimestamp = formattedTimestamp,
                notes = notes,
                status = status,
                syncState = syncState,
                loggedBy = loggedBy,
            )
        }

        fun factory(
            studentNo: String,
            authRepository: AuthRepository,
            scheduleRepository: ScheduleRepository,
            violationRepository: ViolationRepository,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                StudentHistoryViewModel(
                    studentNo = studentNo,
                    authRepository = authRepository,
                    scheduleRepository = scheduleRepository,
                    violationRepository = violationRepository,
                )
            }
        }
    }
}
