package com.example.assistant.presentation.shared.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.TimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.assistant.R
import com.example.assistant.presentation.shared.FormField
import com.example.assistant.presentation.shared.UiText
import java.time.LocalTime

class TimeFormField(
    val state: TimePickerState,
    validator: (LocalTime) -> UiText?,
) : FormField<LocalTime>(validator) {

    override var value: LocalTime by mutableStateOf(
        value = LocalTime.of(state.hour, state.minute),
    )
}

@Composable
fun FormTimeField(
    field: TimeFormField,
    label: String,
    modifier: Modifier = Modifier,
) {
    val pick = field.value

    var wasFocused by remember { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }

    val textFieldState = rememberTextFieldState()

    LaunchedEffect(pick) {
        val text = "%02d:%02d".format(pick.hour, pick.minute)
        textFieldState.setTextAndPlaceCursorAtEnd(text)
    }

    val supportingText = field.error?.let { error ->
        @Composable {
            Text(error.asString())
        }
    }

    OutlinedTextField(
        state = textFieldState,
        modifier = modifier //
            .onFocusChanged {
                if (wasFocused && !it.isFocused) {
                    field.validate()
                }
                wasFocused = it.isFocused
            }
            .pointerInput(textFieldState.text) {
                awaitEachGesture {
                    awaitFirstDown(pass = PointerEventPass.Initial)
                    val upEvent = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                    if (upEvent != null) {
                        expanded = true
                    }
                }
            },
        readOnly = true,
        labelPosition = TextFieldLabelPosition.Inside(),
        label = {
            Text(text = label)
        },
        supportingText = supportingText?.takeIf { field.isError },
        isError = field.isError,
        shape = OutlinedTextFieldDefaults.roundedShape,
    )

    if (expanded) {
        TimePickerDialog(
            onDismissRequest = { expanded = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        field.value = with(field.state) {
                            LocalTime.of(hour, minute)
                        }
                        expanded = false
                    },
                ) {
                    Text(
                        text = stringResource(R.string.create_subject_time_select_action)
                    )
                }
            },
            title = {
                Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp),
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                )
            },
        ) {
            TimePicker(state = field.state)
        }
    }
}
