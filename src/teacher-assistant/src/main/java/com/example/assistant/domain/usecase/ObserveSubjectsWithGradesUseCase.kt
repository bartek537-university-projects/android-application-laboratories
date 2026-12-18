package com.example.assistant.domain.usecase

import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.aggregates.SubjectWithGrades
import com.example.assistant.domain.repository.EnrollmentRepository
import kotlinx.coroutines.flow.Flow

class ObserveSubjectsWithGradesUseCase(
    private val enrollmentRepository: EnrollmentRepository,
) {

    operator fun invoke(studentId: Student.Id): Flow<List<SubjectWithGrades>> {
        return enrollmentRepository.observeSubjectsWithGradesByStudentId(studentId)
    }
}
