package com.example.assistant.data.repository

import com.example.assistant.data.source.dao.StudentDao
import com.example.assistant.data.source.dto.toDomain
import com.example.assistant.data.source.dto.toEntity
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.repository.StudentRepository
import kotlin.uuid.Uuid

class RoomStudentRepository(
    val studentDao: StudentDao,
) : StudentRepository {

    override suspend fun getAll(): List<Student> {
        return studentDao.getAll().map { it.toDomain() }
    }

    override suspend fun findSingleById(id: Uuid): Student? {
        return studentDao.findSingleById(id)?.toDomain()
    }

    override suspend fun upsert(student: Student) {
        val entity = student.toEntity()
        studentDao.upsert(entity)
    }

    override suspend fun delete(student: Student) {
        val entity = student.toEntity()
        studentDao.delete(entity)
    }
}
