package com.example.assistant.data.source.dto.aggregates

import androidx.room3.ColumnInfo
import androidx.room3.Embedded
import com.example.assistant.data.source.dto.StudentDto
import com.example.assistant.data.source.dto.toDomain
import com.example.assistant.domain.model.aggregates.SubjectEnrollment

data class SubjectEnrollmentDto(
    @Embedded val student: StudentDto,
    @ColumnInfo("is_enrolled") val isEnrolled: Boolean,
)

fun SubjectEnrollmentDto.toDomain() = SubjectEnrollment(
    student = student.toDomain(),
    isEnrolled = isEnrolled,
)
