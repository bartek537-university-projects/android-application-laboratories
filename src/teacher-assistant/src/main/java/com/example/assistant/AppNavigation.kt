package com.example.assistant

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.assistant.presentation.MainScreen
import kotlinx.serialization.Serializable

@Serializable
data object Home : NavKey

@Composable
fun AppNavigation() {
    val backstack = rememberNavBackStack(Home)

    NavDisplay(
        backStack = backstack,
        onBack = { backstack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<Home> {
                MainScreen(
                    onStudentClick = {},
                )
            }
        },
    )
}
