package com.example.assistant.domain.usecase

import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.aggregates.StudentEnrollment
import com.example.assistant.domain.repository.EnrollmentRepository

class GetStudentEnrollmentsUseCase(
    private val enrollmentRepository: EnrollmentRepository,
) {

    suspend operator fun invoke(studentId: Student.Id): List<StudentEnrollment> {
        return enrollmentRepository.getAllStudentEnrollments(studentId)
    }
}
