package com.example.assistant.domain.usecase

import com.example.assistant.domain.model.Student
import com.example.assistant.domain.repository.StudentRepository

class DeleteStudentUseCase(
    private val studentRepository: StudentRepository,
) {

    suspend operator fun invoke(studentId: Student.Id) {
        val student = studentRepository.findSingleById(studentId) ?: return

        studentRepository.delete(student)
    }
}
