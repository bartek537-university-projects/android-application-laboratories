package com.example.assistant.domain.validators

import com.example.assistant.domain.constants.Patterns
import com.example.assistant.domain.model.Validator

class NameValidator : Validator<NameValidator.Error> {

    companion object {
        private const val MIN_LENGTH = 2
        private const val MAX_LENGTH = 24
    }

    override fun validate(text: String): Validator.Result<Error> {
        val trimmed = text.trim()

        return when {
            trimmed.length !in MIN_LENGTH..MAX_LENGTH -> Validator.Result.Invalid(
                error = Error.InvalidLength(MIN_LENGTH, MAX_LENGTH),
            )
            !Patterns.name.matches(text) -> Validator.Result.Invalid(
                error = Error.IllegalCharacters,
            )
            else -> Validator.Result.Valid
        }
    }

    sealed interface Error : Validator.Error {
        data class InvalidLength(val minimum: Int, val maximum: Int) : Error
        data object IllegalCharacters : Error
    }
}
