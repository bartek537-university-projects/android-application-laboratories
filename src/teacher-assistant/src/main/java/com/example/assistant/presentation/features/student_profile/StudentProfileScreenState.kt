package com.example.assistant.presentation.features.student_profile

import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.aggregates.SubjectWithGrades

data class StudentProfileScreenState(
    val student: Student? = null,
    val subjects: List<SubjectWithGrades> = emptyList(),
)
