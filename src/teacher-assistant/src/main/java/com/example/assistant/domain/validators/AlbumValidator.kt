package com.example.assistant.domain.validators

import com.example.assistant.domain.constants.Patterns
import com.example.assistant.domain.validators.shared.Validator
import com.example.assistant.domain.validators.shared.ValidatorError
import com.example.assistant.domain.validators.shared.ValidatorResult

sealed interface AlbumValidatorError : ValidatorError {
    data object InvalidFormat : AlbumValidatorError
}

class AlbumValidator : Validator<AlbumValidatorError> {

    override fun validate(text: String): ValidatorResult<AlbumValidatorError> {
        return when {
            !Patterns.name.matches(text) -> ValidatorResult.Invalid(
                error = AlbumValidatorError.InvalidFormat,
            )
            else -> ValidatorResult.Valid
        }
    }
}
