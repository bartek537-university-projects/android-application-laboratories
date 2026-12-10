package com.example.assistant.data.source.dto

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.values.Album
import com.example.assistant.domain.model.values.Name
import kotlin.uuid.Uuid

@Entity("student")
data class StudentDto(
    @PrimaryKey @ColumnInfo("student_id") val id: Uuid,
    @ColumnInfo("first_name") val firstName: String,
    @ColumnInfo("last_name") val lastName: String,
    @ColumnInfo("album_number") val albumNumber: String,
)

fun StudentDto.toDomain() = Student(
    id = Student.Id(value = id),
    firstName = Name(value = firstName),
    lastName = Name(value = lastName),
    albumNumber = Album(value = albumNumber),
)

fun Student.toEntity() = StudentDto(
    id = id.value,
    firstName = firstName.value,
    lastName = lastName.value,
    albumNumber = albumNumber.value,
)
