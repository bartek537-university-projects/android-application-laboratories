package com.example.assistant.domain.repository

import com.example.assistant.domain.model.Subject

interface SubjectRepository {
    suspend fun getAll(): List<Subject>
}
