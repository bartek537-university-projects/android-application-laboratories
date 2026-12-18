package com.example.assistant.data.repository

import com.example.assistant.data.source.dao.StudentDao
import com.example.assistant.data.source.dto.StudentDto
import com.example.assistant.data.source.dto.toDomain
import com.example.assistant.data.source.dto.toEntity
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.repository.StudentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomStudentRepository(
    val studentDao: StudentDao,
) : StudentRepository {

    override suspend fun getAll(): List<Student> {
        return studentDao.getAll().toDomain()
    }

    override suspend fun findSingleById(studentId: Student.Id): Student? {
        return studentDao.findSingleById(studentId.value)?.toDomain()
    }

    override fun observeAll(): Flow<List<Student>> {
        return studentDao.observeAll().map { it.toDomain() }
    }

    override fun observeSingleById(studentId: Student.Id): Flow<Student?> {
        return studentDao.observeSingleById(studentId.value).map { it?.toDomain() }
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

private fun List<StudentDto>.toDomain(): List<Student> {
    return map { it.toDomain() }
}
