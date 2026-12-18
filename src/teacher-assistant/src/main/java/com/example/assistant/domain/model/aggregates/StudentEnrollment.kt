package com.example.assistant.domain.model.aggregates

import com.example.assistant.domain.model.Subject


data class StudentEnrollment(
    val subject: Subject,
    val isEnrolled: Boolean,
)
