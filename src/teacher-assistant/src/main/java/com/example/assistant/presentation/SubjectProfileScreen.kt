package com.example.assistant.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumFlexibleTopAppBar
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.assistant.R
import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.usecase.DeleteSubjectUseCase
import com.example.assistant.domain.usecase.GetSubjectUseCase
import com.example.assistant.getContainer
import com.example.assistant.presentation.design.AppTheme
import com.example.assistant.presentation.shared.createMockSubject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Composable
fun SubjectProfileScreen(
    subjectId: Subject.Id,
    onBackClick: () -> Unit,
    onEditSubjectClick: (Subject.Id) -> Unit,
    onSubjectDeleted: () -> Unit,
    onAssignStudentClick: (Subject.Id) -> Unit,
    viewModel: SubjectProfileScreenViewModel = viewModel(
        factory = SubjectProfileScreenViewModel.create(subjectId, onSubjectDeleted),
    ),
) {
    val state by viewModel.state.collectAsState()

    SubjectProfileScreenContent(
        subject = state.subject,
        onBackClick = onBackClick,
        onEditSubjectClick = {
            onEditSubjectClick(subjectId)
        },
        onDeleteSubjectClick = {
            viewModel.onDeleteSubject()
        },
        onAssignStudentClick = {
            onAssignStudentClick(subjectId)
        },
    )
}

@Composable
private fun SubjectProfileScreenContent(
    subject: Subject?,
    onBackClick: () -> Unit,
    onEditSubjectClick: () -> Unit,
    onDeleteSubjectClick: () -> Unit,
    onAssignStudentClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            SubjectProfileAppBar(
                subject = subject,
                onBackClick = onBackClick,
                onEditClick = onEditSubjectClick,
                onDeleteClick = onDeleteSubjectClick,
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            SubjectProfileStudentListHeader(
                onAssignStudentClick = onAssignStudentClick,
            )
//            SubjectProfileSubjectList()
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun SubjectProfileScreenContentPreview() {
    AppTheme {
        SubjectProfileScreenContent(
            subject = createMockSubject(),
            onBackClick = {},
            onEditSubjectClick = {},
            onDeleteSubjectClick = {},
            onAssignStudentClick = {},
        )
    }
}

@Composable
private fun SubjectProfileAppBar(
    subject: Subject?,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {},
) {
    MediumFlexibleTopAppBar(
        navigationIcon = {
            IconButton(
                onClick = onBackClick,
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_back_24),
                    contentDescription = stringResource(R.string.back),
                )
            }
        },
        title = {
            Text(
                text = subject?.name?.value ?: "",
            )
        },
        subtitle = {
            Text(
                text = subject?.let { getSubjectOccurrenceLabel(it) } ?: "",
            )
        },
        actions = {
            IconButton(
                onClick = onEditClick,
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_edit_24),
                    contentDescription = stringResource(R.string.edit),
                )
            }
            SubjectProfileDropdownMenu(
                onDeleteClick = onDeleteClick,
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    )
}

@Composable
private fun SubjectProfileDropdownMenu(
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
                            text = stringResource(R.string.subject_profile_delete)
                        )
                    },
                    onClick = onDeleteClick,
                )
            }
        }
    }
}

@Composable
private fun SubjectProfileStudentListHeader(
    onAssignStudentClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val actionButtonSize = ButtonDefaults.ExtraSmallContainerHeight

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        Text(
            text = stringResource(R.string.subject_profile_students),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp),
        )
        Spacer(
            modifier = Modifier.weight(1f),
        )
        FilledTonalButton(
            onClick = onAssignStudentClick,
            modifier = Modifier.heightIn(actionButtonSize),
            contentPadding = ButtonDefaults.contentPaddingFor(
                actionButtonSize, hasStartIcon = false,
            )
        ) {
            Text(
                text = stringResource(R.string.subject_profile_assign_student),
            )
        }
    }
}

data class SubjectProfileScreenState(
    val subject: Subject? = null, // TODO: As flow.
)

class SubjectProfileScreenViewModel(
    private val studentId: Subject.Id,
    private val onSubjectDelete: () -> Unit,
    private val getSubjectUseCase: GetSubjectUseCase,
    private val deleteSubjectUseCase: DeleteSubjectUseCase,
) : ViewModel() {

    companion object {
        fun create(studentId: Subject.Id, onSubjectDelete: () -> Unit) = viewModelFactory {
            initializer {
                with(getContainer()) {
                    SubjectProfileScreenViewModel(
                        studentId, onSubjectDelete,
                        getSubjectUseCase, deleteSubjectUseCase,
                    )
                }
            }
        }
    }

    private val _state = MutableStateFlow(SubjectProfileScreenState())

    val state: StateFlow<SubjectProfileScreenState> = _state.asStateFlow()

    init {
        onRefreshSubjectProfile()
    }

    fun onRefreshSubjectProfile() {
        viewModelScope.launch {
            val profile = getSubjectUseCase(studentId)

            _state.update {
                it.copy(subject = profile)
            }
        }
    }

    fun onDeleteSubject() {
        viewModelScope.launch {
            deleteSubjectUseCase(studentId)
            onSubjectDelete.invoke()
        }
    }
}
