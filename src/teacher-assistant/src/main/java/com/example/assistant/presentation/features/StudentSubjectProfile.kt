package com.example.assistant.presentation.features

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.contentType
import androidx.compose.ui.draw.clip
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
import com.example.assistant.domain.usecase.GetStudentUseCase
import com.example.assistant.domain.usecase.GetSubjectUseCase
import com.example.assistant.domain.usecase.ObserveGradesUseCase
import com.example.assistant.domain.usecase.UnenrollStudentUseCase
import com.example.assistant.getContainer
import com.example.assistant.presentation.shared.components.GradeIcon
import com.example.assistant.presentation.design.AppTheme
import com.example.assistant.presentation.features.main.clipToSection
import com.example.assistant.presentation.shared.createMockGrade
import com.example.assistant.presentation.shared.createMockStudent
import com.example.assistant.presentation.shared.createMockSubject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.time.toJavaInstant

@Composable
fun StudentSubjectProfileScreen(
    studentId: Student.Id,
    subjectId: Subject.Id,
    onBackClick: () -> Unit,
    onOpenStudentProfileClick: () -> Unit,
    onOpenSubjectProfileClick: () -> Unit,
    onAddGradeClick: () -> Unit,
    onEditGradeClick: (Grade.Id) -> Unit,
    onStudentUnenroll: () -> Unit,
    viewModel: StudentSubjectProfileScreenViewModel = viewModel(
        key = "student_subject_profile_${studentId.value}_${subjectId.value}",
        factory = StudentSubjectProfileScreenViewModel.create(
            studentId = studentId,
            subjectId = subjectId,
            onStudentUnenroll = onStudentUnenroll,
        ),
    ),
) {
    val state by viewModel.state.collectAsState()

    StudentSubjectProfileScreenContent(
        student = state.student,
        subject = state.subject,
        grades = state.grades,
        onBackClick = onBackClick,
        onOpenStudentProfileClick = onOpenStudentProfileClick,
        onOpenSubjectProfileClick = onOpenSubjectProfileClick,
        onUnenrollStudentClick = viewModel::unenrollStudent,
        onAddGradeClick = onAddGradeClick,
        onEditGradeClick = onEditGradeClick,
    )
}

@Composable
private fun StudentSubjectProfileScreenContent(
    student: Student?,
    subject: Subject?,
    grades: List<Grade>,
    onBackClick: () -> Unit,
    onOpenStudentProfileClick: () -> Unit,
    onOpenSubjectProfileClick: () -> Unit,
    onUnenrollStudentClick: () -> Unit,
    onAddGradeClick: () -> Unit,
    onEditGradeClick: (Grade.Id) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
        rememberTopAppBarState(),
    )

    Scaffold(
        topBar = {
            StudentSubjectProfileAppBar(
                student = student,
                subject = subject,
                onBackClick = onBackClick,
                onOpenStudentProfileClick = onOpenStudentProfileClick,
                onOpenSubjectProfileClick = onOpenSubjectProfileClick,
                onUnenrollStudentClick = onUnenrollStudentClick,
                scrollBehavior = scrollBehavior,
            )
        },
        floatingActionButton = {
            StudentSubjectProfileFloatingActionButton(
                onClick = onAddGradeClick,
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
    ) { padding ->
        StudentSubjectProfileGradeList(
            grades = grades,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            onGradeClick = onEditGradeClick,
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun StudentSubjectProfileScreenContentPreview(

) {
    AppTheme {
        StudentSubjectProfileScreenContent(
            student = createMockStudent(),
            subject = createMockSubject(),
            grades = listOf(
                createMockGrade(
                    value = Grade.Value.Numeric.FIVE,
                    comment = "Android Views",
                ),
                createMockGrade(
                    value = Grade.Value.Points(75),
                    comment = "Project",
                ),
            ),
            onBackClick = {},
            onOpenStudentProfileClick = {},
            onOpenSubjectProfileClick = {},
            onUnenrollStudentClick = {},
            onAddGradeClick = {},
            onEditGradeClick = {},
        )
    }
}

@Composable
private fun StudentSubjectProfileAppBar(
    student: Student?,
    subject: Subject?,
    onBackClick: () -> Unit,
    onOpenStudentProfileClick: () -> Unit,
    onOpenSubjectProfileClick: () -> Unit,
    onUnenrollStudentClick: () -> Unit,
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
            Row {
                Text(
                    text = student?.fullName ?: "",
                )
                Text(
                    text = " ",
                )
                Text(
                    text = "(${student?.albumNumber?.value ?: ""})",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        subtitle = {
            Text(
                text = subject?.name?.value ?: "",
            )
        },
        actions = {
            StudentSubjectProfileDropdownMenu(
                onOpenStudentProfileClick = onOpenStudentProfileClick,
                onOpenSubjectProfileClick = onOpenSubjectProfileClick,
                onUnenrollStudentClick = onUnenrollStudentClick,
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        scrollBehavior = scrollBehavior,
    )
}

@Composable
private fun StudentSubjectProfileDropdownMenu(
    onOpenStudentProfileClick: () -> Unit,
    onOpenSubjectProfileClick: () -> Unit,
    onUnenrollStudentClick: () -> Unit,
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
                contentDescription = stringResource(R.string.student_subject_profile_menu_options),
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
                            imageVector = ImageVector.vectorResource(R.drawable.ic_person_outline_24),
                            contentDescription = null,
                        )
                    },
                    text = {
                        Text(
                            text = stringResource(R.string.student_subject_profile_open_student_profile),
                        )
                    },
                    onClick = onOpenStudentProfileClick,
                )
                DropdownMenuItem(
                    leadingIcon = {
                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.ic_book_outline_24),
                            contentDescription = null,
                        )
                    },
                    text = {
                        Text(
                            text = stringResource(R.string.student_subject_profile_open_subject_profile),
                        )
                    },
                    onClick = onOpenSubjectProfileClick,
                )
            }
            DropdownMenuGroup(
                shapes = MenuDefaults.groupShapes(),
            ) {
                DropdownMenuItem(
                    leadingIcon = {
                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.ic_minus_24),
                            contentDescription = null,
                        )
                    },
                    text = {
                        Text(
                            text = stringResource(R.string.student_subject_profile_unenroll_student_click),
                        )
                    },
                    onClick = onUnenrollStudentClick,
                )
            }
        }
    }
}

@Composable
private fun StudentSubjectProfileFloatingActionButton(
    onClick: () -> Unit,
) {
    FloatingActionButton(
        onClick = onClick,
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.ic_add_24),
            contentDescription = stringResource(R.string.student_subject_profile_add_grade),
        )
    }
}

@Composable
private fun StudentSubjectProfileGradeList(
    grades: List<Grade>,
    modifier: Modifier = Modifier,
    onGradeClick: (Grade.Id) -> Unit,
) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 48.dp),
    ) {
        itemsIndexed(grades) { index, grade ->
            StudentSubjectProfileGradeListItem(
                grade = grade,
                onClick = { onGradeClick(grade.id) },
                modifier = Modifier.clipToSection(
                    first = index == 0, last = index == grades.lastIndex,
                )
            )
        }
    }
}

@Composable
private fun StudentSubjectProfileGradeListItem(
    grade: Grade,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val comment = grade.comment.ifEmpty {
        stringResource(R.string.student_subject_profile_grade_no_comment)
    }
    val date = remember {
        val instant = grade.modifiedAt.toJavaInstant()

        val pattern = DateFormat.getBestDateTimePattern(Locale.getDefault(), "MMMd")
        val formatter = DateTimeFormatter.ofPattern(pattern, Locale.getDefault())
            .withZone(ZoneId.systemDefault())

        formatter.format(instant)
    }

    ListItem(
        leadingContent = {
            GradeIcon(
                grade = grade.value,
                modifier = Modifier
                    .height(40.dp)
                    .widthIn(min = 40.dp),
                style = MaterialTheme.typography.titleMedium,
            )
        },
        content = {
            Text(text = comment)
        },
        supportingContent = {
            Text(
                text = stringResource(R.string.student_subject_profile_grade_modified_at, date)
            )
        },
        onClick = onClick,
        modifier = modifier,
    )
}

data class StudentSubjectProfileScreenState(
    val student: Student? = null,
    val subject: Subject? = null,
    val grades: List<Grade> = emptyList(),
)

class StudentSubjectProfileScreenViewModel(
    private val studentId: Student.Id,
    private val subjectId: Subject.Id,
    private val onStudentUnenroll: () -> Unit,
    private val getStudentUseCase: GetStudentUseCase,
    private val getSubjectUseCase: GetSubjectUseCase,
    private val observeGradesUseCase: ObserveGradesUseCase,
    private val unenrollStudentUseCase: UnenrollStudentUseCase,
) : ViewModel() {

    companion object {
        fun create(
            studentId: Student.Id,
            subjectId: Subject.Id,
            onStudentUnenroll: () -> Unit,
        ) = viewModelFactory {
            initializer {
                with(getContainer()) {
                    StudentSubjectProfileScreenViewModel(
                        studentId = studentId,
                        subjectId = subjectId,
                        onStudentUnenroll = onStudentUnenroll,
                        getStudentUseCase = getStudentUseCase,
                        getSubjectUseCase = getSubjectUseCase,
                        observeGradesUseCase = observeGradesUseCase,
                        unenrollStudentUseCase = unenrollStudentUseCase,
                    )
                }
            }
        }
    }

    private val _state = MutableStateFlow(StudentSubjectProfileScreenState())

    val state: StateFlow<StudentSubjectProfileScreenState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val student = getStudentUseCase(studentId)
            _state.update { it.copy(student = student) }
        }
        viewModelScope.launch {
            val subject = getSubjectUseCase(subjectId)
            _state.update { it.copy(subject = subject) }
        }
        viewModelScope.launch {
            val grades = observeGradesUseCase(studentId, subjectId)

            grades.collect { grades ->
                _state.update {
                    it.copy(grades = grades)
                }
            }
        }
    }

    fun unenrollStudent() {
        viewModelScope.launch {
            unenrollStudentUseCase.invoke(studentId, subjectId)
            onStudentUnenroll()
        }
    }
}
