package com.example.assistant.domain.model.aggregates

import com.example.assistant.domain.model.Grade
import com.example.assistant.domain.model.Student

data class StudentWithGrades(
    val student: Student,
    val grades: List<Grade>,
)
