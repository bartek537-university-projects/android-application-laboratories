package com.example.assistant.presentation.shared

import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.values.Album
import com.example.assistant.domain.model.values.Name

fun createSampleStudent() = Student(
    id = Student.Id(),
    firstName = Name("Toby"),
    lastName = Name("Smith"),
    albumNumber = Album("ts420296")
)
