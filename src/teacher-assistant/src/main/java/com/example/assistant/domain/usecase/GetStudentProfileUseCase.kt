package com.example.assistant.domain.usecase

import com.example.assistant.domain.model.Student
import com.example.assistant.domain.repository.StudentRepository
import com.example.assistant.presentation.StudentProfile

class GetStudentProfileUseCase(
    private val studentRepository: StudentRepository,
) {

    suspend operator fun invoke(studentId: Student.Id): StudentProfile? {
        // TODO:
        val student = studentRepository.findSingleById(studentId) ?: return null

        return StudentProfile(
            student = student,
        )
    }
}
