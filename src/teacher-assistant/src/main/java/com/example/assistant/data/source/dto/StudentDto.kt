package com.example.assistant.data.source.dto

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import kotlin.uuid.Uuid

@Entity("student")
data class StudentDto(
    @PrimaryKey @ColumnInfo("student_id") val id: Uuid,
)
