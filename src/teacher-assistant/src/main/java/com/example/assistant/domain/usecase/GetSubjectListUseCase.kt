package com.example.assistant.domain.usecase

import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.repository.SubjectRepository
import kotlinx.coroutines.flow.Flow

class GetSubjectListUseCase(
    private val subjectRepository: SubjectRepository,
) {

    operator fun invoke(): Flow<List<Subject>> {
        return subjectRepository.observeAll()
    }
}
