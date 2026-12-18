package com.example.assistant.domain.usecase

import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.repository.SubjectRepository

class DeleteSubjectUseCase(
    private val subjectRepository: SubjectRepository,
) {

    suspend operator fun invoke(subjectId: Subject.Id) {
        val subject = subjectRepository.findSingleById(subjectId) ?: return

        subjectRepository.delete(subject)
    }
}
