package com.example.assistant.presentation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.assistant.R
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
        topBar = {
            MainScreenTopBar()
        },
        floatingActionButton = {
            MainScreenAddUserFloatingActionButton(
                onClick = onCreateStudentClick,
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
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

@Composable
private fun MainScreenTopBar() {
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.main_student_list_title),
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    )
}

@Composable
private fun MainScreenAddUserFloatingActionButton(
    onClick: () -> Unit,
) {
    FloatingActionButton(
        onClick = onClick,
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.ic_add_24),
            contentDescription = stringResource(R.string.main_add_student),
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
