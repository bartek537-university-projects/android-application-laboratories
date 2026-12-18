package com.example.assistant.presentation.shared.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.assistant.presentation.shared.FormField
import com.example.assistant.presentation.shared.UiText
import java.time.DayOfWeek

class DayOfWeekFormField(
    initial: DayOfWeek = DayOfWeek.MONDAY,
    validator: (DayOfWeek) -> UiText?,
) : FormField<DayOfWeek>(validator) {

    override var value by mutableStateOf(initial)
}
