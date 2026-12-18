package com.example.assistant.presentation.features.student_subject_profile

import com.example.assistant.domain.model.Grade
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.Subject

data class StudentSubjectProfileScreenState(
    val student: Student? = null,
    val subject: Subject? = null,
    val grades: List<Grade> = emptyList(),
)
