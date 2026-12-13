package com.example.assistant.domain.repository

import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.model.aggregates.StudentEnrollment
import com.example.assistant.domain.model.aggregates.SubjectEnrollment
import com.example.assistant.domain.model.aggregates.SubjectWithGrades
import kotlinx.coroutines.flow.Flow

interface EnrollmentRepository {
    suspend fun getAllSubjectEnrollments(subjectId: Subject.Id): List<SubjectEnrollment>
    suspend fun getAllStudentEnrollments(studentId: Student.Id): List<StudentEnrollment>
    fun observeSubjectsWithGradesByStudentId(studentId: Student.Id): Flow<List<SubjectWithGrades>>
    suspend fun enrollStudent(studentId: Student.Id, subjectId: Subject.Id)
}
