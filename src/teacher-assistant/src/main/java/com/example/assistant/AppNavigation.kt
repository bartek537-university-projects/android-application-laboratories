package com.example.assistant

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.scene.DialogSceneStrategy
import androidx.navigation3.ui.NavDisplay
import com.example.assistant.presentation.CreateStudentScreen
import com.example.assistant.presentation.MainScreen
import kotlinx.serialization.Serializable

@Serializable
data object Main : NavKey

@Serializable
data object CreateStudentForm : NavKey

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
                    },
                    onCreateStudentClick = {
                        backstack.add(CreateStudentForm)
                    },
                )
            }
            entry<CreateStudentForm>(metadata = DialogSceneStrategy.dialog()) {
                CreateStudentScreen(
                    onStudentSave = { studentId ->
                    },
                )
            }
        },
    )
}
