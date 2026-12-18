package com.example.assistant.presentation.shared.components

import androidx.compose.material3.TimePickerState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
