package com.example.assistant.domain.usecase

import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.repository.SubjectRepository
import kotlinx.coroutines.flow.Flow

class ObserveSubjectUseCase(
    private val subjectRepository: SubjectRepository,
) {

    operator fun invoke(subjectId: Subject.Id): Flow<Subject?> {
        return subjectRepository.observeSingleById(subjectId)
    }
}
