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
import com.example.assistant.domain.model.Grade
import com.example.assistant.presentation.design.AppTheme

@Composable
fun EditGradeScreen(
    gradeId: Grade.Id,
    onDismissClick: () -> Unit,
    onGradeUpdate: () -> Unit,
    viewModel: EditGradeScreenViewModel = viewModel(
        key = "_edit_grade_${gradeId.value}",
        factory = EditGradeScreenViewModel.create(
            gradeId = gradeId,
            onDismiss = onDismissClick,
            onGradeUpdate = onGradeUpdate,
        ),
    ),
) {
    val grade by viewModel.grade.collectAsState()

    EditGradeScreenContent(
        form = viewModel.form,
        isUpdateEnabled = grade != null && viewModel.form.isValid,
        onDismissClick = onDismissClick,
        onUpdateClick = { viewModel.update() },
    )
}

@Composable
private fun EditGradeScreenContent(
    form: GradeFormState,
    isUpdateEnabled: Boolean,
    onDismissClick: () -> Unit,
    onUpdateClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            EditGradeTopBar(
                onDismissClick = onDismissClick,
                onUpdateClick = onUpdateClick,
                isUpdateEnabled = isUpdateEnabled,
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) { padding ->
        GradeForm(
            state = form,
            onSubmit = onUpdateClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding)
                .padding(horizontal = 16.dp),
        )
    }
}

@Preview
@Composable
private fun EditGradeScreenContentPreview() {
    AppTheme {
        EditGradeScreenContent(
            form = remember { GradeFormState() },
            isUpdateEnabled = true,
            onDismissClick = {},
            onUpdateClick = {},
        )
    }
}

@Composable
private fun EditGradeTopBar(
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
                text = stringResource(R.string.edit_grade_screen_title_edit),
            )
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
