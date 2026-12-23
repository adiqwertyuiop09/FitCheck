package com.example.fitcheck.data.repository

import com.example.fitcheck.data.local.ExemptionEntity
import com.example.fitcheck.data.local.ScheduleDao
import com.example.fitcheck.data.local.WashDayEntity
import com.example.fitcheck.model.WashDayRuleType
import com.example.fitcheck.model.WashDayStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

class ScheduleRepository(
    private val scheduleDao: ScheduleDao,
) {
    fun observeWashDayStatus(date: LocalDate = LocalDate.now()): Flow<WashDayStatus> {
        val isoDate = date.toString()
        val dayOfWeek = date.dayOfWeek.value
        return combine(
            scheduleDao.observeSpecificDateOverride(isoDate),
            scheduleDao.observeWeeklyRule(dayOfWeek),
        ) { dateOverride, weeklyRule ->
            resolveStatus(dateOverride = dateOverride, weeklyRule = weeklyRule)
        }
    }

    suspend fun getWashDayStatus(date: LocalDate = LocalDate.now()): WashDayStatus {
        val dateOverride = scheduleDao.getSpecificDateOverride(date.toString())
        if (dateOverride != null) {
            return resolveStatus(dateOverride = dateOverride, weeklyRule = null)
        }
        val weeklyRule = scheduleDao.getWeeklyRule(date.dayOfWeek.value)
        return resolveStatus(dateOverride = null, weeklyRule = weeklyRule)
    }

    fun observeWeeklyRules(): Flow<List<WashDayEntity>> =
        scheduleDao.observeWeeklyRules()

    fun observeSpecificDateOverrides(): Flow<List<WashDayEntity>> =
        scheduleDao.observeSpecificDateOverrides()

    suspend fun getActiveExemption(
        studentNo: String,
        date: LocalDate = LocalDate.now(),
    ): ExemptionEntity? = scheduleDao.getActiveExemption(
        studentNo = studentNo,
        isoDate = date.toString(),
    )

    fun observeActiveExemption(
        studentNo: String,
        date: LocalDate = LocalDate.now(),
    ): Flow<ExemptionEntity?> = scheduleDao.observeActiveExemption(
        studentNo = studentNo,
        isoDate = date.toString(),
    )

    fun observeAllActiveExemptions(date: LocalDate = LocalDate.now()): Flow<List<ExemptionEntity>> =
        scheduleDao.observeAllActiveExemptions(date.toString())

    suspend fun saveExemption(exemption: ExemptionEntity) {
        scheduleDao.upsertExemption(exemption)
    }

    suspend fun deleteExemption(exemptionId: String) {
        scheduleDao.deleteExemptionById(exemptionId)
    }

    suspend fun toggleWeeklyWashDay(dayOfWeek: DayOfWeek) {
        val existing = scheduleDao.getWeeklyRule(dayOfWeek.value)
        val nextIsWashDay = !(existing?.isWashDay ?: false)
        setWeeklyWashDay(
            dayOfWeek = dayOfWeek,
            isWashDay = nextIsWashDay,
        )
    }

    suspend fun setWeeklyWashDay(
        dayOfWeek: DayOfWeek,
        isWashDay: Boolean,
        label: String = defaultWeeklyLabel(dayOfWeek, isWashDay),
    ) {
        scheduleDao.upsertWashDayRule(
            WashDayEntity(
                id = weeklyRuleId(dayOfWeek),
                ruleType = WashDayRuleType.WEEKLY,
                dayOfWeek = dayOfWeek.value,
                specificDate = null,
                isWashDay = isWashDay,
                label = label.trim().ifBlank { defaultWeeklyLabel(dayOfWeek, isWashDay) },
            ),
        )
    }

    suspend fun addDateOverride(
        date: LocalDate,
        isWashDay: Boolean,
        label: String,
    ) {
        val isoDate = date.toString()
        scheduleDao.upsertWashDayRule(
            WashDayEntity(
                id = specificDateRuleId(isoDate),
                ruleType = WashDayRuleType.SPECIFIC_DATE,
                dayOfWeek = null,
                specificDate = isoDate,
                isWashDay = isWashDay,
                label = label.trim().ifBlank {
                    if (isWashDay) "Special Wash Day" else "Special Regular Uniform Day"
                },
            ),
        )
    }

    suspend fun removeDateOverride(date: LocalDate) {
        scheduleDao.deleteSpecificDateOverride(date.toString())
    }

    suspend fun removeRuleById(ruleId: String) {
        scheduleDao.deleteWashDayRuleById(ruleId)
    }

    private fun resolveStatus(
        dateOverride: WashDayEntity?,
        weeklyRule: WashDayEntity?,
    ): WashDayStatus = when {
        dateOverride != null -> WashDayStatus(
            isWashDay = dateOverride.isWashDay,
            label = dateOverride.label,
            isOverride = true,
        )

        weeklyRule != null -> WashDayStatus(
            isWashDay = weeklyRule.isWashDay,
            label = weeklyRule.label,
            isOverride = false,
        )

        else -> WashDayStatus(
            isWashDay = false,
            label = DEFAULT_REGULAR_DAY_LABEL,
            isOverride = false,
        )
    }

    private fun weeklyRuleId(dayOfWeek: DayOfWeek): String = "weekly_${dayOfWeek.value}"

    private fun specificDateRuleId(isoDate: String): String = "date_$isoDate"

    private fun defaultWeeklyLabel(
        dayOfWeek: DayOfWeek,
        isWashDay: Boolean,
    ): String {
        val dayName = dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())
        return if (isWashDay) "$dayName Wash Day" else DEFAULT_REGULAR_DAY_LABEL
    }

    companion object {
        const val DEFAULT_REGULAR_DAY_LABEL = "Regular Uniform Day"
    }
}
