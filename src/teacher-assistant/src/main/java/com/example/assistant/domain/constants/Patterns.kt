package com.example.assistant.domain.constants

object Patterns {
    val album = Regex("^[A-Za-z]{2}[0-9]+$")
    val name = Regex("^[\\p{L}\\p{M}'`\\- ]{2,24}$")
}
