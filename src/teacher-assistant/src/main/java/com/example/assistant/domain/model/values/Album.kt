package com.example.assistant.domain.model.values

import com.example.assistant.domain.constants.Patterns

@JvmInline
value class Album(
    val value: String,
) {
    init {
        require(value.matches(Patterns.album)) {
            "Album number consists of two letters followed by at least one number."
        }
    }
}
