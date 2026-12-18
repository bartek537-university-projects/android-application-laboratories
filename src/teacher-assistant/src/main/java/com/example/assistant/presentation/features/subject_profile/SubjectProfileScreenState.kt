package com.example.assistant.presentation.features.subject_profile

import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.model.aggregates.StudentWithGrades

data class SubjectProfileScreenState(
    val subject: Subject? = null,
    val studentsWithGrades: List<StudentWithGrades> = emptyList(),
)
