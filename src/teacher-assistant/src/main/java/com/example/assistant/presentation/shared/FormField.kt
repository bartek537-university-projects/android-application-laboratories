package com.example.assistant.presentation.shared

import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@Stable
abstract class FormField<T>(
    private val validator: (T) -> UiText?,
) {
    private var isPristine by mutableStateOf(true)

    abstract val value: T

    private val _error by derivedStateOf {
        validator(value)
    }

    val error: UiText?
        get() {
            if (isPristine) {
                return null
            }
            return _error
        }

    val isError: Boolean
        get() = error != null

    val isValid: Boolean
        get() = _error == null

    fun validate() {
        isPristine = false
    }
}
