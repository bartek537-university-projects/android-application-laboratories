package com.example.assistant.data.source.dto.aggregates

import androidx.room3.ColumnInfo
import androidx.room3.Embedded
import com.example.assistant.data.source.dto.SubjectDto
import com.example.assistant.data.source.dto.toDomain
import com.example.assistant.domain.model.aggregates.StudentEnrollment

data class StudentEnrollmentDto(
    @Embedded val subject: SubjectDto,
    @ColumnInfo("is_enrolled") val isEnrolled: Boolean,
)

fun StudentEnrollmentDto.toDomain() = StudentEnrollment(
    subject = subject.toDomain(),
    isEnrolled = isEnrolled,
)
