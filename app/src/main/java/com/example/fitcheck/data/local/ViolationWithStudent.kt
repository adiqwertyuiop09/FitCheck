package com.example.fitcheck.data.local

import androidx.room.Embedded
import androidx.room.Relation

data class ViolationWithStudent(
    @Embedded
    val violation: ViolationEntity,
    @Relation(
        parentColumn = "studentNo",
        entityColumn = "studentNo",
    )
    val student: StudentEntity?,
)
