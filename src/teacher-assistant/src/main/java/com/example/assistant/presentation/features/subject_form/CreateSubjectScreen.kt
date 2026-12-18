package com.example.assistant.presentation.features.subject_form

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.assistant.R
import com.example.assistant.domain.model.Subject
import com.example.assistant.presentation.design.AppTheme
import com.example.assistant.presentation.shared.components.DayOfWeekFormField
import com.example.assistant.presentation.shared.components.TextFormField
import com.example.assistant.presentation.shared.components.TimeFormField
import java.time.DayOfWeek

@Composable
fun CreateSubjectScreen(
    onDismissClick: () -> Unit,
    onSubjectSave: (Subject.Id) -> Unit,
    viewModel: CreateSubjectScreenViewModel = viewModel(
        factory = CreateSubjectScreenViewModel.create { onSubjectSave(it.id) },
    ),
) {
    CreateSubjectScreenContent(
        onDismissClick = onDismissClick,
        onSaveSubjectClick = {
            viewModel.save()
        },
        isSaveEnabled = viewModel.isValid,
        subjectNameField = viewModel.subjectNameField,
        weekdayField = viewModel.weekdayField,
        startTimeField = viewModel.startTimeField,
        endTimeField = viewModel.endTimeField,
    )
}

@Composable
private fun CreateSubjectScreenContent(
    onDismissClick: () -> Unit,
    onSaveSubjectClick: () -> Unit,
    isSaveEnabled: Boolean,
    subjectNameField: TextFormField,
    weekdayField: DayOfWeekFormField,
    startTimeField: TimeFormField,
    endTimeField: TimeFormField,
) {
    Scaffold(
        topBar = {
            CreateSubjectTopBar(
                onDismissClick = onDismissClick,
                onSaveClick = onSaveSubjectClick,
                isSaveEnabled = isSaveEnabled,
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) { padding ->
        SubjectForm(
            subjectNameField = subjectNameField,
            weekdayField = weekdayField,
            startTimeField = startTimeField,
            endTimeField = endTimeField,
            modifier = Modifier
                .padding(padding)
                .padding(top = 4.dp)
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun CreateSubjectScreenContentPreview() {
    AppTheme {
        CreateSubjectScreenContent(
            onDismissClick = {},
            onSaveSubjectClick = {},
            isSaveEnabled = false,
            subjectNameField = TextFormField(
                state = TextFieldState(initialText = "Android Applications"),
                validator = { null },
            ),
            weekdayField = DayOfWeekFormField(
                validator = { null },
            ),
            startTimeField = TimeFormField(
                state = TimePickerState(8, 15, is24Hour = true),
                validator = { null },
            ),
            endTimeField = TimeFormField(
                state = TimePickerState(9, 45, is24Hour = true),
                validator = { null },
            ),
        )
    }
}

@Composable
private fun CreateSubjectTopBar(
    onDismissClick: () -> Unit,
    onSaveClick: () -> Unit,
    isSaveEnabled: Boolean,
) {
    TopAppBar(
        navigationIcon = {
            IconButton(
                onClick = onDismissClick,
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_close_24),
                    contentDescription = stringResource(R.string.back),
                )
            }
        },
        title = {
            Text(
                text = stringResource(R.string.create_subject_form_title)
            )
        },
        actions = {
            Button(
                onClick = onSaveClick,
                enabled = isSaveEnabled,
                modifier = Modifier.padding(end = 12.dp),
            ) {
                Text(
                    text = stringResource(R.string.save),
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    )
}
