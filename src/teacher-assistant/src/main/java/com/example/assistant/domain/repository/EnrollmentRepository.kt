package com.example.assistant.domain.repository

import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.model.aggregates.StudentEnrollment
import com.example.assistant.domain.model.aggregates.SubjectEnrollment

interface EnrollmentRepository {
    suspend fun getAllSubjectEnrollments(subjectId: Subject.Id): List<SubjectEnrollment>
    suspend fun getAllStudentEnrollments(studentId: Student.Id): List<StudentEnrollment>
    suspend fun enrollStudent(studentId: Student.Id, subjectId: Subject.Id)
}
