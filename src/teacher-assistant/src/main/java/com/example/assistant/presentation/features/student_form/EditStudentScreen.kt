package com.example.assistant.presentation.features.student_form

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import com.example.assistant.domain.model.Student
import com.example.assistant.presentation.design.AppTheme
import com.example.assistant.presentation.shared.components.TextFormField
import com.example.assistant.presentation.shared.createMockStudent

@Composable
fun EditStudentScreen(
    studentId: Student.Id,
    onDismissClick: () -> Unit,
    onStudentUpdate: (Student.Id) -> Unit,
    viewModel: EditStudentScreenViewModel = viewModel(
        key = "_edit_student_${studentId.value}",
        factory = EditStudentScreenViewModel.create(
            studentId = studentId,
            onDismiss = onDismissClick,
            onStudentUpdate = { onStudentUpdate(it.id) },
        ),
    ),
) {
    val student by viewModel.student.collectAsState()

    EditStudentScreenContent(
        student = student,
        onDismissClick = onDismissClick,
        onSaveStudentClick = {
            viewModel.update()
        },
        isUpdateEnabled = viewModel.isValid,
        firstNameField = viewModel.firstName,
        lastNameField = viewModel.lastName,
        albumNumberField = viewModel.albumNumber,
    )
}

@Composable
private fun EditStudentScreenContent(
    student: Student?,
    onDismissClick: () -> Unit,
    onSaveStudentClick: () -> Unit,
    isUpdateEnabled: Boolean,
    firstNameField: TextFormField,
    lastNameField: TextFormField,
    albumNumberField: TextFormField,
) {
    Scaffold(
        topBar = {
            EditStudentTopBar(
                student = student,
                onDismissClick = onDismissClick,
                onSaveClick = onSaveStudentClick,
                isUpdateEnabled = isUpdateEnabled,
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) { padding ->
        StudentForm(
            firstNameField = firstNameField,
            lastNameField = lastNameField,
            albumNumberField = albumNumberField,
            onDone = onSaveStudentClick,
            modifier = Modifier
                .padding(padding)
                .padding(top = 4.dp),
        )
    }
}

@Preview
@Composable
private fun EditStudentScreenContentPreview() {
    AppTheme {
        EditStudentScreenContent(
            student = createMockStudent(),
            onDismissClick = {},
            onSaveStudentClick = {},
            isUpdateEnabled = false,
            firstNameField = TextFormField(
                state = TextFieldState(initialText = "Toby"),
                validator = { null },
            ),
            lastNameField = TextFormField(
                state = TextFieldState(initialText = "Smith"),
                validator = { null },
            ),
            albumNumberField = TextFormField(
                state = TextFieldState(initialText = ""),
                validator = { null },
            ),
        )
    }
}

@Composable
private fun EditStudentTopBar(
    student: Student?,
    onDismissClick: () -> Unit,
    onSaveClick: () -> Unit,
    isUpdateEnabled: Boolean,
) {
    val subtitle = remember(student) {
        if (student == null) {
            return@remember ""
        }
        with(student) {
            "$fullName (${albumNumber.value})"
        }
    }

    MediumFlexibleTopAppBar(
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
                text = stringResource(R.string.edit_student_form_title)
            )
        },
        subtitle = {
            Text(text = subtitle)
        },
        actions = {
            Button(
                onClick = onSaveClick,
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
