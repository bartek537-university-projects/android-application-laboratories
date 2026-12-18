package com.example.assistant.data.source.dto

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import kotlin.uuid.Uuid

@Entity(
    tableName = "enrollment",
    primaryKeys = ["student_id", "subject_id"],
    foreignKeys = [
        ForeignKey(
            entity = StudentDto::class,
            parentColumns = ["student_id"],
            childColumns = ["student_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = SubjectDto::class,
            parentColumns = ["subject_id"],
            childColumns = ["subject_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["student_id"]),
        Index(value = ["subject_id"]),
    ],
)
data class EnrollmentDto(
    @ColumnInfo("student_id") val studentId: Uuid,
    @ColumnInfo("subject_id") val subjectId: Uuid,
)
