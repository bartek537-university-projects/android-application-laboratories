package com.example.assistant.data.source.dto.aggregates

import androidx.room3.Embedded
import androidx.room3.Relation
import com.example.assistant.data.source.dto.GradeDto
import com.example.assistant.data.source.dto.StudentDto
import com.example.assistant.data.source.dto.toDomain
import com.example.assistant.domain.model.aggregates.StudentWithGrades

data class StudentWithGradesDto(
    @Embedded val student: StudentDto,
    @Relation(
        parentColumns = ["student_id"],
        entityColumns = ["student_id"],
    ) val grades: List<GradeDto>,
)

fun StudentWithGradesDto.toDomain() = StudentWithGrades(
    student = student.toDomain(),
    grades = grades.map { it.toDomain() },
)
