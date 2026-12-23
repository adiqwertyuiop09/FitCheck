package com.example.fitcheck.ui.screens.schedule

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.fitcheck.data.local.WashDayEntity
import com.example.fitcheck.data.repository.AuthRepository
import com.example.fitcheck.data.repository.ScheduleRepository
import com.example.fitcheck.model.UserRole
import com.example.fitcheck.model.WashDayStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Immutable
data class WeeklyDayToggleItem(
    val dayOfWeek: DayOfWeek,
    val displayName: String,
    val isWashDay: Boolean,
    val label: String,
)

@Immutable
data class DateOverrideItem(
    val id: String,
    val isoDate: String,
    val formattedDate: String,
    val isWashDay: Boolean,
    val label: String,
)

@Immutable
data class AddOverrideDialogState(
    val selectedDateMillis: Long,
    val isWashDay: Boolean = true,
    val label: String = "",
    val showDatePicker: Boolean = false,
) {
    val selectedLocalDate: LocalDate
        get() = Instant.ofEpochMilli(selectedDateMillis)
            .atZone(ZoneOffset.UTC)
            .toLocalDate()
}

@Immutable
data class WashDaySettingsUiState(
    val isAdmin: Boolean = false,
    val todayStatus: WashDayStatus = WashDayStatus(
        isWashDay = false,
        label = ScheduleRepository.DEFAULT_REGULAR_DAY_LABEL,
    ),
    val weeklyDays: List<WeeklyDayToggleItem> = WashDaySettingsViewModel.buildWeeklyItems(emptyList()),
    val upcomingOverrides: List<DateOverrideItem> = emptyList(),
    val addDialog: AddOverrideDialogState? = null,
    val overridePendingDelete: DateOverrideItem? = null,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
)

class WashDaySettingsViewModel(
    private val authRepository: AuthRepository,
    private val scheduleRepository: ScheduleRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(WashDaySettingsUiState())
    val uiState: StateFlow<WashDaySettingsUiState> = _uiState.asStateFlow()

    init {
        observeSchedule()
    }

    private fun observeSchedule() {
        viewModelScope.launch {
            combine(
                authRepository.currentOfficer,
                scheduleRepository.observeWashDayStatus(),
                scheduleRepository.observeWeeklyRules(),
                scheduleRepository.observeSpecificDateOverrides(),
            ) { officer, todayStatus, weeklyRules, dateOverrides ->
                ScheduleSnapshot(
                    isAdmin = officer?.role == UserRole.OSA_ADMIN,
                    todayStatus = todayStatus,
                    weeklyRules = weeklyRules,
                    dateOverrides = dateOverrides,
                )
            }.collect { snapshot ->
                val today = LocalDate.now()
                val weeklyItems = buildWeeklyItems(snapshot.weeklyRules)
                val upcomingOverrides = snapshot.dateOverrides.mapNotNull { entity ->
                    entity.toUpcomingOverrideItem(today = today)
                }

                _uiState.update { current ->
                    current.copy(
                        isAdmin = snapshot.isAdmin,
                        todayStatus = snapshot.todayStatus,
                        weeklyDays = weeklyItems,
                        upcomingOverrides = upcomingOverrides,
                    )
                }
            }
        }
    }

    fun onToggleWeeklyDay(
        dayOfWeek: DayOfWeek,
        isWashDay: Boolean,
    ) {
        if (!_uiState.value.isAdmin) return
        viewModelScope.launch {
            val result = runCatching {
                scheduleRepository.setWeeklyWashDay(
                    dayOfWeek = dayOfWeek,
                    isWashDay = isWashDay,
                )
            }
            if (result.isFailure) {
                val error = result.exceptionOrNull()
                _uiState.update {
                    it.copy(errorMessage = error?.message ?: "Unable to update weekly rule.")
                }
            }
        }
    }

    fun onOpenAddOverrideDialog() {
        if (!_uiState.value.isAdmin) return
        val todayUtcMillis = LocalDate.now()
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
        _uiState.update {
            it.copy(
                addDialog = AddOverrideDialogState(selectedDateMillis = todayUtcMillis),
                errorMessage = null,
            )
        }
    }

    fun onDismissAddOverrideDialog() {
        _uiState.update { it.copy(addDialog = null) }
    }

    fun onOpenDatePicker() {
        _uiState.update { current ->
            val dialog = current.addDialog ?: return@update current
            current.copy(addDialog = dialog.copy(showDatePicker = true))
        }
    }

    fun onDismissDatePicker() {
        _uiState.update { current ->
            val dialog = current.addDialog ?: return@update current
            current.copy(addDialog = dialog.copy(showDatePicker = false))
        }
    }

    fun onDateSelected(utcMillis: Long) {
        _uiState.update { current ->
            val dialog = current.addDialog ?: return@update current
            current.copy(
                addDialog = dialog.copy(
                    selectedDateMillis = utcMillis,
                    showDatePicker = false,
                ),
            )
        }
    }

    fun onOverrideTypeSelected(isWashDay: Boolean) {
        _uiState.update { current ->
            val dialog = current.addDialog ?: return@update current
            current.copy(addDialog = dialog.copy(isWashDay = isWashDay))
        }
    }

    fun onOverrideLabelChange(value: String) {
        val trimmedToLimit = if (value.length > MAX_LABEL_LENGTH) {
            value.take(MAX_LABEL_LENGTH)
        } else {
            value
        }
        _uiState.update { current ->
            val dialog = current.addDialog ?: return@update current
            current.copy(addDialog = dialog.copy(label = trimmedToLimit))
        }
    }

    fun onSaveDateOverride() {
        val current = _uiState.value
        if (!current.isAdmin || current.isSaving) return
        val dialog = current.addDialog ?: return

        _uiState.update { it.copy(isSaving = true, errorMessage = null) }

        viewModelScope.launch {
            val result = runCatching {
                scheduleRepository.addDateOverride(
                    date = dialog.selectedLocalDate,
                    isWashDay = dialog.isWashDay,
                    label = dialog.label,
                )
            }
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        addDialog = null,
                    )
                }
            } else {
                val error = result.exceptionOrNull()
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = error?.message ?: "Failed to save date override.",
                    )
                }
            }
        }
    }

    fun onRequestDeleteOverride(item: DateOverrideItem) {
        if (!_uiState.value.isAdmin) return
        _uiState.update { it.copy(overridePendingDelete = item) }
    }

    fun onDismissDeleteOverride() {
        _uiState.update { it.copy(overridePendingDelete = null) }
    }

    fun onConfirmDeleteOverride() {
        val current = _uiState.value
        if (!current.isAdmin) return
        val target = current.overridePendingDelete ?: return

        _uiState.update { it.copy(overridePendingDelete = null, errorMessage = null) }

        viewModelScope.launch {
            val result = runCatching {
                scheduleRepository.removeRuleById(target.id)
            }
            if (result.isFailure) {
                val error = result.exceptionOrNull()
                _uiState.update {
                    it.copy(errorMessage = error?.message ?: "Failed to delete date override.")
                }
            }
        }
    }

    private data class ScheduleSnapshot(
        val isAdmin: Boolean,
        val todayStatus: WashDayStatus,
        val weeklyRules: List<WashDayEntity>,
        val dateOverrides: List<WashDayEntity>,
    )

    companion object {
        const val MAX_LABEL_LENGTH = 60
        private const val DATE_PATTERN = "EEE, MMM d, yyyy"

        private val SCHOOL_DAYS: List<DayOfWeek> = listOf(
            DayOfWeek.MONDAY,
            DayOfWeek.TUESDAY,
            DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY,
            DayOfWeek.FRIDAY,
            DayOfWeek.SATURDAY,
        )

        fun formatDisplayDate(date: LocalDate): String =
            date.format(DateTimeFormatter.ofPattern(DATE_PATTERN, Locale.getDefault()))

        internal fun buildWeeklyItems(rules: List<WashDayEntity>): List<WeeklyDayToggleItem> {
            val rulesByDay = rules.associateBy { it.dayOfWeek }
            val locale = Locale.getDefault()
            return SCHOOL_DAYS.map { day ->
                val rule = rulesByDay[day.value]
                val isWashDay = rule?.isWashDay ?: false
                val displayName = day.getDisplayName(TextStyle.FULL, locale)
                val label = rule?.label?.ifBlank { null } ?: if (isWashDay) {
                    "$displayName Wash Day"
                } else {
                    ScheduleRepository.DEFAULT_REGULAR_DAY_LABEL
                }
                WeeklyDayToggleItem(
                    dayOfWeek = day,
                    displayName = displayName,
                    isWashDay = isWashDay,
                    label = label,
                )
            }
        }

        private fun WashDayEntity.toUpcomingOverrideItem(today: LocalDate): DateOverrideItem? {
            val iso = specificDate ?: return null
            val parsedDate = runCatching { LocalDate.parse(iso) }.getOrNull() ?: return null
            if (parsedDate.isBefore(today)) return null
            return DateOverrideItem(
                id = id,
                isoDate = iso,
                formattedDate = formatDisplayDate(parsedDate),
                isWashDay = isWashDay,
                label = label,
            )
        }

        fun factory(
            authRepository: AuthRepository,
            scheduleRepository: ScheduleRepository,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                WashDaySettingsViewModel(
                    authRepository = authRepository,
                    scheduleRepository = scheduleRepository,
                )
            }
        }
    }
}
