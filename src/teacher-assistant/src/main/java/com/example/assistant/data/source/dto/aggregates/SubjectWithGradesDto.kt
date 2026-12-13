package com.example.assistant.data.source.dto.aggregates

import androidx.room3.Embedded
import androidx.room3.Relation
import com.example.assistant.data.source.dto.GradeDto
import com.example.assistant.data.source.dto.SubjectDto
import com.example.assistant.data.source.dto.toDomain
import com.example.assistant.domain.model.aggregates.SubjectWithGrades

data class SubjectWithGradesDto(
    @Embedded val subject: SubjectDto,
    @Relation(
        parentColumns = ["subject_id"],
        entityColumns = ["subject_id"],
    ) val grades: List<GradeDto>,
)

fun SubjectWithGradesDto.toDomain() = SubjectWithGrades(
    subject = subject.toDomain(),
    grades = grades.map { it.toDomain() },
)
