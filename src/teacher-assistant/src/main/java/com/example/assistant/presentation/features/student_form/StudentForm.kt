package com.example.assistant.presentation.features.student_form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.assistant.R
import com.example.assistant.presentation.shared.components.FormTextField
import com.example.assistant.presentation.shared.components.TextFormField
import com.example.assistant.presentation.design.AppTheme
import com.example.assistant.presentation.shared.createMockTextFormField

@Composable
fun StudentForm(
    firstNameField: TextFormField,
    lastNameField: TextFormField,
    albumNumberField: TextFormField,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FormTextField(
            field = firstNameField,
            label = stringResource(R.string.create_student_first_name_label),
            placeholder = stringResource(R.string.create_student_first_name_placeholder),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Next,
                keyboardType = KeyboardType.PersonName,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        FormTextField(
            field = lastNameField,
            label = stringResource(R.string.create_student_last_name_label),
            placeholder = stringResource(R.string.create_student_last_name_placeholder),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Next,
                keyboardType = KeyboardType.PersonName,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        FormTextField(
            field = albumNumberField,
            label = stringResource(R.string.create_student_album_number_label),
            placeholder = stringResource(R.string.create_student_album_number_placeholder),
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done,
                keyboardType = KeyboardType.PasswordVisible,
            ),
            onKeyboardAction = {
                onDone()
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun StudentFormPreview() {
    AppTheme {
        StudentForm(
            firstNameField = createMockTextFormField(),
            lastNameField = createMockTextFormField(),
            albumNumberField = createMockTextFormField(),
            onDone = { },
        )
    }
}
