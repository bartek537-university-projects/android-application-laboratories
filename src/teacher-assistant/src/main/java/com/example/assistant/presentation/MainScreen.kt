package com.example.assistant.presentation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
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
import com.example.assistant.presentation.shared.createSampleStudent
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Composable
fun MainScreen(
    onStudentClick: (Student.Id) -> Unit,
    onAddStudentClick: () -> Unit,
    onAddSubjectClick: () -> Unit,
    viewModel: MainScreenViewModel = viewModel(factory = MainScreenViewModel.Factory),
) {
    val state by viewModel.state.collectAsState()

    MainScreenContent(
        students = state.students,
        tab = state.tab,
        onNavigate = viewModel::navigateTo,
        onAddStudentClick = onAddStudentClick,
        onAddSubjectClick = onAddSubjectClick,
        onStudentClick = {
            onStudentClick(it.id)
        },
    )
}

@Composable
private fun MainScreenContent(
    students: List<Student>,
    tab: MainScreenDestination,
    onNavigate: (MainScreenDestination) -> Unit,
    onAddStudentClick: () -> Unit,
    onAddSubjectClick: () -> Unit,
    onStudentClick: (Student) -> Unit,
) {
    Scaffold(
        topBar = {
            MainScreenTopBar()
        },
        floatingActionButton = {
            when (tab) {
                // @formatter:off
                MainScreenDestination.STUDENT_LIST -> MainScreenAddUserFloatingActionButton(onClick = onAddStudentClick)
                MainScreenDestination.SUBJECT_LIST -> MainScreenAddSubjectFloatingActionButton(onClick = onAddSubjectClick)
                // @formatter:on
            }
        },
        bottomBar = {
            MainScreenBottomBar(
                current = tab,
                onNavigate = onNavigate,
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) { padding ->
        when (tab) {
            MainScreenDestination.STUDENT_LIST -> StudentListPage(
                students = students,
                onStudentClick = onStudentClick,
                modifier = Modifier.padding(padding),
            )
            MainScreenDestination.SUBJECT_LIST -> Text("Nothing yet.")
        }
    }
}

@Preview
@Composable
private fun MainScreenContentPreview() {
    AppTheme {
        MainScreenContent(
            students = listOf(
                createSampleStudent(),
            ),
            tab = MainScreenDestination.STUDENT_LIST,
            onNavigate = {},
            onAddStudentClick = {},
            onAddSubjectClick = {},
            onStudentClick = {},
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

@Composable
private fun MainScreenAddSubjectFloatingActionButton(
    onClick: () -> Unit,
) {
    FloatingActionButton(
        onClick = onClick,
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.ic_add_24),
            contentDescription = stringResource(R.string.main_add_subject),
        )
    }
}

@Composable
private fun MainScreenBottomBar(
    current: MainScreenDestination,
    onNavigate: (MainScreenDestination) -> Unit,
) {
    NavigationBar {
        MainScreenDestination.entries.forEach { destination ->
            val selected = destination == current

            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(destination) },
                icon = {
                    Icon(
                        imageVector = ImageVector.vectorResource(
                            if (selected) {
                                destination.iconActiveRes
                            } else {
                                destination.iconInactiveRes
                            }
                        ),
                        contentDescription = null,
                    )
                },
                label = {
                    Text(
                        text = stringResource(destination.labelStringRes),
                    )
                },
            )
        }
    }
}

enum class MainScreenDestination(
    @DrawableRes val iconActiveRes: Int,
    @DrawableRes val iconInactiveRes: Int,
    @StringRes val labelStringRes: Int,
) {
    STUDENT_LIST(
        iconActiveRes = R.drawable.ic_person_fill_24,
        iconInactiveRes = R.drawable.ic_person_outline_24,
        labelStringRes = R.string.main_students_tab_title,
    ),
    SUBJECT_LIST(
        iconActiveRes = R.drawable.ic_book_fill_24,
        iconInactiveRes = R.drawable.ic_book_outline_24,
        labelStringRes = R.string.main_subjects_tab_title,
    ),
}

data class MainScreenState(
    val tab: MainScreenDestination = MainScreenDestination.STUDENT_LIST,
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

    fun navigateTo(destination: MainScreenDestination) {
        _state.value = _state.value.copy(tab = destination)
    }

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
