package com.example.assistant.domain.usecase

import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.repository.EnrollmentRepository

class UnenrollStudentUseCase(
    private val enrollmentRepository: EnrollmentRepository,
) {

    suspend operator fun invoke(studentId: Student.Id, subjectId: Subject.Id) {
        enrollmentRepository.unenrollStudent(studentId, subjectId)
    }
}
