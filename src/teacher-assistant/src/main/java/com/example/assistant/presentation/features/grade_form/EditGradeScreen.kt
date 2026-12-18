package com.example.assistant.presentation.features.grade_form

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
        onDeleteClick = { viewModel.delete() })
}

@Composable
private fun EditGradeScreenContent(
    form: GradeFormState,
    isUpdateEnabled: Boolean,
    onDismissClick: () -> Unit,
    onUpdateClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            EditGradeTopBar(
                onDismissClick = onDismissClick,
                onUpdateClick = onUpdateClick,
                onDeleteClick = onDeleteClick,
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
            onDeleteClick = {},
        )
    }
}

@Composable
private fun EditGradeTopBar(
    onDismissClick: () -> Unit,
    onUpdateClick: () -> Unit,
    onDeleteClick: () -> Unit,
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
            ) {
                Text(
                    text = stringResource(R.string.update),
                )
            }
            EditGradeDropDownMenu(
                onDeleteClick = onDeleteClick,
                modifier = Modifier.padding(end = 12.dp),
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    )
}

@Composable
private fun EditGradeDropDownMenu(
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier,
    ) {
        IconButton(
            onClick = { expanded = true },
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_menu_24),
                contentDescription = stringResource(R.string.student_profile_menu_options),
            )
        }
        DropdownMenuPopup(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            DropdownMenuGroup(
                shapes = MenuDefaults.groupShapes(),
            ) {
                DropdownMenuItem(
                    leadingIcon = {
                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.ic_delete_24),
                            contentDescription = null,
                        )
                    },
                    text = {
                        Text(
                            text = stringResource(R.string.grade_form_delete),
                        )
                    },
                    onClick = onDeleteClick,
                )
            }
        }
    }
}
