package com.example.assistant.data.source.dto.aggregates

import androidx.room3.ColumnInfo
import androidx.room3.Embedded
import androidx.room3.Relation
import com.example.assistant.data.source.dto.GradeDto
import com.example.assistant.data.source.dto.SubjectDto
import com.example.assistant.data.source.dto.toDomain
import com.example.assistant.domain.model.aggregates.SubjectWithGrades
import kotlin.uuid.Uuid

data class SubjectWithGradesDto(
    @Embedded val subject: SubjectDto,
    @ColumnInfo(name = "student_id") val studentId: Uuid,
    @Relation(
        parentColumns = ["student_id", "subject_id"],
        entityColumns = ["student_id", "subject_id"],
    ) val grades: List<GradeDto>,
)

fun SubjectWithGradesDto.toDomain() = SubjectWithGrades(
    subject = subject.toDomain(),
    grades = grades.map { it.toDomain() },
)
