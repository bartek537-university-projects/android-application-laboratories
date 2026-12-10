package com.example.assistant.domain.model

import com.example.assistant.domain.model.values.Album
import com.example.assistant.domain.model.values.Name
import kotlin.uuid.Uuid

data class Student(
    val id: Id,
    val firstName: Name = Name("Toby"),
    val lastName: Name = Name("Smith"),
    val albumNumber: Album = Album("ts430296"),
) {
    @JvmInline
    value class Id(
        val value: Uuid = Uuid.random(),
    )

    val fullName: String = "${firstName.value} ${lastName.value}"
    val initials = "${firstName.value.first()}${lastName.value.first()}"
}
