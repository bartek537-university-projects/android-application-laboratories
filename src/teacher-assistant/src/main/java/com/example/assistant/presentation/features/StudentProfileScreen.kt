package com.example.assistant.presentation.features

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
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
import com.example.assistant.domain.model.aggregates.SubjectWithGrades
import com.example.assistant.domain.usecase.DeleteStudentUseCase
import com.example.assistant.domain.usecase.ObserveStudentUseCase
import com.example.assistant.domain.usecase.ObserveSubjectsWithGradesUseCase
import com.example.assistant.getContainer
import com.example.assistant.presentation.design.AppTheme
import com.example.assistant.presentation.features.main.clipToSection
import com.example.assistant.presentation.shared.components.GradeIcon
import com.example.assistant.presentation.shared.createMockGrade
import com.example.assistant.presentation.shared.createMockStudent
import com.example.assistant.presentation.shared.createMockSubject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Composable
fun StudentProfileScreen(
    studentId: Student.Id,
    onBackClick: () -> Unit,
    onEditStudentClick: () -> Unit,
    onStudentDeleted: () -> Unit,
    onAssignSubjectClick: () -> Unit,
    onSubjectClick: (Subject.Id) -> Unit,
    viewModel: StudentProfileScreenViewModel = viewModel(
        key = "_student_profile_${studentId.value}",
        factory = StudentProfileScreenViewModel.create(studentId, onStudentDeleted),
    ),
) {
    val state by viewModel.state.collectAsState()

    StudentProfileScreenContent(
        student = state.student,
        subjects = state.subjects,
        onBackClick = onBackClick,
        onEditStudentClick = onEditStudentClick,
        onDeleteStudentClick = {
            viewModel.onDeleteStudent()
        },
        onAssignSubjectClick = onAssignSubjectClick,
        onSubjectClick = onSubjectClick,
    )
}

@Composable
private fun StudentProfileScreenContent(
    student: Student?,
    subjects: List<SubjectWithGrades>,
    onBackClick: () -> Unit,
    onEditStudentClick: () -> Unit,
    onDeleteStudentClick: () -> Unit,
    onAssignSubjectClick: () -> Unit,
    onSubjectClick: (Subject.Id) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
        rememberTopAppBarState(),
    )

    Scaffold(
        topBar = {
            StudentProfileAppBar(
                student = student,
                onBackClick = onBackClick,
                onEditClick = onEditStudentClick,
                onDeleteClick = onDeleteStudentClick,
                scrollBehavior = scrollBehavior,
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            StudentProfileSubjectListHeader(
                subjectCount = subjects.size,
                onAssignSubjectClick = onAssignSubjectClick,
            )
            StudentProfileSubjectList(
                subjects = subjects,
                onSubjectClick = onSubjectClick,
            )
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun StudentProfileScreenContentPreview() {
    AppTheme {
        StudentProfileScreenContent(
            student = createMockStudent(),
            subjects = listOf(
                SubjectWithGrades(
                    subject = createMockSubject(),
                    grades = listOf(),
                ),
                SubjectWithGrades(
                    subject = createMockSubject(),
                    grades = listOf(
                        createMockGrade(value = Grade.Value.Numeric.FOUR_PLUS),
                        createMockGrade(value = Grade.Value.Points(75)),
                    ),
                ),
            ),
            onBackClick = {},
            onEditStudentClick = {},
            onDeleteStudentClick = {},
            onAssignSubjectClick = {},
            onSubjectClick = {},
        )
    }
}

@Composable
private fun StudentProfileAppBar(
    student: Student?,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior,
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
        scrollBehavior = scrollBehavior,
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
                            text = stringResource(R.string.student_profile_delete),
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
    subjectCount: Int,
    onAssignSubjectClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val actionButtonSize = ButtonDefaults.ExtraSmallContainerHeight

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        Text(
            text = stringResource(R.string.student_profile_subjects, subjectCount),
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
    subjects: List<SubjectWithGrades>,
    onSubjectClick: (Subject.Id) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = remember(subjects) {
        subjects.sortedWith(
            comparator = compareBy(String.CASE_INSENSITIVE_ORDER) { it.subject.name.value },
        )
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        itemsIndexed(items) { index, item ->
            StudentProfileSubjectListItem(
                subject = item.subject, grades = item.grades,
                onClick = {
                    onSubjectClick(item.subject.id)
                },
                modifier = Modifier.clipToSection(
                    first = index == 0, last = index == items.lastIndex,
                ),
            )
        }
    }
}

@Composable
private fun StudentProfileSubjectListItem(
    subject: Subject,
    grades: List<Grade>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ListItem(
        onClick = onClick,
        content = {
            Text(subject.name.value)
        },
        supportingContent = {
            if (grades.isEmpty()) {
                Text(
                    text = "No grades",
                )
                return@ListItem
            }

            FlowRow(
                maxLines = 1,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                grades.forEach { grade ->
                    GradeIcon(grade.value)
                }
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
        modifier = modifier,
    )
}

data class StudentProfileScreenState(
    val student: Student? = null,
    val subjects: List<SubjectWithGrades> = emptyList(),
)

class StudentProfileScreenViewModel(
    private val studentId: Student.Id,
    private val onStudentDelete: () -> Unit,
    private val observeStudentUseCase: ObserveStudentUseCase,
    private val observeSubjectsWithGradesUseCase: ObserveSubjectsWithGradesUseCase,
    private val deleteStudentUseCase: DeleteStudentUseCase,
) : ViewModel() {

    companion object {
        fun create(studentId: Student.Id, onStudentDelete: () -> Unit) = viewModelFactory {
            initializer {
                with(getContainer()) {
                    StudentProfileScreenViewModel(
                        studentId, onStudentDelete,
                        observeStudentUseCase,
                        observeSubjectsWithGradesUseCase,
                        deleteStudentUseCase,
                    )
                }
            }
        }
    }

    private val _state = MutableStateFlow(StudentProfileScreenState())

    val state: StateFlow<StudentProfileScreenState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val student = observeStudentUseCase(studentId)

            student.collect {
                _state.update { state ->
                    state.copy(student = it)
                }
            }
        }
        viewModelScope.launch {
            val subjectsWithGrades = observeSubjectsWithGradesUseCase(studentId)

            subjectsWithGrades.collect {
                _state.update { state ->
                    state.copy(subjects = it)
                }
            }
        }
    }

    fun onDeleteStudent() {
        viewModelScope.launch {
            deleteStudentUseCase(studentId)
            onStudentDelete.invoke()
        }
    }
}
