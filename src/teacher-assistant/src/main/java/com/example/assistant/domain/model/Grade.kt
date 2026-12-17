package com.example.assistant.domain.model

import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

data class Grade(
    val id: Id,
    val subjectId: Subject.Id,
    val studentId: Student.Id,
    val value: Value,
    val comment: String, // TODO: Should we validate?
    val modifiedAt: Instant = Clock.System.now(),
) {
    @JvmInline
    value class Id(
        val value: Uuid = Uuid.random(),
    )

    sealed interface Value {

        enum class Numeric(val value: Double) : Value {
            // @formatter:off
            FIVE(5.0),
            FOUR_PLUS(4.5),
            FOUR(4.0),
            THREE_PLUS(3.5),
            THREE(3.0),
            TWO(2.0),
            // @formatter:on
        }

        data class Points(val points: Int) : Value
    }
}
