package com.example.assistant

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import com.example.assistant.domain.model.Student
import com.example.assistant.presentation.CreateStudentScreen
import com.example.assistant.presentation.MainScreen
import com.example.assistant.presentation.StudentProfileScreen
import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
data object Main : NavKey

@Serializable
data object CreateStudentForm : NavKey

@Serializable
data class StudentProfile(val studentId: Uuid) : NavKey

@Composable
fun AppNavigation() {
    val backstack = rememberNavBackStack(Main)

    NavDisplay(
        backStack = backstack,
        onBack = {
            backstack.removeLastOrNull()
        },
        entryDecorators = listOf(),
        sceneStrategies = listOf(

        ),
        entryProvider = entryProvider {
            entry<Main> {
                MainScreen(
                    onStudentClick = { studentId ->
                        backstack.add(StudentProfile(studentId.value))
                    },
                    onCreateStudentClick = {
                        backstack.add(CreateStudentForm)
                    },
                )
            }
            entry<CreateStudentForm>(metadata = DialogSceneStrategy.dialog()) {
                CreateStudentScreen(
                    onStudentSave = { studentId ->
                        backstack.replace(StudentProfile(studentId.value))
                    },
                    onDismissClick = {
                        backstack.removeAt(backstack.lastIndex)
                    },
                )
            }
            entry<StudentProfile> { key ->
                StudentProfileScreen(
                    studentId = Student.Id(value = key.studentId),
                    onEditStudentClick = { studentId ->
                        // TODO: EditStudentForm + pass student id.
                        backstack.add(CreateStudentForm)
                    },
                    onStudentDelete = {
                        // TODO: .popUpTo(Main)?
                    },
                    onAssignSubjectClick = { studentId ->
                        // TODO: Open assignment dialog.
                    },
                )
            }
        },
    )
}

private fun NavBackStack<NavKey>.replace(replacement: NavKey) {
    removeAt(lastIndex)
    add(replacement)
}
