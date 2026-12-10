package com.example.assistant.domain.usecase

import com.example.assistant.domain.model.Student
import com.example.assistant.domain.repository.StudentRepository

class GetStudentUseCase(
    private val studentRepository: StudentRepository,
) {

    suspend operator fun invoke(studentId: Student.Id): Student? {
        return studentRepository.findSingleById(studentId)
    }
}
