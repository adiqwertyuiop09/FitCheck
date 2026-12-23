package com.example.fitcheck.data.local

import androidx.room.TypeConverter
import com.example.fitcheck.model.SyncState
import com.example.fitcheck.model.ViolationStatus
import com.example.fitcheck.model.ViolationType
import com.example.fitcheck.model.WashDayRuleType

class Converters {
    @TypeConverter
    fun fromViolationType(value: ViolationType): String = value.name

    @TypeConverter
    fun toViolationType(value: String): ViolationType = ViolationType.valueOf(value)

    @TypeConverter
    fun fromViolationStatus(value: ViolationStatus): String = value.name

    @TypeConverter
    fun toViolationStatus(value: String): ViolationStatus = ViolationStatus.valueOf(value)

    @TypeConverter
    fun fromSyncState(value: SyncState): String = value.name

    @TypeConverter
    fun toSyncState(value: String): SyncState = SyncState.valueOf(value)

    @TypeConverter
    fun fromWashDayRuleType(value: WashDayRuleType): String = value.name

    @TypeConverter
    fun toWashDayRuleType(value: String): WashDayRuleType = WashDayRuleType.valueOf(value)
}
