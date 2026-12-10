package com.example.assistant.data.source.dto

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.example.assistant.domain.model.Subject
import kotlin.uuid.Uuid

@Entity("subject")
data class SubjectDto(
    @PrimaryKey @ColumnInfo("subject_id") val id: Uuid,
)

fun SubjectDto.toDomain() = Subject(
    id = Subject.Id(value = id),
)

fun Subject.toEntity() = SubjectDto(
    id = id.value,
)
