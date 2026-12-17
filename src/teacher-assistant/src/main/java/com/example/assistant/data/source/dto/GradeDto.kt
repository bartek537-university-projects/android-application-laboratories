package com.example.assistant.data.source.dto

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import com.example.assistant.domain.model.Grade
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.Subject
import kotlin.time.Instant
import kotlin.uuid.Uuid

enum class GradeKind { NUMERIC, POINTS }

@Entity(
    tableName = "grade",
    foreignKeys = [
        ForeignKey(
            entity = EnrollmentDto::class,
            parentColumns = ["student_id", "subject_id"],
            childColumns = ["student_id", "subject_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["student_id", "subject_id"]),
    ],
)
data class GradeDto(
    @PrimaryKey @ColumnInfo("grade_id") val id: Uuid,
    @ColumnInfo("subject_id") val subjectId: Uuid,
    @ColumnInfo("student_id") val studentId: Uuid,
    @ColumnInfo("kind") val kind: GradeKind,
    @ColumnInfo("numeric_value") val numericValue: Grade.Value.Numeric?,
    @ColumnInfo("points_value") val pointsValue: Int?,
    @ColumnInfo("comment") val comment: String,
    @ColumnInfo("modified_at") val modifiedAt: Instant,
)

fun GradeDto.toDomain() = Grade(
    id = Grade.Id(value = id),
    subjectId = Subject.Id(value = subjectId),
    studentId = Student.Id(value = studentId),
    value = when (kind) {
        GradeKind.NUMERIC -> requireNotNull(numericValue)
        GradeKind.POINTS -> Grade.Value.Points(
            points = requireNotNull(pointsValue),
        )
    },
    comment = comment,
    modifiedAt = modifiedAt,
)

fun Grade.toEntity() = GradeDto(
    id = id.value,
    subjectId = subjectId.value,
    studentId = studentId.value,
    kind = when (value) {
        is Grade.Value.Numeric -> GradeKind.NUMERIC
        is Grade.Value.Points -> GradeKind.POINTS
    },
    numericValue = when (value) {
        is Grade.Value.Numeric -> value
        else -> null
    },
    pointsValue = when (value) {
        is Grade.Value.Points -> value.points
        else -> null
    },
    comment = comment,
    modifiedAt = modifiedAt,
)
