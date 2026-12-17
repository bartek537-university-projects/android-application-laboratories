package com.example.assistant.presentation.shared

import androidx.compose.foundation.text.input.TextFieldState
import com.example.assistant.domain.model.Grade
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.model.values.Album
import com.example.assistant.domain.model.values.Name
import com.example.assistant.presentation.shared.components.TextFormField
import java.time.DayOfWeek
import java.time.LocalTime

fun createMockStudent() = Student(
    id = Student.Id(),
    firstName = Name("Toby"),
    lastName = Name("Smith"),
    albumNumber = Album("ts420296")
)

fun createMockSubject() = Subject(
    id = Subject.Id(),
    name = Name("Android Applications"),
    day = DayOfWeek.FRIDAY,
    startTime = LocalTime.of(8, 0),
    endTime = LocalTime.of(12, 0),
)

fun createMockGrade(
    value: Grade.Value = Grade.Value.Numeric.FIVE,
    comment: String = "",
) = Grade(
    id = Grade.Id(),
    subjectId = Subject.Id(),
    studentId = Student.Id(),
    value = value,
    comment = comment,
)

fun createMockTextFormField(
    text: String = "",
) = TextFormField(
    state = TextFieldState(initialText = text),
    validator = { null },
)
