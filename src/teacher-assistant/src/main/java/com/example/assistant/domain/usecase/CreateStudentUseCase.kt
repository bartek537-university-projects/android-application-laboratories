package com.example.assistant.domain.usecase

import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.values.Album
import com.example.assistant.domain.model.values.Name
import com.example.assistant.domain.repository.StudentRepository

class CreateStudentUseCase(
    private val studentRepository: StudentRepository,
) {
    suspend operator fun invoke(
        firstName: String,
        lastName: String,
        albumNumber: String,
    ): Student {
        val student = Student(
            id = Student.Id(),
            firstName = Name(firstName),
            lastName = Name(lastName),
            albumNumber = Album(value = albumNumber)
        )

        studentRepository.upsert(student)

        return student
    }
}
