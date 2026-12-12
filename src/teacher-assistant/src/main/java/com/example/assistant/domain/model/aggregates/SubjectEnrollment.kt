package com.example.assistant.domain.model.aggregates

import com.example.assistant.domain.model.Student

data class SubjectEnrollment(
    val student: Student,
    val isEnrolled: Boolean,
)
