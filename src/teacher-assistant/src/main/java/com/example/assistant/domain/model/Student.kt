package com.example.assistant.domain.model

import com.example.assistant.domain.model.values.Album
import com.example.assistant.domain.model.values.Name
import kotlin.uuid.Uuid

data class Student(
    val id: Id,
    val firstName: Name,
    val lastName: Name,
    val albumNumber: Album,
) {
    @JvmInline
    value class Id(
        val value: Uuid = Uuid.random(),
    )

    val fullName: String = "${firstName.value} ${lastName.value}"
    val initials = "${firstName.value.first()}${lastName.value.first()}"
}
