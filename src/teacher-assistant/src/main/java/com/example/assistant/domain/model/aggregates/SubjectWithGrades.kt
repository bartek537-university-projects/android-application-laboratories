package com.example.assistant.domain.model.aggregates

import com.example.assistant.domain.model.Grade
import com.example.assistant.domain.model.Subject

data class SubjectWithGrades(
    val subject: Subject,
    val grades: List<Grade>,
)
