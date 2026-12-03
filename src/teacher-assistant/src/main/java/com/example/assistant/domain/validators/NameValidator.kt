package com.example.assistant.domain.validators

import com.example.assistant.domain.constants.Patterns
import com.example.assistant.domain.validators.shared.Validator
import com.example.assistant.domain.validators.shared.ValidatorError
import com.example.assistant.domain.validators.shared.ValidatorResult

sealed interface NameValidatorError : ValidatorError {
    data class InvalidLength(val minimum: Int, val maximum: Int) : NameValidatorError
    data object IllegalCharacters : NameValidatorError
}

class NameValidator : Validator<NameValidatorError> {

    companion object {
        private const val MIN_LENGTH = 2
        private const val MAX_LENGTH = 24
    }

    override fun validate(text: String): ValidatorResult<NameValidatorError> {
        val trimmed = text.trim()

        return when {
            trimmed.length !in MIN_LENGTH..MAX_LENGTH -> ValidatorResult.Invalid(
                error = NameValidatorError.InvalidLength(MIN_LENGTH, MAX_LENGTH),
            )
            !Patterns.name.matches(text) -> ValidatorResult.Invalid(
                error = NameValidatorError.IllegalCharacters,
            )
            else -> ValidatorResult.Valid
        }
    }
}
