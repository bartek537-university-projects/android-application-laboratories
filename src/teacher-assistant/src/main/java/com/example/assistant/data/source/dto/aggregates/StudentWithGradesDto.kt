package com.example.assistant.data.source.dto.aggregates

import androidx.room3.ColumnInfo
import androidx.room3.Embedded
import androidx.room3.Relation
import com.example.assistant.data.source.dto.GradeDto
import com.example.assistant.data.source.dto.StudentDto
import com.example.assistant.data.source.dto.toDomain
import com.example.assistant.domain.model.aggregates.StudentWithGrades
import kotlin.uuid.Uuid

data class StudentWithGradesDto(
    @Embedded val student: StudentDto,
    @ColumnInfo(name = "subject_id") val subjectId: Uuid,
    @Relation(
        parentColumns = ["student_id", "subject_id"],
        entityColumns = ["student_id", "subject_id"],
    ) val grades: List<GradeDto>,
)

fun StudentWithGradesDto.toDomain() = StudentWithGrades(
    student = student.toDomain(),
    grades = grades.map { it.toDomain() },
)
