package com.example.assistant.presentation.features.subject_form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.assistant.R
import com.example.assistant.presentation.design.AppTheme
import com.example.assistant.presentation.shared.components.WeekdayFormField
import com.example.assistant.presentation.shared.components.FormTextField
import com.example.assistant.presentation.shared.components.FormTimeField
import com.example.assistant.presentation.shared.components.FormWeekdayField
import com.example.assistant.presentation.shared.components.TextFormField
import com.example.assistant.presentation.shared.components.TimeFormField
import com.example.assistant.presentation.shared.createMockTextFormField

@Composable
fun SubjectForm(
    subjectNameField: TextFormField,
    weekdayField: WeekdayFormField,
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
        FormWeekdayField(
            field = weekdayField,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FormTimeField(
                field = startTimeField,
                label = stringResource(R.string.create_subject_start_time_label),
                modifier = Modifier.weight(1f),
            )
            FormTimeField(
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
            weekdayField = WeekdayFormField(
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
