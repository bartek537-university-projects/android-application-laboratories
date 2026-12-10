package com.example.assistant.presentation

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
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.usecase.GetStudentListUseCase
import com.example.assistant.getContainer
import com.example.assistant.presentation.design.AppTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Composable
fun MainScreen(
    onStudentClick: (Student.Id) -> Unit,
    onCreateStudentClick: () -> Unit,
    viewModel: MainScreenViewModel = viewModel(factory = MainScreenViewModel.Factory),
) {
    val state by viewModel.state.collectAsState()

    MainScreenContent(
        students = state.students,
        onStudentClick = { onStudentClick(it.id) },
        onCreateStudentClick = onCreateStudentClick,
    )
}

@Composable
private fun MainScreenContent(
    students: List<Student>,
    onStudentClick: (Student) -> Unit,
    onCreateStudentClick: () -> Unit,
) {
    Scaffold(
        floatingActionButton = {
            Button(
                onClick = onCreateStudentClick,
            ) {
                Text("Create")
            }
        },
    ) { padding ->
        StudentListPage(
            students = students,
            onStudentClick = onStudentClick,
            modifier = Modifier.padding(padding),
        )
    }
}

@Preview
@Composable
private fun MainScreenContentPreview() {
    AppTheme {
        MainScreenContent(
            students = listOf(
                Student(id = Student.Id()),
            ),
            onStudentClick = {},
            onCreateStudentClick = {},
        )
    }
}

data class MainScreenState(
    val students: List<Student> = emptyList(),
)

class MainScreenViewModel(
    private val getStudentListUseCase: GetStudentListUseCase,
) : ViewModel() {

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                with(getContainer()) {
                    MainScreenViewModel(getStudentListUseCase)
                }
            }
        }
    }

    private val _state = MutableStateFlow(MainScreenState())

    val state: StateFlow<MainScreenState> = _state.asStateFlow()

    init {
        observeStudentList()
    }

    private var observeStudentListJob: Job? = null

    fun observeStudentList() {
        observeStudentListJob?.cancel()

        observeStudentListJob = viewModelScope.launch {
            getStudentListUseCase().collect { students ->
                _state.update {
                    it.copy(students = students)
                }
            }
        }
    }
}
