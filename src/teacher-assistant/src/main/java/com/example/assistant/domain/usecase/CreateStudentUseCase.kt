package com.example.assistant.domain.usecase

import com.example.assistant.domain.model.Student
import com.example.assistant.domain.repository.StudentRepository

class CreateStudentUseCase(
    private val studentRepository: StudentRepository,
) {

    suspend operator fun invoke(): Student {
        val student = Student(
            id = Student.Id()
        )

        studentRepository.upsert(student)

        return student
    }
}
