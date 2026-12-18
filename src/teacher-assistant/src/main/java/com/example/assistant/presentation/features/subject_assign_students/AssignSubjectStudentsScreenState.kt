package com.example.assistant.presentation.features.subject_assign_students

import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.Subject

data class StudentAssignment(
    val student: Student,
    val isSelected: Boolean,

    /** Whether the student is already enrolled in the subject. */
    val isEnrolled: Boolean = false,
)

data class AssignSubjectStudentsScreenState(
    val subject: Subject? = null,
    val assignments: List<StudentAssignment> = emptyList(),
)
