package com.example.assistant.domain.usecase

import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.values.Album
import com.example.assistant.domain.model.values.Name
import com.example.assistant.domain.repository.StudentRepository

class UpdateStudentUseCase(
    private val studentRepository: StudentRepository,
) {
    suspend operator fun invoke(
        id: Student.Id,
        firstName: String,
        lastName: String,
        albumNumber: String,
    ): Student? {
        val original = studentRepository //
            .findSingleById(studentId = id) ?: return null

        val updated = original.copy(
            firstName = Name(firstName),
            lastName = Name(lastName),
            albumNumber = Album(value = albumNumber)
        )

        studentRepository.upsert(updated)

        return updated
    }
}
