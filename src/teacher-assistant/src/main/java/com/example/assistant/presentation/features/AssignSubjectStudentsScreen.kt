package com.example.assistant.presentation.features

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.assistant.R
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.usecase.EnrollStudentUseCase
import com.example.assistant.domain.usecase.GetSubjectEnrollmentsUseCase
import com.example.assistant.domain.usecase.GetSubjectUseCase
import com.example.assistant.getContainer
import com.example.assistant.presentation.design.AppTheme
import com.example.assistant.presentation.features.main.StudentListHeader
import com.example.assistant.presentation.features.main.clipToSection
import com.example.assistant.presentation.shared.createMockStudent
import com.example.assistant.presentation.shared.createMockSubject
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Composable
fun AssignSubjectStudentsScreen(
    subjectId: Subject.Id,
    onStudentsAssign: () -> Unit,
    onDismissClick: () -> Unit,
    viewModel: AssignSubjectStudentsScreenViewModel = viewModel(
        key = "assign_subject_students_${subjectId.value}",
        factory = AssignSubjectStudentsScreenViewModel.create(
            subjectId = subjectId, onStudentsAssign = onStudentsAssign,
        ),
    ),
) {
    val state by viewModel.state.collectAsState()

    AssignSubjectStudentsScreenContent(
        subject = state.subject,
        assignments = state.assignments,
        onAssignmentChange = { studentId, isAssigned ->
            viewModel.assignStudent(studentId, isAssigned)
        },
        onSaveClick = viewModel::save,
        onDismissClick = onDismissClick,
    )
}

@Composable
private fun AssignSubjectStudentsScreenContent(
    subject: Subject?,
    assignments: List<StudentAssignment>,
    onAssignmentChange: (Student.Id, Boolean) -> Unit,
    onSaveClick: () -> Unit,
    onDismissClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            AssignSubjectStudentsAppBar(
                subjectName = subject?.name?.value ?: "",
                onDismissClick = onDismissClick,
                onSaveClick = onSaveClick,
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) { padding ->
        AssignSubjectStudentsList(
            assignments = assignments,
            onAssignmentChange = onAssignmentChange,
            modifier = Modifier.padding(padding)
        )
    }
}

@Preview
@Composable
private fun AssignSubjectStudentsScreenContentPreview() {
    AppTheme {
        AssignSubjectStudentsScreenContent(
            subject = createMockSubject(),
            assignments = listOf(
                StudentAssignment(
                    student = createMockStudent(),
                    isSelected = false,
                    isEnrolled = false,
                ),
                StudentAssignment(
                    student = createMockStudent(),
                    isSelected = true,
                    isEnrolled = false,
                ),
                StudentAssignment(
                    student = createMockStudent(),
                    isSelected = true,
                    isEnrolled = true,
                ),
            ),
            onAssignmentChange = { _, _ -> },
            onSaveClick = {},
            onDismissClick = {},
        )
    }
}

@Composable
private fun AssignSubjectStudentsAppBar(
    subjectName: String,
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
                text = stringResource(R.string.assign_subject_students_title)
            )
        },
        subtitle = {
            Text(
                text = subjectName,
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

@Composable
private fun AssignSubjectStudentsList(
    assignments: List<StudentAssignment>,
    onAssignmentChange: (Student.Id, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val groups = remember(assignments) {
        // @formatter:off
        assignments
            .sortedWith(
                comparator = compareBy<StudentAssignment, String>(String.CASE_INSENSITIVE_ORDER) { it.student.lastName.value }
                    .thenBy(String.CASE_INSENSITIVE_ORDER) { it.student.firstName.value },
            )
            .groupBy {
                it.student.lastName.value.first().uppercase()
            }
        // @formatter:on
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier.padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 48.dp),
    ) {
        groups.forEach { (initial, assignments) ->
            item {
                StudentListHeader(
                    label = initial,
                    modifier = Modifier.padding(vertical = 6.dp, horizontal = 16.dp)
                )
            }
            itemsIndexed(assignments) { index, assignment ->
                AssignSubjectStudentsListItem(
                    assignment = assignment,
                    onToggleAssignment = {
                        onAssignmentChange(assignment.student.id, !assignment.isSelected)
                    },
                    modifier = Modifier.clipToSection(
                        first = index == 0,
                        last = index == assignments.lastIndex,
                    ),
                )
            }
        }
    }
}

@Composable
private fun AssignSubjectStudentsListItem(
    assignment: StudentAssignment,
    onToggleAssignment: () -> Unit,
    modifier: Modifier = Modifier,
) = with(assignment) {
    ListItem(
        modifier = modifier,
        enabled = !isEnrolled,
        selected = isSelected,
        onClick = {
            onToggleAssignment()
        },
        leadingContent = {
            Checkbox(
                checked = isSelected,
                enabled = !isEnrolled,
                onCheckedChange = null,
            )
        },
        content = {
            Row {
                Text(
                    text = student.fullName
                )
            }
        },
        supportingContent = {
            Text(
                text = student.albumNumber.value,
            )
        },
        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    )
}

data class StudentAssignment(
    val student: Student,
    val isSelected: Boolean,

    /** Whether the student is already enrolled in the subject. */
    val isEnrolled: Boolean = false,
)

data class AssignSubjectStudentsScreenState(
    val subject: Subject? = null,
    val assignments: List<StudentAssignment> = emptyList(),
)

class AssignSubjectStudentsScreenViewModel(
    private val subjectId: Subject.Id,
    private val onStudentsAssign: () -> Unit,
    private val getSubjectUseCase: GetSubjectUseCase,
    private val getSubjectEnrollmentsUseCase: GetSubjectEnrollmentsUseCase,
    private val enrollStudentUseCase: EnrollStudentUseCase,
) : ViewModel() {

    companion object {
        fun create(subjectId: Subject.Id, onStudentsAssign: () -> Unit) = viewModelFactory {
            initializer {
                with(getContainer()) {
                    AssignSubjectStudentsScreenViewModel(
                        subjectId = subjectId,
                        onStudentsAssign = onStudentsAssign,
                        getSubjectUseCase = getSubjectUseCase,
                        getSubjectEnrollmentsUseCase = getSubjectEnrollmentsUseCase,
                        enrollStudentUseCase = enrollStudentUseCase,
                    )
                }
            }
        }
    }

    private val _state = MutableStateFlow(AssignSubjectStudentsScreenState())

    val state: StateFlow<AssignSubjectStudentsScreenState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val subject = getSubjectUseCase(
                subjectId = subjectId,
            )
            _state.update {
                it.copy(subject = subject)
            }
        }
        viewModelScope.launch {
            val enrollments = getSubjectEnrollmentsUseCase(
                subjectId = subjectId,
            )
            val students = enrollments.map {
                StudentAssignment(
                    student = it.student,
                    isSelected = it.isEnrolled,
                    isEnrolled = it.isEnrolled,
                )
            }
            _state.update {
                it.copy(assignments = students)
            }
        }
    }

    fun assignStudent(studentId: Student.Id, isAssigned: Boolean) {
        val assignment = _state.value.assignments.firstOrNull {
            it.student.id == studentId
        }

        if (assignment == null) {
            return
        }
        if (assignment.isEnrolled) {
            return
        }

        _state.update { state ->
            val assignments = state.assignments.map {
                // Rewrite only the changed student.
                if (it.student.id != studentId) {
                    return@map it
                }
                assignment.copy(
                    isSelected = isAssigned,
                )
            }

            state.copy(
                assignments = assignments,
            )
        }
    }

    fun save() {
        val studentsToAssign = _state.value.assignments //
            .filter { it.isSelected && !it.isEnrolled } //
            .map { it.student }

        viewModelScope.launch {
            studentsToAssign.map { student ->
                async {
                    enrollStudentUseCase(student.id, subjectId)
                }
            }.awaitAll()

            onStudentsAssign()
        }
    }
}
