package com.example.assistant.data.repository

import com.example.assistant.data.source.dao.EnrollmentDao
import com.example.assistant.data.source.dto.EnrollmentDto
import com.example.assistant.data.source.dto.aggregates.StudentWithGradesDto
import com.example.assistant.data.source.dto.aggregates.SubjectWithGradesDto
import com.example.assistant.data.source.dto.aggregates.toDomain
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.model.aggregates.StudentEnrollment
import com.example.assistant.domain.model.aggregates.StudentWithGrades
import com.example.assistant.domain.model.aggregates.SubjectEnrollment
import com.example.assistant.domain.model.aggregates.SubjectWithGrades
import com.example.assistant.domain.repository.EnrollmentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomEnrollmentRepository(
    val enrollmentDao: EnrollmentDao,
) : EnrollmentRepository {

    override suspend fun getAllSubjectEnrollments(subjectId: Subject.Id): List<SubjectEnrollment> {
        return enrollmentDao.getAllSubjectEnrollments(subjectId.value).map { it.toDomain() }
    }

    override suspend fun getAllStudentEnrollments(studentId: Student.Id): List<StudentEnrollment> {
        return enrollmentDao.getAllStudentEnrollments(studentId.value).map { it.toDomain() }
    }

    override fun observeSubjectsWithGradesByStudentId(studentId: Student.Id): Flow<List<SubjectWithGrades>> {
        return enrollmentDao.observeSubjectsWithGradesByStudentId(studentId.value).map {
            it.map(SubjectWithGradesDto::toDomain)
        }
    }

    override fun observeStudentsWithGradesBySubjectId(subjectId: Subject.Id): Flow<List<StudentWithGrades>> {
        return enrollmentDao.observeStudentsWithGradesBySubjectId(subjectId.value).map {
            it.map(StudentWithGradesDto::toDomain)
        }
    }

    override suspend fun enrollStudent(studentId: Student.Id, subjectId: Subject.Id) {
        val entity = EnrollmentDto(
            studentId = studentId.value,
            subjectId = subjectId.value,
        )
        enrollmentDao.insert(entity)
    }

    override suspend fun unenrollStudent(studentId: Student.Id, subjectId: Subject.Id) {
        enrollmentDao.delete(studentId.value, subjectId.value)
    }
}
