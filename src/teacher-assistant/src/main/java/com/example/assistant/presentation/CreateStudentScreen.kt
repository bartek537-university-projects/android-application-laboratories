package com.example.assistant.presentation

import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.usecase.CreateStudentUseCase
import com.example.assistant.getContainer
import com.example.assistant.presentation.design.AppTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@Composable
fun CreateStudentScreen(
    onStudentSave: (Student.Id) -> Unit,
    viewModel: CreateStudentScreenViewModel = viewModel(
        factory = CreateStudentScreenViewModel.create { onStudentSave(it.id) },
    ),
) {
    val state = viewModel.state.collectAsState()

    CreateStudentScreenContent(
        onSaveStudentClick = {
            viewModel.onSaveStudent()
        },
    )
}

@Composable
private fun CreateStudentScreenContent(
    onSaveStudentClick: () -> Unit,
) {
    Scaffold { padding ->
        Text("Edit me :)")
        Button(
            onClick = onSaveStudentClick,
        ) {
            Text("Save")
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun CreateStudentScreenContentPreview() {
    AppTheme {
        CreateStudentScreenContent(
            onSaveStudentClick = {},
        )
    }
}

class CreateStudentScreenState

class CreateStudentScreenViewModel(
    private val onStudentSave: (Student) -> Unit,
    private val createStudentUseCase: CreateStudentUseCase,
) : ViewModel() {

    companion object {
        fun create(onStudentSave: (Student) -> Unit) = viewModelFactory {
            initializer {
                with(getContainer()) {
                    CreateStudentScreenViewModel(
                        onStudentSave, createStudentUseCase,
                    )
                }
            }
        }
    }

    private val _state = MutableStateFlow(CreateStudentScreenState())

    val state: StateFlow<CreateStudentScreenState> = _state.asStateFlow()

    private var saveStudentJob: Job? = null

    fun onSaveStudent() {
        saveStudentJob?.cancel()

        saveStudentJob = viewModelScope.launch {
            val student = createStudentUseCase()
            onStudentSave.invoke(student)
        }
    }
}
