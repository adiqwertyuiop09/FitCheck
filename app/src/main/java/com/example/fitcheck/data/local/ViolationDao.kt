package com.example.fitcheck.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.fitcheck.model.SyncState
import com.example.fitcheck.model.ViolationStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface ViolationDao {
    @Transaction
    @Query(
        """
        SELECT * FROM violations
        WHERE loggedAt >= :startMillis AND loggedAt < :endMillis
        ORDER BY loggedAt DESC
        """,
    )
    fun observeViolationsInRange(
        startMillis: Long,
        endMillis: Long,
    ): Flow<List<ViolationWithStudent>>

    @Query(
        """
        SELECT * FROM violations
        WHERE studentNo = :studentNo AND schoolTerm = :schoolTerm
        ORDER BY loggedAt DESC
        """,
    )
    fun observeViolationsForStudent(
        studentNo: String,
        schoolTerm: String,
    ): Flow<List<ViolationEntity>>

    @Query(
        """
        SELECT COUNT(*) FROM violations
        WHERE studentNo = :studentNo
          AND schoolTerm = :schoolTerm
          AND status != 'EXCUSED'
        """,
    )
    suspend fun getOffenseCount(
        studentNo: String,
        schoolTerm: String,
    ): Int

    @Query(
        """
        SELECT COUNT(*) FROM violations
        WHERE studentNo = :studentNo
          AND schoolTerm = :schoolTerm
          AND status != 'EXCUSED'
        """,
    )
    fun observeOffenseCount(
        studentNo: String,
        schoolTerm: String,
    ): Flow<Int>

    @Query("SELECT COUNT(*) FROM violations WHERE syncState = 'PENDING'")
    fun observePendingSyncCount(): Flow<Int>

    @Query("SELECT * FROM violations WHERE syncState = 'PENDING' ORDER BY loggedAt ASC")
    suspend fun getPendingViolations(): List<ViolationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(violation: ViolationEntity)

    @Query("UPDATE violations SET status = :status, syncState = :syncState WHERE id = :violationId")
    suspend fun updateStatus(
        violationId: String,
        status: ViolationStatus,
        syncState: SyncState = SyncState.PENDING,
    )

    @Query("UPDATE violations SET syncState = 'SYNCED' WHERE id = :violationId")
    suspend fun markSynced(violationId: String)

    @Query("UPDATE violations SET syncState = 'SYNCED' WHERE id IN (:violationIds)")
    suspend fun markSynced(violationIds: List<String>)
}
