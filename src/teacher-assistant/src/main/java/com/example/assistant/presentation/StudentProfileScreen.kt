package com.example.assistant.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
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
import androidx.compose.ui.draw.clip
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
import com.example.assistant.domain.model.Grade
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.usecase.DeleteStudentUseCase
import com.example.assistant.domain.usecase.GetStudentUseCase
import com.example.assistant.getContainer
import com.example.assistant.presentation.components.GradeIcon
import com.example.assistant.presentation.design.AppTheme
import com.example.assistant.presentation.shared.createMockStudent
import com.example.assistant.presentation.shared.createMockSubject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Composable
fun StudentProfileScreen(
    studentId: Student.Id,
    onBackClick: () -> Unit,
    onEditStudentClick: (Student.Id) -> Unit,
    onStudentDeleted: () -> Unit,
    onAssignSubjectClick: (Student.Id) -> Unit,
    viewModel: StudentProfileScreenViewModel = viewModel(
        factory = StudentProfileScreenViewModel.create(studentId, onStudentDeleted),
    ),
) {
    val state by viewModel.state.collectAsState()

    StudentProfileScreenContent(
        student = state.student,
        onBackClick = onBackClick,
        onEditStudentClick = {
            onEditStudentClick(studentId)
        },
        onDeleteStudentClick = {
            viewModel.onDeleteStudent()
        },
        onAssignSubjectClick = {
            onAssignSubjectClick(studentId)
        },
    )
}

@Composable
private fun StudentProfileScreenContent(
    student: Student?,
    onBackClick: () -> Unit,
    onEditStudentClick: () -> Unit,
    onDeleteStudentClick: () -> Unit,
    onAssignSubjectClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            StudentProfileAppBar(
                student = student,
                onBackClick = onBackClick,
                onEditClick = onEditStudentClick,
                onDeleteClick = onDeleteStudentClick,
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            StudentProfileSubjectListHeader(
                onAssignSubjectClick = onAssignSubjectClick
            )
            StudentProfileSubjectList()
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun StudentProfileScreenContentPreview() {
    AppTheme {
        StudentProfileScreenContent(
            student = createMockStudent(),
            onBackClick = {},
            onEditStudentClick = {},
            onDeleteStudentClick = {},
            onAssignSubjectClick = {},
        )
    }
}

@Composable
private fun StudentProfileAppBar(
    student: Student?,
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
            Text(text = student?.fullName ?: "")
        },
        subtitle = {
            Text(text = student?.albumNumber?.value ?: "")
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
            StudentProfileDropdownMenu(
                onDeleteClick = onDeleteClick,
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    )
}

@Composable
private fun StudentProfileDropdownMenu(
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
                            text = stringResource(R.string.student_profile_delete)
                        )
                    },
                    onClick = onDeleteClick,
                )
            }
        }
    }
}

@Composable
private fun StudentProfileSubjectListHeader(
    onAssignSubjectClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val actionButtonSize = ButtonDefaults.ExtraSmallContainerHeight

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        Text(
            text = stringResource(R.string.student_profile_subjects),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp),
        )
        Spacer(
            modifier = Modifier.weight(1f),
        )
        FilledTonalButton(
            onClick = onAssignSubjectClick,
            modifier = Modifier.heightIn(actionButtonSize),
            contentPadding = ButtonDefaults.contentPaddingFor(
                actionButtonSize, hasStartIcon = false,
            )
        ) {
            Text(
                text = stringResource(R.string.student_profile_assign_subject),
            )
        }
    }
}

@Composable
private fun StudentProfileSubjectList(
    // TODO: List of subjects with grades.
    // TODO: Item click listener.
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.clip(RoundedCornerShape(16.dp)),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        items(listOf(1, 2, 3, 4)) { subject ->
            StudentProfileSubjectListItem(
                subject = createMockSubject(),
                onClick = {},
            )
        }
    }
}

@Composable
private fun StudentProfileSubjectListItem(
    subject: Subject, // TODO: Subject with grades.
    onClick: () -> Unit,
) {
    ListItem(
        onClick = onClick,
        content = {
            Text(subject.name.value)
        },
        supportingContent = {
            FlowRow(
                maxLines = 1,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                GradeIcon(grade = Grade.Value.Numeric.FIVE)
                GradeIcon(grade = Grade.Value.Numeric.FOUR_PLUS)
                GradeIcon(grade = Grade.Value.Numeric.TWO)
                GradeIcon(grade = Grade.Value.Points(23))
                GradeIcon(grade = Grade.Value.Points(100))

            }
        },
        trailingContent = {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_expand_right_24),
                contentDescription = null,
            )
        },
        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    )
}

data class StudentProfileScreenState(
    val student: Student? = null, // TODO: As flow.
)

class StudentProfileScreenViewModel(
    private val studentId: Student.Id,
    private val onStudentDelete: () -> Unit,
    private val getStudentUseCase: GetStudentUseCase,
    private val deleteStudentUseCase: DeleteStudentUseCase,
) : ViewModel() {

    companion object {
        fun create(studentId: Student.Id, onStudentDelete: () -> Unit) = viewModelFactory {
            initializer {
                with(getContainer()) {
                    StudentProfileScreenViewModel(
                        studentId, onStudentDelete,
                        getStudentUseCase, deleteStudentUseCase,
                    )
                }
            }
        }
    }

    private val _state = MutableStateFlow(StudentProfileScreenState())

    val state: StateFlow<StudentProfileScreenState> = _state.asStateFlow()

    init {
        onRefreshStudentProfile()
    }

    private var refreshStudentProfileJob: Job? = null
    private var deleteStudentJob: Job? = null

    fun onRefreshStudentProfile() {
        refreshStudentProfileJob?.cancel()

        refreshStudentProfileJob = viewModelScope.launch {
            val profile = getStudentUseCase(studentId)

            _state.update {
                it.copy(student = profile)
            }
        }
    }

    fun onDeleteStudent() {
        deleteStudentJob?.cancel()

        deleteStudentJob = viewModelScope.launch {
            deleteStudentUseCase(studentId)
            onStudentDelete.invoke()
        }
    }
}
