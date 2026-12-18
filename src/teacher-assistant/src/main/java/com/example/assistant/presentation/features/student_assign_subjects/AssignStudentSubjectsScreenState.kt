package com.example.assistant.presentation.features.student_assign_subjects

import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.Subject

data class SubjectAssignment(
    val subject: Subject,
    val isSelected: Boolean,

    /** Whether the student is already enrolled in the subject. */
    val isEnrolled: Boolean = false,
)

data class AssignStudentSubjectsScreenState(
    val student: Student? = null,
    val assignments: List<SubjectAssignment> = emptyList(),
)
