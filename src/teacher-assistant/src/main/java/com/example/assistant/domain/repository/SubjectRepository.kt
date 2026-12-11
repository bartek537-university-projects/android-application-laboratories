package com.example.assistant.domain.repository

import com.example.assistant.domain.model.Subject
import kotlinx.coroutines.flow.Flow

interface SubjectRepository {
    suspend fun getAll(): List<Subject>
    fun observeAll(): Flow<List<Subject>>
    suspend fun findSingleById(subjectId: Subject.Id): Subject?
    suspend fun upsert(subject: Subject)
    suspend fun delete(subject: Subject)
}
