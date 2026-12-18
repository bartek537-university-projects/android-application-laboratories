package com.example.assistant.domain.usecase

import com.example.assistant.domain.model.Student
import com.example.assistant.domain.repository.StudentRepository
import kotlinx.coroutines.flow.Flow

class GetStudentListUseCase(
    private val studentRepository: StudentRepository,
) {

    operator fun invoke(): Flow<List<Student>> {
        return studentRepository.observeAll()
    }
}
