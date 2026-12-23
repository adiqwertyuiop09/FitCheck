package com.example.fitcheck.data.local

import android.content.Context
import android.content.pm.ApplicationInfo
import androidx.room.withTransaction
import com.example.fitcheck.model.WashDayRuleType
import java.time.DayOfWeek
import java.time.LocalDate

object SeedData {
    suspend fun seedIfDebugAndEmpty(
        context: Context,
        database: AppDatabase,
        today: LocalDate = LocalDate.now(),
    ) {
        val isDebuggable =
            (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        if (!isDebuggable) return
        seedIfEmpty(database = database, today = today)
    }

    suspend fun seedIfEmpty(
        database: AppDatabase,
        today: LocalDate = LocalDate.now(),
    ) {
        val studentDao = database.studentDao()
        val scheduleDao = database.scheduleDao()

        database.withTransaction {
            val isEmpty = studentDao.count() == 0 &&
                scheduleDao.countWashDayRules() == 0 &&
                scheduleDao.countExemptions() == 0
            if (!isEmpty) return@withTransaction

            studentDao.upsertAll(sampleStudents)
            scheduleDao.upsertWashDayRule(defaultWednesdayWashDay)
            scheduleDao.upsertExemption(sampleExemption(today))
        }
    }

    val sampleStudents: List<StudentEntity> = listOf(
        StudentEntity(
            studentNo = "02000314501",
            fullName = "Juan Dela Cruz",
            program = "BSCS",
            yearLevel = 3,
            section = "BSCS-3A",
            isActive = true,
        ),
        StudentEntity(
            studentNo = "02000314502",
            fullName = "Maria Clara Santos",
            program = "BSIT",
            yearLevel = 2,
            section = "BSIT-2B",
            isActive = true,
        ),
        StudentEntity(
            studentNo = "02000314503",
            fullName = "Carlo Mendoza",
            program = "BSBA",
            yearLevel = 4,
            section = "BSBA-4A",
            isActive = true,
        ),
        StudentEntity(
            studentNo = "02000314504",
            fullName = "Alyssa Nicole Reyes",
            program = "BSHM",
            yearLevel = 1,
            section = "BSHM-1C",
            isActive = true,
        ),
        StudentEntity(
            studentNo = "02000314505",
            fullName = "Miguel Angelo Bautista",
            program = "BSIT",
            yearLevel = 3,
            section = "BSIT-3A",
            isActive = true,
        ),
    )

    val defaultWednesdayWashDay: WashDayEntity = WashDayEntity(
        id = "weekly_${DayOfWeek.WEDNESDAY.value}",
        ruleType = WashDayRuleType.WEEKLY,
        dayOfWeek = DayOfWeek.WEDNESDAY.value,
        specificDate = null,
        isWashDay = true,
        label = "Wednesday Wash Day",
    )

    fun sampleExemption(today: LocalDate = LocalDate.now()): ExemptionEntity =
        ExemptionEntity(
            id = "seed-exemption-02000314502",
            studentNo = "02000314502",
            reason = "Medical uniform exemption (foot injury)",
            validFrom = today.minusDays(7).toString(),
            validUntil = today.plusDays(30).toString(),
            approvedBy = "OSA Admin",
        )
}
