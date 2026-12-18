package com.example.assistant.domain.validators

import com.example.assistant.domain.constants.Patterns
import com.example.assistant.domain.model.Validator

class AlbumValidator : Validator<AlbumValidator.Error> {

    override fun validate(text: String): Validator.Result<Error> {
        return when {
            !Patterns.album.matches(text) -> Validator.Result.Invalid(
                error = Error.InvalidFormat,
            )
            else -> Validator.Result.Valid
        }
    }

    sealed interface Error : Validator.Error {
        data object InvalidFormat : Error
    }
}
