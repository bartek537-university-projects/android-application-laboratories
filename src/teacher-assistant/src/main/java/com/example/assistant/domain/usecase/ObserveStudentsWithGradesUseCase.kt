package com.example.assistant.domain.usecase

import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.model.aggregates.StudentWithGrades
import com.example.assistant.domain.repository.EnrollmentRepository
import kotlinx.coroutines.flow.Flow

class ObserveStudentsWithGradesUseCase(
    private val enrollmentRepository: EnrollmentRepository,
) {

    operator fun invoke(subjectId: Subject.Id): Flow<List<StudentWithGrades>> {
        return enrollmentRepository.observeStudentsWithGradesBySubjectId(subjectId)
    }
}
