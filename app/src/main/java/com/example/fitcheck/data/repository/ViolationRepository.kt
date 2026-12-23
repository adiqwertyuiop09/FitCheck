package com.example.fitcheck.data.repository

import com.example.fitcheck.data.local.StudentDao
import com.example.fitcheck.data.local.StudentEntity
import com.example.fitcheck.data.local.ViolationDao
import com.example.fitcheck.data.local.ViolationEntity
import com.example.fitcheck.data.local.ViolationWithStudent
import com.example.fitcheck.model.SyncState
import com.example.fitcheck.model.ViolationStatus
import com.example.fitcheck.model.ViolationType
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

class ViolationRepository(
    private val violationDao: ViolationDao,
    private val studentDao: StudentDao,
) {
    suspend fun logViolation(
        studentNo: String,
        loggedBy: String,
        violationType: ViolationType,
        notes: String = "",
        schoolTerm: String,
        loggedAt: Long = System.currentTimeMillis(),
    ): ViolationEntity {
        val violation = ViolationEntity(
            id = UUID.randomUUID().toString(),
            studentNo = studentNo.trim(),
            loggedBy = loggedBy.trim(),
            violationType = violationType,
            notes = notes.trim(),
            schoolTerm = schoolTerm.trim(),
            status = ViolationStatus.RECORDED,
            syncState = SyncState.PENDING,
            loggedAt = loggedAt,
        )
        violationDao.insert(violation)
        return violation
    }

    fun observeTodaysViolations(
        date: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Flow<List<ViolationWithStudent>> {
        val startOfDayMillis = date.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val endOfDayMillis = date.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
        return violationDao.observeViolationsInRange(
            startMillis = startOfDayMillis,
            endMillis = endOfDayMillis,
        )
    }

    fun observeStudentHistory(
        studentNo: String,
        schoolTerm: String,
    ): Flow<List<ViolationEntity>> = violationDao.observeViolationsForStudent(
        studentNo = studentNo,
        schoolTerm = schoolTerm,
    )

    suspend fun getOffenseCount(
        studentNo: String,
        schoolTerm: String,
    ): Int = violationDao.getOffenseCount(
        studentNo = studentNo,
        schoolTerm = schoolTerm,
    )

    fun observeOffenseCount(
        studentNo: String,
        schoolTerm: String,
    ): Flow<Int> = violationDao.observeOffenseCount(
        studentNo = studentNo,
        schoolTerm = schoolTerm,
    )

    fun observePendingSyncCount(): Flow<Int> = violationDao.observePendingSyncCount()

    suspend fun getPendingViolations(): List<ViolationEntity> =
        violationDao.getPendingViolations()

    suspend fun markSynced(violationIds: List<String>) {
        if (violationIds.isEmpty()) return
        violationDao.markSynced(violationIds)
    }

    suspend fun markExcused(violationId: String) {
        violationDao.updateStatus(
            violationId = violationId,
            status = ViolationStatus.EXCUSED,
            syncState = SyncState.PENDING,
        )
    }

    suspend fun markResolved(violationId: String) {
        violationDao.updateStatus(
            violationId = violationId,
            status = ViolationStatus.RESOLVED,
            syncState = SyncState.PENDING,
        )
    }

    fun searchStudents(query: String): Flow<List<StudentEntity>> =
        studentDao.searchStudents(query.trim())

    suspend fun getStudent(studentNo: String): StudentEntity? =
        studentDao.getByStudentNo(studentNo)

    fun observeStudent(studentNo: String): Flow<StudentEntity?> =
        studentDao.observeByStudentNo(studentNo)
}
