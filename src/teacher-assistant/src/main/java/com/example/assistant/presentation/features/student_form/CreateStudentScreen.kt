package com.example.assistant.presentation.features.student_form

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import com.example.assistant.domain.model.Student
import com.example.assistant.presentation.shared.components.TextFormField
import com.example.assistant.presentation.design.AppTheme

@Composable
fun CreateStudentScreen(
    onDismissClick: () -> Unit,
    onStudentSave: (Student.Id) -> Unit,
    viewModel: CreateStudentScreenViewModel = viewModel(
        factory = CreateStudentScreenViewModel.create(
            onStudentSave = { onStudentSave(it.id) },
        )
    ),
) {
    CreateStudentScreenContent(
        onDismissClick = onDismissClick,
        onSaveStudentClick = {
            viewModel.save()
        },
        isSaveEnabled = viewModel.isValid,
        firstNameField = viewModel.firstName,
        lastNameField = viewModel.lastName,
        albumNumberField = viewModel.albumNumber,
    )
}

@Composable
private fun CreateStudentScreenContent(
    onDismissClick: () -> Unit,
    onSaveStudentClick: () -> Unit,
    isSaveEnabled: Boolean,
    firstNameField: TextFormField,
    lastNameField: TextFormField,
    albumNumberField: TextFormField,
) {
    Scaffold(
        topBar = {
            CreateStudentTopBar(
                onDismissClick = onDismissClick,
                onSaveClick = onSaveStudentClick,
                isSaveEnabled = isSaveEnabled,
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
private fun CreateStudentScreenContentPreview() {
    AppTheme {
        CreateStudentScreenContent(
            onDismissClick = {},
            onSaveStudentClick = {},
            isSaveEnabled = false,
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
private fun CreateStudentTopBar(
    onDismissClick: () -> Unit,
    onSaveClick: () -> Unit,
    isSaveEnabled: Boolean,
) {
    MediumTopAppBar(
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
                text = stringResource(R.string.create_student_form_title)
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
