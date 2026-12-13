package com.example.assistant.data.source.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Query
import androidx.room3.Upsert
import com.example.assistant.data.source.dto.StudentDto
import kotlinx.coroutines.flow.Flow
import kotlin.uuid.Uuid

@Dao
interface StudentDao {

    @Query("SELECT * FROM student")
    suspend fun getAll(): List<StudentDto>

    @Query("SELECT * FROM student WHERE student_id = :studentId LIMIT 1")
    suspend fun findSingleById(studentId: Uuid): StudentDto?

    @Query("SELECT * FROM student")
    fun observeAll(): Flow<List<StudentDto>>

    @Query("SELECT * FROM student WHERE student_id = :studentId LIMIT 1")
    fun observeSingleById(studentId: Uuid): Flow<StudentDto?>

    @Upsert
    suspend fun upsert(student: StudentDto)

    @Delete
    suspend fun delete(student: StudentDto)
}
