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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.example.assistant.presentation.shared.createMockSubject
import java.time.DayOfWeek

@Composable
fun EditSubjectScreen(
    subjectId: Subject.Id,
    onDismissClick: () -> Unit,
    onSubjectUpdate: (Subject.Id) -> Unit,
    viewModel: EditSubjectScreenViewModel = viewModel(
        key = "_edit_subject_${subjectId.value}",
        factory = EditSubjectScreenViewModel.create(
            subjectId = subjectId,
            onDismiss = onDismissClick,
            onSubjectUpdate = { onSubjectUpdate(it.id) },
        ),
    ),
) {
    val subject by viewModel.subject.collectAsState()

    EditSubjectScreenContent(
        subject = subject,
        onDismissClick = onDismissClick,
        onUpdateSubjectClick = {
            viewModel.update()
        },
        isUpdateEnabled = viewModel.isValid,
        subjectNameField = viewModel.subjectNameField,
        weekdayField = viewModel.weekdayField,
        startTimeField = viewModel.startTimeField,
        endTimeField = viewModel.endTimeField,
    )
}

@Composable
private fun EditSubjectScreenContent(
    subject: Subject?,
    onDismissClick: () -> Unit,
    onUpdateSubjectClick: () -> Unit,
    isUpdateEnabled: Boolean,
    subjectNameField: TextFormField,
    weekdayField: DayOfWeekFormField,
    startTimeField: TimeFormField,
    endTimeField: TimeFormField,
) {
    Scaffold(
        topBar = {
            EditSubjectTopBar(
                subject = subject,
                onDismissClick = onDismissClick,
                onUpdateClick = onUpdateSubjectClick,
                isUpdateEnabled = isUpdateEnabled,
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
private fun EditSubjectScreenContentPreview() {
    AppTheme {
        EditSubjectScreenContent(
            subject = createMockSubject(),
            onDismissClick = {},
            onUpdateSubjectClick = {},
            isUpdateEnabled = false,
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
private fun EditSubjectTopBar(
    subject: Subject?,
    onDismissClick: () -> Unit,
    onUpdateClick: () -> Unit,
    isUpdateEnabled: Boolean,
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
                text = stringResource(R.string.edit_subject_form_title)
            )
        },
        subtitle = {
            Text(text = subject?.name?.value ?: "")
        },
        actions = {
            Button(
                onClick = onUpdateClick,
                enabled = isUpdateEnabled,
                modifier = Modifier.padding(end = 12.dp),
            ) {
                Text(
                    text = stringResource(R.string.update),
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    )
}
