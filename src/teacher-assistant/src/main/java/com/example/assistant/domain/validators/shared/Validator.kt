package com.example.assistant.domain.validators.shared

interface Validator<out E : ValidatorError> {
    fun validate(text: String): ValidatorResult<E>
}
