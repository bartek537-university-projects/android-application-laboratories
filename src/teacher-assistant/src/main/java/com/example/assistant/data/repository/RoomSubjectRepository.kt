package com.example.assistant.data.repository

import com.example.assistant.data.source.dao.SubjectDao
import com.example.assistant.data.source.dto.SubjectDto
import com.example.assistant.data.source.dto.toDomain
import com.example.assistant.data.source.dto.toEntity
import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.repository.SubjectRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomSubjectRepository(
    val subjectDao: SubjectDao,
) : SubjectRepository {

    override suspend fun getAll(): List<Subject> {
        return subjectDao.getAll().map { it.toDomain() }
    }

    override fun observeAll(): Flow<List<Subject>> {
        return subjectDao.observeAll().map { it.toDomain() }
    }

    override suspend fun upsert(subject: Subject) {
        val entity = subject.toEntity()
        subjectDao.upsert(entity)
    }
}

private fun List<SubjectDto>.toDomain(): List<Subject> {
    return map { it.toDomain() }
}
