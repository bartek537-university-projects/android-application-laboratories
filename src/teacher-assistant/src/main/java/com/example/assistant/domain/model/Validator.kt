package com.example.assistant.domain.model

interface Validator<out E : Validator.Error> {
    fun validate(text: String): Result<E>

    interface Error

    sealed interface Result<out E : Error> {
        data object Valid : Result<Nothing>
        data class Invalid<out E : Error>(val error: E) : Result<E>
    }
}
