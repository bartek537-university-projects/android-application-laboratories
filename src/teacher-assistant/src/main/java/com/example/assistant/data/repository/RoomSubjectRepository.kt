package com.example.assistant.data.repository

import com.example.assistant.data.source.dao.SubjectDao
import com.example.assistant.data.source.dto.toDomain
import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.repository.SubjectRepository

class RoomSubjectRepository(
    val subjectDao: SubjectDao,
) : SubjectRepository {

    override suspend fun getAll(): List<Subject> {
        return subjectDao.getAll().map { it.toDomain() }
    }
}
