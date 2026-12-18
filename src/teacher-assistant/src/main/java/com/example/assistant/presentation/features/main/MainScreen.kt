package com.example.assistant.presentation.features.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.assistant.R
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.Subject
import com.example.assistant.presentation.design.AppTheme
import com.example.assistant.presentation.shared.createMockStudent
import com.example.assistant.presentation.shared.createMockSubject

@Composable
fun MainScreen(
    onSettingsClick: () -> Unit,
    onStudentClick: (Student.Id) -> Unit,
    onSubjectClick: (Subject.Id) -> Unit,
    onAddStudentClick: () -> Unit,
    onAddSubjectClick: () -> Unit,
    viewModel: MainScreenViewModel = viewModel(factory = MainScreenViewModel.Factory),
) {
    val state by viewModel.state.collectAsState()

    MainScreenContent(
        students = state.students,
        subjects = state.subjects,
        tab = state.tab,
        onSettingsClick = onSettingsClick,
        onNavigate = viewModel::navigateTo,
        onAddStudentClick = onAddStudentClick,
        onAddSubjectClick = onAddSubjectClick,
        onStudentClick = {
            onStudentClick(it.id)
        },
        onSubjectClick = {
            onSubjectClick(it.id)
        },
    )
}

@Composable
private fun MainScreenContent(
    students: List<Student>,
    subjects: List<Subject>,
    tab: MainScreenDestination,
    onSettingsClick: () -> Unit,
    onNavigate: (MainScreenDestination) -> Unit,
    onAddStudentClick: () -> Unit,
    onAddSubjectClick: () -> Unit,
    onStudentClick: (Student) -> Unit,
    onSubjectClick: (Subject) -> Unit,
) {
    Scaffold(
        topBar = {
            when (tab) {
                MainScreenDestination.STUDENT_LIST -> MainScreenStudentsTopBar(onSettingsClick = onSettingsClick)
                MainScreenDestination.SUBJECT_LIST -> MainScreenSubjectsTopBar(onSettingsClick = onSettingsClick)
            }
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

            MainScreenDestination.SUBJECT_LIST -> SubjectListPage(
                subjects = subjects,
                onSubjectClick = onSubjectClick,
                modifier = Modifier.padding(padding),
            )
        }
    }
}

@Preview
@Composable
private fun MainScreenContentPreview() {
    AppTheme {
        MainScreenContent(
            students = listOf(
                createMockStudent(),
            ),
            subjects = listOf(
                createMockSubject(),
            ),
            tab = MainScreenDestination.SUBJECT_LIST,
            onSettingsClick = {},
            onNavigate = {},
            onAddStudentClick = {},
            onAddSubjectClick = {},
            onStudentClick = {},
            onSubjectClick = {},
        )
    }
}

@Composable
private fun MainScreenStudentsTopBar(
    onSettingsClick: () -> Unit,
) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.main_student_list_title),
            )
        },
        actions = {
            MainScreenDropDownMenu(
                onOpenSettingsClick = onSettingsClick,
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    )
}

@Composable
private fun MainScreenSubjectsTopBar(
    onSettingsClick: () -> Unit,
) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.main_subject_list_title),
            )
        },
        actions = {
            MainScreenDropDownMenu(
                onOpenSettingsClick = onSettingsClick,
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    )
}

@Composable
private fun MainScreenDropDownMenu(
    onOpenSettingsClick: () -> Unit,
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
                contentDescription = stringResource(R.string.main_menu_options),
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
                            imageVector = ImageVector.vectorResource(R.drawable.ic_settings_24),
                            contentDescription = null,
                        )
                    },
                    text = {
                        Text(
                            text = stringResource(R.string.main_open_settings),
                        )
                    },
                    onClick = onOpenSettingsClick,
                )
            }
        }
    }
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
