package com.example.assistant.domain.usecase

import com.example.assistant.domain.model.Student
import com.example.assistant.domain.repository.StudentRepository
import kotlinx.coroutines.flow.Flow

class ObserveStudentUseCase(
    private val studentRepository: StudentRepository,
) {

    operator fun invoke(studentId: Student.Id): Flow<Student?> {
        return studentRepository.observeSingleById(studentId)
    }
}
