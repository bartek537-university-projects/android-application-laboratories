package com.example.assistant.domain.usecase

import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.repository.SubjectRepository

class GetSubjectUseCase(
    private val subjectRepository: SubjectRepository,
) {

    suspend operator fun invoke(subjectId: Subject.Id): Subject? {
        return subjectRepository.findSingleById(subjectId)
    }
}
