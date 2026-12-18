package com.example.assistant.domain.usecase

import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.model.aggregates.SubjectEnrollment
import com.example.assistant.domain.repository.EnrollmentRepository

class GetSubjectEnrollmentsUseCase(
    private val enrollmentRepository: EnrollmentRepository,
) {

    suspend operator fun invoke(subjectId: Subject.Id): List<SubjectEnrollment> {
        return enrollmentRepository.getAllSubjectEnrollments(subjectId)
    }
}
