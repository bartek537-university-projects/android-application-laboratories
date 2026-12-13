package com.example.assistant.data.repository

import com.example.assistant.data.source.dao.EnrollmentDao
import com.example.assistant.data.source.dto.EnrollmentDto
import com.example.assistant.data.source.dto.aggregates.StudentEnrollmentDto
import com.example.assistant.data.source.dto.aggregates.SubjectEnrollmentDto
import com.example.assistant.data.source.dto.aggregates.SubjectWithGradesDto
import com.example.assistant.data.source.dto.aggregates.toDomain
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.model.aggregates.StudentEnrollment
import com.example.assistant.domain.model.aggregates.SubjectEnrollment
import com.example.assistant.domain.model.aggregates.SubjectWithGrades
import com.example.assistant.domain.repository.EnrollmentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomEnrollmentRepository(
    val enrollmentDao: EnrollmentDao,
) : EnrollmentRepository {

    override suspend fun getAllSubjectEnrollments(subjectId: Subject.Id): List<SubjectEnrollment> {
        return enrollmentDao.getAllSubjectEnrollments(subjectId.value).toDomainSubjectEnrollments()
    }

    override suspend fun getAllStudentEnrollments(studentId: Student.Id): List<StudentEnrollment> {
        return enrollmentDao.getAllStudentEnrollments(studentId.value).toDomainStudentEnrollments()
    }

    override fun observeSubjectsWithGradesByStudentId(studentId: Student.Id): Flow<List<SubjectWithGrades>> {
        return enrollmentDao.observeStudentsWithGradesByStudentId(studentId.value).map {
            it.toDomainSubjectsWithGrades()
        }
    }

    override suspend fun enrollStudent(studentId: Student.Id, subjectId: Subject.Id) {
        val entity = EnrollmentDto(
            studentId = studentId.value,
            subjectId = subjectId.value,
        )
        enrollmentDao.insert(entity)
    }
}

private fun List<SubjectWithGradesDto>.toDomainSubjectsWithGrades(): List<SubjectWithGrades> {
    return map { it.toDomain() }
}

private fun List<SubjectEnrollmentDto>.toDomainSubjectEnrollments(): List<SubjectEnrollment> {
    return map { it.toDomain() }
}

private fun List<StudentEnrollmentDto>.toDomainStudentEnrollments(): List<StudentEnrollment> {
    return map { it.toDomain() }
}
