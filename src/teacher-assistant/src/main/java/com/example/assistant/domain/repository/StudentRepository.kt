package com.example.assistant.domain.repository

import com.example.assistant.domain.model.Student
import kotlinx.coroutines.flow.Flow

interface StudentRepository {
    suspend fun getAll(): List<Student>
    suspend fun findSingleById(studentId: Student.Id): Student?
    fun observeAll(): Flow<List<Student>>
    fun observeSingleById(studentId: Student.Id): Flow<Student?>
    suspend fun upsert(student: Student)
    suspend fun delete(student: Student)
}
