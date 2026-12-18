package com.example.assistant.domain.usecase

import com.example.assistant.domain.model.Grade
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.repository.GradeRepository

class CreateGradeUseCase(
    private val gradeRepository: GradeRepository,
) {

    suspend operator fun invoke(
        studentId: Student.Id,
        subjectId: Subject.Id,
        value: Grade.Value,
        comment: String,
    ): Grade {
        val grade = Grade(
            id = Grade.Id(),
            studentId = studentId,
            subjectId = subjectId,
            value = value,
            comment = comment,
        )

        gradeRepository.upsert(grade)

        return grade
    }
}
