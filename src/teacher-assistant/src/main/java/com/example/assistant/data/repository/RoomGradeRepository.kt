package com.example.assistant.data.repository

import com.example.assistant.data.source.dao.GradeDao
import com.example.assistant.data.source.dto.toDomain
import com.example.assistant.data.source.dto.toEntity
import com.example.assistant.domain.model.Grade
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.repository.GradeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomGradeRepository(
    val gradeDao: GradeDao,
) : GradeRepository {

    override fun observeAllByStudentIdAndSubjectId(
        studentId: Student.Id, subjectId: Subject.Id,
    ): Flow<List<Grade>> {
        return gradeDao.observeAllByStudentIdAndSubjectId(studentId.value, subjectId.value)
            .map { grades ->
                grades.map { grade ->
                    grade.toDomain()
                }
            }
    }

    override suspend fun upsert(grade: Grade) {
        val entity = grade.toEntity()
        gradeDao.upsert(entity)
    }
}
