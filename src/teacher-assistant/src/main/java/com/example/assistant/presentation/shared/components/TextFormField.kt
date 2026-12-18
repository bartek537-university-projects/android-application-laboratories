package com.example.assistant.presentation.shared.components

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import com.example.assistant.presentation.shared.FormField
import com.example.assistant.presentation.shared.UiText

class TextFormField(
    val state: TextFieldState,
    validator: (String) -> UiText?,
) : FormField<String>(validator) {

    override var value: String
        get() = state.text.toString()
        set(value) {
            state.setTextAndPlaceCursorAtEnd(value)
        }
}

@Composable
fun FormTextField(
    field: TextFormField,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    inputTransformation: InputTransformation? = null,
    outputTransformation: OutputTransformation? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions(),
    onKeyboardAction: KeyboardActionHandler? = null,
) {
    var wasFocused by remember { mutableStateOf(false) }

    val placeholderText = placeholder?.let {
        @Composable {
            Text(text = placeholder)
        }
    }
    val supportingText = field.error?.let { error ->
        @Composable {
            Text(error.asString())
        }
    }

    OutlinedTextField(
        state = field.state,
        modifier = modifier.onFocusChanged {
            if (wasFocused && !it.isFocused) {
                field.validate()
            }
            wasFocused = it.isFocused
        },
        labelPosition = TextFieldLabelPosition.Inside(),
        label = {
            Text(text = label)
        },
        placeholder = placeholderText,
        supportingText = supportingText?.takeIf { field.isError },
        isError = field.isError,
        inputTransformation = inputTransformation,
        outputTransformation = outputTransformation,
        keyboardOptions = keyboardOptions,
        onKeyboardAction = onKeyboardAction,
        lineLimits = TextFieldLineLimits.SingleLine,
        shape = OutlinedTextFieldDefaults.roundedShape,
    )
}
