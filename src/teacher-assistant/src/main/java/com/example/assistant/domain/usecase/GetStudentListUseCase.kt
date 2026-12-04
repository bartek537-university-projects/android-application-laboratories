package com.example.assistant.domain.usecase

import com.example.assistant.domain.model.Student
import com.example.assistant.domain.repository.StudentRepository

class GetStudentListUseCase(
    private val studentRepository: StudentRepository,
) {

    suspend operator fun invoke(): List<Student> {
        return studentRepository.getAll()
    }
}
