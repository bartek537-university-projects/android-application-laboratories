package com.example.assistant.domain.model

import kotlin.uuid.Uuid

data class Subject(
    val id: Id
) {
    @JvmInline
    value class Id(
        val value: Uuid = Uuid.random(),
    )
}
