package com.example.assistant.domain.model

import kotlin.uuid.Uuid

data class Subject(
    val id: Id,
    val name: String = "Android Applications",
) {
    @JvmInline
    value class Id(
        val value: Uuid = Uuid.random(),
    )
}
