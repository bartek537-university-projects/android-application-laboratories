package com.example.assistant.data.source.dto

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.example.assistant.domain.model.Student
import kotlin.uuid.Uuid

@Entity("student")
data class StudentDto(
    @PrimaryKey @ColumnInfo("student_id") val id: Uuid,
)

fun StudentDto.toDomain() = Student(
    id = Student.Id(value = id),
)

fun Student.toEntity() = StudentDto(
    id = id.value,
)
