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
import com.example.assistant.domain.model.aggregates.StudentWithGrades
import com.example.assistant.domain.usecase.DeleteSubjectUseCase
import com.example.assistant.domain.usecase.ObserveStudentsWithGradesUseCase
import com.example.assistant.domain.usecase.ObserveSubjectUseCase
import com.example.assistant.getContainer
import com.example.assistant.presentation.design.AppTheme
import com.example.assistant.presentation.features.main.clipToSection
import com.example.assistant.presentation.features.main.getSubjectOccurrenceLabel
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
fun SubjectProfileScreen(
    subjectId: Subject.Id,
    onBackClick: () -> Unit,
    onEditSubjectClick: () -> Unit,
    onSubjectDeleted: () -> Unit,
    onAssignStudentClick: () -> Unit,
    onStudentClick: (Student.Id) -> Unit,
    viewModel: SubjectProfileScreenViewModel = viewModel(
        key = "_subject_profile_${subjectId.value}",
        factory = SubjectProfileScreenViewModel.create(subjectId, onSubjectDeleted),
    ),
) {
    val state by viewModel.state.collectAsState()

    SubjectProfileScreenContent(
        subject = state.subject,
        students = state.studentsWithGrades,
        onBackClick = onBackClick,
        onEditSubjectClick = onEditSubjectClick,
        onDeleteSubjectClick = {
            viewModel.onDeleteSubject()
        },
        onAssignStudentClick = onAssignStudentClick,
        onStudentClick = onStudentClick,
    )
}

@Composable
private fun SubjectProfileScreenContent(
    subject: Subject?,
    students: List<StudentWithGrades>,
    onBackClick: () -> Unit,
    onEditSubjectClick: () -> Unit,
    onDeleteSubjectClick: () -> Unit,
    onAssignStudentClick: () -> Unit,
    onStudentClick: (Student.Id) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
        rememberTopAppBarState(),
    )

    Scaffold(
        topBar = {
            SubjectProfileAppBar(
                subject = subject,
                onBackClick = onBackClick,
                onEditClick = onEditSubjectClick,
                onDeleteClick = onDeleteSubjectClick,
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
            SubjectProfileStudentListHeader(
                studentCount = students.size,
                onAssignStudentClick = onAssignStudentClick,
            )
            SubjectProfileStudentList(
                students = students,
                onStudentClick = onStudentClick,
            )
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun SubjectProfileScreenContentPreview() {
    AppTheme {
        SubjectProfileScreenContent(
            subject = createMockSubject(),
            students = listOf(
                StudentWithGrades(
                    student = createMockStudent(),
                    grades = emptyList(),
                ),
                StudentWithGrades(
                    student = createMockStudent(),
                    grades = listOf(
                        createMockGrade(value = Grade.Value.Numeric.FOUR_PLUS),
                        createMockGrade(value = Grade.Value.Points(75)),
                    ),
                ),
            ),
            onBackClick = {},
            onEditSubjectClick = {},
            onDeleteSubjectClick = {},
            onAssignStudentClick = {},
            onStudentClick = {},
        )
    }
}

@Composable
private fun SubjectProfileAppBar(
    subject: Subject?,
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
        scrollBehavior = scrollBehavior,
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
    studentCount: Int,
    onAssignStudentClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val actionButtonSize = ButtonDefaults.ExtraSmallContainerHeight

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        Text(
            text = stringResource(R.string.subject_profile_students, studentCount),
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

@Composable
private fun SubjectProfileStudentList(
    students: List<StudentWithGrades>,
    onStudentClick: (Student.Id) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = remember(students) {
        // @formatter:off
        students.sortedWith(
            comparator = compareBy<StudentWithGrades, String>(String.CASE_INSENSITIVE_ORDER) { it.student.lastName.value }
                .thenBy(String.CASE_INSENSITIVE_ORDER) { it.student.firstName.value },
        )
        // @formatter:on
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        itemsIndexed(items) { index, item ->
            SubjectProfileStudentListItem(
                student = item.student, grades = item.grades,
                onClick = {
                    onStudentClick(item.student.id)
                },
                modifier = Modifier.clipToSection(
                    first = index == 0, last = index == items.lastIndex
                ),
            )
        }
    }
}

@Composable
private fun SubjectProfileStudentListItem(
    student: Student,
    grades: List<Grade>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ListItem(
        onClick = onClick,
        content = {
            Row {
                Text(
                    text = student.fullName,
                )
                Text(
                    text = " ",
                )
                Text(
                    text = "(${student.albumNumber.value})",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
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

data class SubjectProfileScreenState(
    val subject: Subject? = null,
    val studentsWithGrades: List<StudentWithGrades> = emptyList(),
)

class SubjectProfileScreenViewModel(
    private val subjectId: Subject.Id,
    private val onSubjectDelete: () -> Unit,
    private val observeSubjectUseCase: ObserveSubjectUseCase,
    private val observeStudentsWithGradesUseCase: ObserveStudentsWithGradesUseCase,
    private val deleteSubjectUseCase: DeleteSubjectUseCase,
) : ViewModel() {

    companion object {
        fun create(subjectId: Subject.Id, onSubjectDelete: () -> Unit) = viewModelFactory {
            initializer {
                with(getContainer()) {
                    SubjectProfileScreenViewModel(
                        subjectId, onSubjectDelete,
                        observeSubjectUseCase,
                        observeStudentsWithGradesUseCase,
                        deleteSubjectUseCase,
                    )
                }
            }
        }
    }

    private val _state = MutableStateFlow(SubjectProfileScreenState())

    val state: StateFlow<SubjectProfileScreenState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val subject = observeSubjectUseCase(subjectId)

            subject.collect {
                _state.update { state ->
                    state.copy(subject = it)
                }
            }
        }
        viewModelScope.launch {
            val studentsWithGrades = observeStudentsWithGradesUseCase(subjectId)

            studentsWithGrades.collect {
                _state.update { state ->
                    state.copy(studentsWithGrades = it)
                }
            }
        }
    }

    fun onDeleteSubject() {
        viewModelScope.launch {
            deleteSubjectUseCase(subjectId)
            onSubjectDelete.invoke()
        }
    }
}
