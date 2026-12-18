package com.example.assistant.data.source.dto

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.model.values.Name
import java.time.DayOfWeek
import java.time.LocalTime
import kotlin.uuid.Uuid

@Entity("subject")
data class SubjectDto(
    @PrimaryKey @ColumnInfo("subject_id") val id: Uuid,
    @ColumnInfo("name") val name: String,
    @ColumnInfo("day") val day: DayOfWeek,
    @ColumnInfo("start_time") val startTime: LocalTime,
    @ColumnInfo("end_time") val endTime: LocalTime,
)

fun SubjectDto.toDomain() = Subject(
    id = Subject.Id(value = id),
    name = Name(value = name),
    day = day,
    startTime = startTime,
    endTime = endTime,
)

fun Subject.toEntity() = SubjectDto(
    id = id.value,
    name = name.value,
    day = day,
    startTime = startTime,
    endTime = endTime,
)
