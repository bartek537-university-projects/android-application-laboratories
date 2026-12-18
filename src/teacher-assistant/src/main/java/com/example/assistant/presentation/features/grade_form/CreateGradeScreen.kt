package com.example.assistant.presentation.features.grade_form

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import com.example.assistant.domain.model.Subject
import com.example.assistant.presentation.design.AppTheme

@Composable
fun CreateGradeScreen(
    subjectId: Subject.Id,
    studentId: Student.Id,
    onDismissClick: () -> Unit,
    onGradeSave: () -> Unit,
    viewModel: CreateGradeScreenViewModel = viewModel(
        key = "_create_grade_${studentId.value}_${subjectId.value}",
        factory = CreateGradeScreenViewModel.create(
            studentId = studentId,
            subjectId = subjectId,
            onGradeSave = onGradeSave,
        ),
    ),
) {
    CreateGradeScreenContent(
        form = viewModel.form,
        onDismissClick = onDismissClick,
        onSaveClick = { viewModel.save() },
    )
}

@Composable
private fun CreateGradeScreenContent(
    form: GradeFormState,
    onDismissClick: () -> Unit,
    onSaveClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            CreateGradeTopBar(
                onDismissClick = onDismissClick,
                onSaveClick = onSaveClick,
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) { padding ->
        GradeForm(
            state = form,
            onSubmit = onSaveClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding)
                .padding(horizontal = 16.dp),
        )
    }
}

@Preview
@Composable
private fun CreateGradeScreenContentPreview() {
    AppTheme {
        CreateGradeScreenContent(
            form = remember { GradeFormState() },
            onDismissClick = {},
            onSaveClick = {},
        )
    }
}

@Composable
private fun CreateGradeTopBar(
    onDismissClick: () -> Unit,
    onSaveClick: () -> Unit,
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
                text = stringResource(R.string.edit_grade_screen_title_create),
            )
        },
        actions = {
            Button(
                onClick = onSaveClick,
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
