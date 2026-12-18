package com.example.assistant.presentation.shared.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import com.example.assistant.R
import com.example.assistant.presentation.shared.FormField
import com.example.assistant.presentation.shared.UiText
import java.time.DayOfWeek

class WeekdayFormField(
    initial: DayOfWeek = DayOfWeek.MONDAY,
    validator: (DayOfWeek) -> UiText?,
) : FormField<DayOfWeek>(validator) {

    override var value by mutableStateOf(initial)
}

@Composable
fun FormWeekdayField(
    field: WeekdayFormField,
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
