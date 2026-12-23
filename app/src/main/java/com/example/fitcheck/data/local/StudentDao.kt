package com.example.fitcheck.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {
    @Query(
        """
        SELECT * FROM students
        WHERE isActive = 1
          AND (studentNo LIKE '%' || :query || '%' OR fullName LIKE '%' || :query || '%')
        ORDER BY fullName ASC
        """,
    )
    fun searchStudents(query: String): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students WHERE isActive = 1 ORDER BY fullName ASC")
    fun observeActiveStudents(): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students WHERE studentNo = :studentNo LIMIT 1")
    suspend fun getByStudentNo(studentNo: String): StudentEntity?

    @Query("SELECT * FROM students WHERE studentNo = :studentNo LIMIT 1")
    fun observeByStudentNo(studentNo: String): Flow<StudentEntity?>

    @Upsert
    suspend fun upsert(student: StudentEntity)

    @Upsert
    suspend fun upsertAll(students: List<StudentEntity>)

    @Query("SELECT COUNT(*) FROM students")
    suspend fun count(): Int
}
