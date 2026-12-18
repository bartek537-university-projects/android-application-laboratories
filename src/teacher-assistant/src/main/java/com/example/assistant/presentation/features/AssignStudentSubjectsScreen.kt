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
import com.example.assistant.domain.usecase.GetStudentEnrollmentsUseCase
import com.example.assistant.domain.usecase.GetStudentUseCase
import com.example.assistant.getContainer
import com.example.assistant.presentation.design.AppTheme
import com.example.assistant.presentation.features.main.clipToSection
import com.example.assistant.presentation.features.main.getSubjectOccurrenceLabel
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
fun AssignStudentSubjectsScreen(
    studentId: Student.Id,
    onSubjectsAssign: () -> Unit,
    onDismissClick: () -> Unit,
    viewModel: AssignStudentSubjectsScreenViewModel = viewModel(
        key = "assign_student_subjects_${studentId.value}",
        factory = AssignStudentSubjectsScreenViewModel.create(
            studentId = studentId,
            onSubjectsAssign = onSubjectsAssign,
        ),
    ),
) {
    val state by viewModel.state.collectAsState()

    AssignStudentSubjectsScreenContent(
        student = state.student,
        assignments = state.assignments,
        onAssignmentChange = { subjectId, isAssigned ->
            viewModel.assignSubject(subjectId, isAssigned)
        },
        onSaveClick = viewModel::save,
        onDismissClick = onDismissClick,
    )
}

@Composable
private fun AssignStudentSubjectsScreenContent(
    student: Student?,
    assignments: List<SubjectAssignment>,
    onAssignmentChange: (Subject.Id, Boolean) -> Unit,
    onSaveClick: () -> Unit,
    onDismissClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            AssignStudentSubjectsAppBar(
                student = student,
                onDismissClick = onDismissClick,
                onSaveClick = onSaveClick,
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) { padding ->
        AssignStudentSubjectsList(
            assignments = assignments,
            onAssignmentChange = onAssignmentChange,
            modifier = Modifier.padding(padding),
        )
    }
}

@Preview
@Composable
private fun AssignStudentSubjectsScreenContentPreview() {
    AppTheme {
        AssignStudentSubjectsScreenContent(
            student = createMockStudent(),
            assignments = listOf(
                SubjectAssignment(
                    subject = createMockSubject(),
                    isSelected = false,
                    isEnrolled = false,
                ),
                SubjectAssignment(
                    subject = createMockSubject(),
                    isSelected = true,
                    isEnrolled = false,
                ),
                SubjectAssignment(
                    subject = createMockSubject(),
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
private fun AssignStudentSubjectsAppBar(
    student: Student?,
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
                text = stringResource(R.string.assign_student_subjects_title)
            )
        },
        subtitle = {
            val text = student?.let {
                "${it.fullName} (${it.albumNumber.value})"
            }
            Text(
                text = text ?: "",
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
private fun AssignStudentSubjectsList(
    assignments: List<SubjectAssignment>,
    onAssignmentChange: (Subject.Id, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = remember(assignments) {
        assignments.sortedWith(
            comparator = compareBy(String.CASE_INSENSITIVE_ORDER) { it.subject.name.value },
        )
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier.padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 48.dp),
    ) {
        itemsIndexed(items) { index, assignment ->
            AssignStudentSubjectsListItem(
                assignment = assignment,
                onToggleAssignment = {
                    onAssignmentChange(assignment.subject.id, !assignment.isSelected)
                },
                modifier = Modifier.clipToSection(
                    first = index == 0, last = index == items.lastIndex,
                ),
            )
        }
    }
}

@Composable
private fun AssignStudentSubjectsListItem(
    assignment: SubjectAssignment,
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
                    text = subject.name.value
                )
            }
        },
        supportingContent = {
            Text(
                text = getSubjectOccurrenceLabel(subject),
            )
        },
        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    )
}


data class SubjectAssignment(
    val subject: Subject,
    val isSelected: Boolean,

    /** Whether the student is already enrolled in the subject. */
    val isEnrolled: Boolean = false,
)

data class AssignStudentSubjectsScreenState(
    val student: Student? = null,
    val assignments: List<SubjectAssignment> = emptyList(),
)

class AssignStudentSubjectsScreenViewModel(
    private val studentId: Student.Id,
    private val onSubjectsAssign: () -> Unit,
    private val getStudentUseCase: GetStudentUseCase,
    private val getStudentEnrollmentsUseCase: GetStudentEnrollmentsUseCase,
    private val enrollStudentUseCase: EnrollStudentUseCase,
) : ViewModel() {

    companion object {
        fun create(studentId: Student.Id, onSubjectsAssign: () -> Unit) = viewModelFactory {
            initializer {
                with(getContainer()) {
                    AssignStudentSubjectsScreenViewModel(
                        studentId = studentId,
                        onSubjectsAssign = onSubjectsAssign,
                        getStudentUseCase = getStudentUseCase,
                        getStudentEnrollmentsUseCase = getStudentEnrollmentsUseCase,
                        enrollStudentUseCase = enrollStudentUseCase,
                    )
                }
            }
        }
    }

    private val _state = MutableStateFlow(AssignStudentSubjectsScreenState())

    val state: StateFlow<AssignStudentSubjectsScreenState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val student = getStudentUseCase(
                studentId = studentId,
            )
            _state.update {
                it.copy(student = student)
            }
        }
        viewModelScope.launch {
            val enrollments = getStudentEnrollmentsUseCase(
                studentId = studentId,
            )
            val subjects = enrollments.map {
                SubjectAssignment(
                    subject = it.subject,
                    isSelected = it.isEnrolled,
                    isEnrolled = it.isEnrolled,
                )
            }
            _state.update {
                it.copy(assignments = subjects)
            }
        }
    }

    fun assignSubject(subjectId: Subject.Id, isAssigned: Boolean) {
        val assignment = _state.value.assignments.firstOrNull {
            it.subject.id == subjectId
        }

        if (assignment == null) {
            return
        }
        if (assignment.isEnrolled) {
            return
        }

        _state.update { state ->
            val assignments = state.assignments.map {
                if (it.subject.id != subjectId) {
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
        val subjectsToAssign = _state.value.assignments //
            .filter { it.isSelected && !it.isEnrolled }.map { it.subject }

        viewModelScope.launch {
            subjectsToAssign.map { subject ->
                async {
                    enrollStudentUseCase(studentId, subject.id)
                }
            }.awaitAll()

            onSubjectsAssign()
        }
    }
}
