package com.example.fitcheck.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM wash_days WHERE ruleType = 'WEEKLY' ORDER BY dayOfWeek ASC")
    fun observeWeeklyRules(): Flow<List<WashDayEntity>>

    @Query("SELECT * FROM wash_days WHERE ruleType = 'WEEKLY' AND dayOfWeek = :dayOfWeek LIMIT 1")
    suspend fun getWeeklyRule(dayOfWeek: Int): WashDayEntity?

    @Query("SELECT * FROM wash_days WHERE ruleType = 'WEEKLY' AND dayOfWeek = :dayOfWeek LIMIT 1")
    fun observeWeeklyRule(dayOfWeek: Int): Flow<WashDayEntity?>

    @Query("SELECT * FROM wash_days WHERE ruleType = 'SPECIFIC_DATE' ORDER BY specificDate ASC")
    fun observeSpecificDateOverrides(): Flow<List<WashDayEntity>>

    @Query("SELECT * FROM wash_days WHERE ruleType = 'SPECIFIC_DATE' AND specificDate = :isoDate LIMIT 1")
    suspend fun getSpecificDateOverride(isoDate: String): WashDayEntity?

    @Query("SELECT * FROM wash_days WHERE ruleType = 'SPECIFIC_DATE' AND specificDate = :isoDate LIMIT 1")
    fun observeSpecificDateOverride(isoDate: String): Flow<WashDayEntity?>

    @Upsert
    suspend fun upsertWashDayRule(rule: WashDayEntity)

    @Upsert
    suspend fun upsertWashDayRules(rules: List<WashDayEntity>)

    @Query("DELETE FROM wash_days WHERE id = :ruleId")
    suspend fun deleteWashDayRuleById(ruleId: String)

    @Query("DELETE FROM wash_days WHERE ruleType = 'WEEKLY' AND dayOfWeek = :dayOfWeek")
    suspend fun deleteWeeklyRule(dayOfWeek: Int)

    @Query("DELETE FROM wash_days WHERE ruleType = 'SPECIFIC_DATE' AND specificDate = :isoDate")
    suspend fun deleteSpecificDateOverride(isoDate: String)

    @Query("SELECT COUNT(*) FROM wash_days")
    suspend fun countWashDayRules(): Int

    @Query(
        """
        SELECT * FROM exemptions
        WHERE studentNo = :studentNo
          AND validFrom <= :isoDate
          AND validUntil >= :isoDate
        ORDER BY validUntil DESC
        LIMIT 1
        """,
    )
    suspend fun getActiveExemption(
        studentNo: String,
        isoDate: String,
    ): ExemptionEntity?

    @Query(
        """
        SELECT * FROM exemptions
        WHERE studentNo = :studentNo
          AND validFrom <= :isoDate
          AND validUntil >= :isoDate
        ORDER BY validUntil DESC
        LIMIT 1
        """,
    )
    fun observeActiveExemption(
        studentNo: String,
        isoDate: String,
    ): Flow<ExemptionEntity?>

    @Query(
        """
        SELECT * FROM exemptions
        WHERE validFrom <= :isoDate
          AND validUntil >= :isoDate
        ORDER BY validUntil ASC
        """,
    )
    fun observeAllActiveExemptions(isoDate: String): Flow<List<ExemptionEntity>>

    @Upsert
    suspend fun upsertExemption(exemption: ExemptionEntity)

    @Upsert
    suspend fun upsertExemptions(exemptions: List<ExemptionEntity>)

    @Query("DELETE FROM exemptions WHERE id = :exemptionId")
    suspend fun deleteExemptionById(exemptionId: String)

    @Query("SELECT COUNT(*) FROM exemptions")
    suspend fun countExemptions(): Int
}
