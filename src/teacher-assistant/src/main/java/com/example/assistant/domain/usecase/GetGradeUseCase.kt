package com.example.assistant.domain.usecase

import com.example.assistant.domain.model.Grade
import com.example.assistant.domain.repository.GradeRepository

class GetGradeUseCase(
    private val gradeRepository: GradeRepository,
) {
    suspend operator fun invoke(gradeId: Grade.Id): Grade? {
        return gradeRepository.findSingleById(gradeId)
    }
}
