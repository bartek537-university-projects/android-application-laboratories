package com.example.assistant.domain.values

import com.example.assistant.domain.constants.Patterns

@JvmInline
value class AlbumNumber(val value: String) {
    init {
        require(value.matches(Patterns.album)) {
            "Album number consists of two letters followed by at least one number."
        }
    }
}
