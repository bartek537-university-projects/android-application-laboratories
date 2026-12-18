package com.example.assistant.domain.usecase

import com.example.assistant.domain.model.Grade
import com.example.assistant.domain.repository.GradeRepository

class DeleteGradeUseCase (
    private val gradeRepository: GradeRepository,
) {

    suspend operator fun invoke(gradeId: Grade.Id) {
        val grade = gradeRepository.findSingleById(gradeId) ?: return

        gradeRepository.delete(grade)
    }
}
