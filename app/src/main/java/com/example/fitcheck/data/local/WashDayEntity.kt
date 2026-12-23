package com.example.fitcheck.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.fitcheck.model.WashDayRuleType

@Entity(
    tableName = "wash_days",
    indices = [
        Index(value = ["ruleType", "dayOfWeek"]),
        Index(value = ["ruleType", "specificDate"]),
    ],
)
data class WashDayEntity(
    @PrimaryKey
    val id: String,
    val ruleType: WashDayRuleType,
    val dayOfWeek: Int? = null,
    val specificDate: String? = null,
    val isWashDay: Boolean,
    val label: String,
)
