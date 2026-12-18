package com.example.assistant.domain.usecase

import com.example.assistant.domain.model.Grade
import com.example.assistant.domain.repository.GradeRepository
import kotlin.time.Clock

class UpdateGradeUseCase(
    private val gradeRepository: GradeRepository,
) {
    suspend operator fun invoke(
        id: Grade.Id,
        value: Grade.Value,
        comment: String,
    ): Grade? {
        val original = gradeRepository //
            .findSingleById(gradeId = id) ?: return null

        val updated = original.copy(
            value = value,
            comment = comment,
            modifiedAt = Clock.System.now(),
        )

        gradeRepository.upsert(updated)

        return updated
    }
}
