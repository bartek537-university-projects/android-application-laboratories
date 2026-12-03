package com.example.assistant.domain.models

import com.example.assistant.domain.constants.Patterns
import com.example.assistant.domain.values.AlbumNumber
import kotlin.uuid.Uuid

data class Student(
    val id: Uuid = Uuid.random(),
    val firstName: String,
    val lastName: String,
    val albumNumber: AlbumNumber,
) {
    init {
        require(firstName.matches(Patterns.name)) {
            "First name can consist of at least one letter, mark, ', `, - or space."
        }
        require(lastName.matches(Patterns.name)) {
            "Last name can consist of at least one letter, mark, ', `, - or space."
        }
    }

    val fullName: String = "$firstName $lastName"
    val initials: String = "${firstName.first()} ${lastName.first()}"
}
