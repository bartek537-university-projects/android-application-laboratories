package com.example.assistant.domain.repository

import com.example.assistant.domain.model.Student
import kotlin.uuid.Uuid

interface StudentRepository {

    suspend fun getAll(): List<Student>
    suspend fun findSingleById(studentId: Student.Id): Student?
    suspend fun upsert(student: Student)
    suspend fun delete(student: Student)
}
