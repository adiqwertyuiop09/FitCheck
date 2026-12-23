package com.example.fitcheck.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.fitcheck.model.SyncState
import com.example.fitcheck.model.ViolationStatus
import com.example.fitcheck.model.ViolationType

@Entity(
    tableName = "violations",
    indices = [
        Index(value = ["studentNo", "schoolTerm"]),
        Index(value = ["syncState"]),
        Index(value = ["loggedAt"]),
    ],
)
data class ViolationEntity(
    @PrimaryKey
    val id: String,
    val studentNo: String,
    val loggedBy: String,
    val violationType: ViolationType,
    val notes: String = "",
    val schoolTerm: String,
    val status: ViolationStatus = ViolationStatus.RECORDED,
    val syncState: SyncState = SyncState.PENDING,
    val loggedAt: Long,
)
