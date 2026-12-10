package com.example.assistant.domain.repository

import com.example.assistant.domain.model.Student
import kotlinx.coroutines.flow.Flow

interface StudentRepository {
    suspend fun getAll(): List<Student>
    fun observeAll(): Flow<List<Student>>
    suspend fun findSingleById(studentId: Student.Id): Student?
    suspend fun upsert(student: Student)
    suspend fun delete(student: Student)
}
