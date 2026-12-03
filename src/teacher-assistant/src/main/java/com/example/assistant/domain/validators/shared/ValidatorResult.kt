package com.example.assistant.domain.validators.shared

sealed interface ValidatorResult<out E : ValidatorError> {
    data object Valid : ValidatorResult<Nothing>
    data class Invalid<out E : ValidatorError>(val error: E) : ValidatorResult<E>
}
