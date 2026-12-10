package com.example.assistant.domain.model

import kotlin.uuid.Uuid

data class Grade(
    val id: Id,
    val value: Value,
) {
    @JvmInline
    value class Id(
        val value: Uuid = Uuid.random()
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
