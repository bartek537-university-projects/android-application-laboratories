package com.example.assistant.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.usecase.DeleteStudentUseCase
import com.example.assistant.domain.usecase.GetStudentProfileUseCase
import com.example.assistant.getContainer
import com.example.assistant.presentation.design.AppTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StudentProfile(
    val student: Student,
)

/////////////////
/////////////////
/////////////////
/////////////////

@Composable
fun StudentProfileScreen(
    studentId: Student.Id,
    onEditStudentClick: (Student.Id) -> Unit,
    onStudentDelete: () -> Unit,
    onAssignSubjectClick: (Student.Id) -> Unit,
    viewModel: StudentProfileScreenViewModel = viewModel(
        factory = StudentProfileScreenViewModel.create(studentId, onStudentDelete),
    ),
) {
    val state by viewModel.state.collectAsState()

    StudentProfileScreenContent(
        onEditStudentClick = {
            onEditStudentClick(studentId)
        },
        onDeleteStudentClick = {
            viewModel.onDeleteStudent()
        },
        onSubjectAssignClick = {
            onAssignSubjectClick(studentId)
        },
    )
}

@Composable
private fun StudentProfileScreenContent(
    onEditStudentClick: () -> Unit,
    onDeleteStudentClick: () -> Unit,
    onSubjectAssignClick: () -> Unit,
) {
    Scaffold(
        topBar = {

        },
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            Button(
                onClick = onEditStudentClick,
            ) {
                Text("Edit")
            }
            Button(
                onClick = onDeleteStudentClick,
            ) {
                Text("Delete")
            }
            Button(
                onClick = onSubjectAssignClick,
            ) {
                Text("Assign")
            }
        }
        // Subjects - [Assign]
        // (Subject ...)
        // (Subject ...)
        // (Subject ...)
    }
}

@Preview(showSystemUi = true)
@Composable
private fun StudentProfileScreenContentPreview() {
    AppTheme {
        StudentProfileScreenContent(
            onEditStudentClick = {},
            onDeleteStudentClick = {},
            onSubjectAssignClick = {},
        )
    }
}

data class StudentProfileScreenState(
    val profile: StudentProfile? = null,
)

class StudentProfileScreenViewModel(
    private val studentId: Student.Id,
    private val onStudentDelete: () -> Unit,
    private val getStudentProfileUseCase: GetStudentProfileUseCase,
    private val deleteStudentUseCase: DeleteStudentUseCase,
) : ViewModel() {

    companion object {
        fun create(studentId: Student.Id, onStudentDelete: () -> Unit) = viewModelFactory {
            initializer {
                with(getContainer()) {
                    StudentProfileScreenViewModel(
                        studentId, onStudentDelete,
                        getStudentProfileUseCase, deleteStudentUseCase,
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
            val profile = getStudentProfileUseCase(studentId)

            _state.update {
                it.copy(profile = profile)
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
