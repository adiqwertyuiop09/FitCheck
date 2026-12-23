package com.example.fitcheck.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey
    val studentNo: String,
    val fullName: String,
    val program: String,
    val yearLevel: Int,
    val section: String,
    val isActive: Boolean = true,
)
