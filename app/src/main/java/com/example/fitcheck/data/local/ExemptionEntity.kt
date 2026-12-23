package com.example.fitcheck.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "exemptions",
    indices = [
        Index(value = ["studentNo", "validFrom", "validUntil"]),
    ],
)
data class ExemptionEntity(
    @PrimaryKey
    val id: String,
    val studentNo: String,
    val reason: String,
    val validFrom: String,
    val validUntil: String,
    val approvedBy: String,
)
