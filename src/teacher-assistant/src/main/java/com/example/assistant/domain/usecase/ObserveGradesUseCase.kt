package com.example.assistant.domain.usecase

import com.example.assistant.domain.model.Grade
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.repository.GradeRepository
import kotlinx.coroutines.flow.Flow

class ObserveGradesUseCase(
    private val gradeRepository: GradeRepository,
) {

    operator fun invoke(studentId: Student.Id, subjectId: Subject.Id): Flow<List<Grade>> {
        return gradeRepository.observeAllByStudentIdAndSubjectId(studentId, subjectId)
    }
}
