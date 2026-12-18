package com.example.assistant.domain.model.values

import com.example.assistant.domain.constants.Patterns

@JvmInline
value class Name(
    val value: String,
) {
    init {
        require(value.matches(Patterns.name)) {
            "First name can consist of at least one letter, mark, ', `, - or space."
        }
    }
}
