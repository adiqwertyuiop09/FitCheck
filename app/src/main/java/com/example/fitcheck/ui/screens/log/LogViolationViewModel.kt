package com.example.fitcheck.ui.screens.log

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.fitcheck.data.local.ExemptionEntity
import com.example.fitcheck.data.local.StudentEntity
import com.example.fitcheck.data.repository.AuthRepository
import com.example.fitcheck.data.repository.ScheduleRepository
import com.example.fitcheck.data.repository.ViolationRepository
import com.example.fitcheck.model.SchoolTerm
import com.example.fitcheck.model.ViolationType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class LogViolationUiState(
    val searchQuery: String = "",
    val searchResults: List<StudentEntity> = emptyList(),
    val selectedStudent: StudentEntity? = null,
    val activeExemption: ExemptionEntity? = null,
    val currentTermOffenseCount: Int = 0,
    val selectedViolationType: ViolationType? = null,
    val notes: String = "",
    val schoolTerm: String = SchoolTerm.current(),
    val isSaving: Boolean = false,
    val showExemptionConfirmDialog: Boolean = false,
    val errorMessage: String? = null,
) {
    val isExemptedToday: Boolean
        get() = activeExemption != null

    val canSave: Boolean
        get() = selectedStudent != null && selectedViolationType != null && !isSaving
}

sealed interface LogViolationEvent {
    data object Saved : LogViolationEvent
}

@OptIn(ExperimentalCoroutinesApi::class)
class LogViolationViewModel(
    private val authRepository: AuthRepository,
    private val scheduleRepository: ScheduleRepository,
    private val violationRepository: ViolationRepository,
) : ViewModel() {

    private val schoolTerm = SchoolTerm.current()

    private val _uiState = MutableStateFlow(LogViolationUiState(schoolTerm = schoolTerm))
    val uiState: StateFlow<LogViolationUiState> = _uiState.asStateFlow()

    private val _events = Channel<LogViolationEvent>(Channel.BUFFERED)
    val events: Flow<LogViolationEvent> = _events.receiveAsFlow()

    init {
        observeStudentSearch()
        observeSelectedStudentDetails()
    }

    private fun observeStudentSearch() {
        viewModelScope.launch {
            _uiState
                .map { it.searchQuery }
                .distinctUntilChanged()
                .flatMapLatest { query ->
                    violationRepository.searchStudents(query)
                }
                .collect { results ->
                    _uiState.update { it.copy(searchResults = results) }
                }
        }
    }

    private fun observeSelectedStudentDetails() {
        viewModelScope.launch {
            _uiState
                .map { it.selectedStudent?.studentNo }
                .distinctUntilChanged()
                .flatMapLatest { studentNo ->
                    if (studentNo == null) {
                        flowOf(SelectedStudentDetails(exemption = null, offenseCount = 0))
                    } else {
                        combine(
                            scheduleRepository.observeActiveExemption(studentNo),
                            violationRepository.observeOffenseCount(studentNo, schoolTerm),
                        ) { exemption, offenseCount ->
                            SelectedStudentDetails(
                                exemption = exemption,
                                offenseCount = offenseCount,
                            )
                        }
                    }
                }
                .collect { details ->
                    _uiState.update {
                        it.copy(
                            activeExemption = details.exemption,
                            currentTermOffenseCount = details.offenseCount,
                        )
                    }
                }
        }
    }

    private data class SelectedStudentDetails(
        val exemption: ExemptionEntity?,
        val offenseCount: Int,
    )

    fun onSearchQueryChange(query: String) {
        _uiState.update {
            it.copy(
                searchQuery = query,
                errorMessage = null,
            )
        }
    }

    fun onStudentSelected(student: StudentEntity) {
        _uiState.update {
            it.copy(
                selectedStudent = student,
                errorMessage = null,
                showExemptionConfirmDialog = false,
            )
        }
    }

    fun onClearSelectedStudent() {
        _uiState.update {
            it.copy(
                selectedStudent = null,
                activeExemption = null,
                currentTermOffenseCount = 0,
                showExemptionConfirmDialog = false,
                errorMessage = null,
            )
        }
    }

    fun onViolationTypeSelected(type: ViolationType) {
        _uiState.update {
            it.copy(
                selectedViolationType = type,
                errorMessage = null,
            )
        }
    }

    fun onNotesChange(value: String) {
        val trimmedToLimit = if (value.length > MAX_NOTES_LENGTH) {
            value.take(MAX_NOTES_LENGTH)
        } else {
            value
        }
        _uiState.update { it.copy(notes = trimmedToLimit) }
    }

    fun onSaveClick() {
        val current = _uiState.value
        if (current.selectedStudent == null) {
            _uiState.update { it.copy(errorMessage = "Please select a student first.") }
            return
        }
        if (current.selectedViolationType == null) {
            _uiState.update { it.copy(errorMessage = "Please choose a violation type.") }
            return
        }
        if (current.isExemptedToday) {
            _uiState.update { it.copy(showExemptionConfirmDialog = true) }
            return
        }
        persistViolation()
    }

    fun onDismissExemptionDialog() {
        _uiState.update { it.copy(showExemptionConfirmDialog = false) }
    }

    fun onConfirmLogExemptedStudent() {
        _uiState.update { it.copy(showExemptionConfirmDialog = false) }
        persistViolation()
    }

    private fun persistViolation() {
        val current = _uiState.value
        val student = current.selectedStudent ?: return
        val violationType = current.selectedViolationType ?: return
        if (current.isSaving) return

        _uiState.update { it.copy(isSaving = true, errorMessage = null) }

        viewModelScope.launch {
            runCatching {
                val officerName = authRepository.currentOfficer.value?.fullName ?: "OSA Officer"
                violationRepository.logViolation(
                    studentNo = student.studentNo,
                    loggedBy = officerName,
                    violationType = violationType,
                    notes = current.notes,
                    schoolTerm = current.schoolTerm,
                )
            }.fold(
                onSuccess = {
                    _uiState.update { it.copy(isSaving = false) }
                    _events.send(LogViolationEvent.Saved)
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = error.message ?: "Failed to save violation.",
                        )
                    }
                },
            )
        }
    }

    companion object {
        const val MAX_NOTES_LENGTH = 200

        fun factory(
            authRepository: AuthRepository,
            scheduleRepository: ScheduleRepository,
            violationRepository: ViolationRepository,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                LogViolationViewModel(
                    authRepository = authRepository,
                    scheduleRepository = scheduleRepository,
                    violationRepository = violationRepository,
                )
            }
        }
    }
}
