package com.example.assistant.presentation.features.subject_form

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberTimePickerState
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.assistant.R
import com.example.assistant.presentation.design.AppTheme
import com.example.assistant.presentation.shared.components.DayOfWeekFormField
import com.example.assistant.presentation.shared.components.FormTextField
import com.example.assistant.presentation.shared.components.TextFormField
import com.example.assistant.presentation.shared.components.TimeFormField
import com.example.assistant.presentation.shared.createMockTextFormField
import java.time.DayOfWeek
import java.time.LocalTime

@Composable
fun SubjectForm(
    subjectNameField: TextFormField,
    weekdayField: DayOfWeekFormField,
    startTimeField: TimeFormField,
    endTimeField: TimeFormField,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FormTextField(
            field = subjectNameField,
            label = stringResource(R.string.create_subject_name_label),
            placeholder = stringResource(R.string.create_subject_name_placeholder),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Next,
                keyboardType = KeyboardType.Text,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        WeekdayField(
            field = weekdayField,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TimePickerField(
                field = startTimeField,
                label = stringResource(R.string.create_subject_start_time_label),
                modifier = Modifier.weight(1f),
            )
            TimePickerField(
                field = endTimeField,
                label = stringResource(R.string.create_subject_end_time_label),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun SubjectFormPreview() {
    AppTheme {
        SubjectForm(
            subjectNameField = createMockTextFormField(),
            weekdayField = DayOfWeekFormField(
                validator = { null },
            ),
            startTimeField = TimeFormField(
                state = rememberTimePickerState(),
                validator = { null },
            ),
            endTimeField = TimeFormField(
                state = rememberTimePickerState(),
                validator = { null },
            ),
        )
    }
}

@Composable
private fun WeekdayField(
    field: DayOfWeekFormField,
    modifier: Modifier = Modifier,
) {
    val weekdays = DayOfWeek.entries.toTypedArray()

    var expanded by remember { mutableStateOf(false) }

    val textFieldState = rememberTextFieldState()
    val weekdayText = getWeekdayText(field.value)

    LaunchedEffect(weekdayText) {
        textFieldState.setTextAndPlaceCursorAtEnd(weekdayText)
    }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier,
    ) {
        OutlinedTextField(
            state = textFieldState,
            modifier = Modifier
                .fillMaxWidth()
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
                Text(
                    text = stringResource(R.string.create_subject_weekday_label),
                )
            },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            shape = OutlinedTextFieldDefaults.roundedShape,
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            weekdays.forEach { weekday ->
                val weekdayText = getWeekdayText(weekday)

                DropdownMenuItem(
                    onClick = {
                        field.value = weekday
                        expanded = false
                    },
                    text = {
                        Text(weekdayText)
                    },
                )
            }
        }
    }
}

@Composable
private fun getWeekdayText(weekday: DayOfWeek): String {
    val dayOfWeekResourceId = when (weekday) {
        DayOfWeek.MONDAY -> R.string.every_monday
        DayOfWeek.TUESDAY -> R.string.every_tuesday
        DayOfWeek.WEDNESDAY -> R.string.every_wednesday
        DayOfWeek.THURSDAY -> R.string.every_thursday
        DayOfWeek.FRIDAY -> R.string.every_friday
        DayOfWeek.SATURDAY -> R.string.every_saturday
        DayOfWeek.SUNDAY -> R.string.every_sunday
    }
    return stringResource(dayOfWeekResourceId)
}

@Composable
private fun TimePickerField(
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
