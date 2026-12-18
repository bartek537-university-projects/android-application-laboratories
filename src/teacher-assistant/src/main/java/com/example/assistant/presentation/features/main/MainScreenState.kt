package com.example.assistant.presentation.features.main

import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.Subject

data class MainScreenState(
    val tab: MainScreenDestination = MainScreenDestination.STUDENT_LIST,
    val students: List<Student> = emptyList(),
    val subjects: List<Subject> = emptyList(),
)
