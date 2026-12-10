package com.example.assistant.presentation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.usecase.CreateSubjectUseCase
import com.example.assistant.getContainer
import com.example.assistant.presentation.design.AppTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalTime

@Composable
fun CreateSubjectScreen(
    onDismissClick: () -> Unit,
    onSubjectSave: (Subject.Id) -> Unit,
    viewModel: CreateSubjectScreenViewModel = viewModel(
        factory = CreateSubjectScreenViewModel.create { onSubjectSave(it.id) },
    ),
) {
    val state = viewModel.state.collectAsState()

    CreateSubjectScreenContent(
        onSaveSubjectClick = {
            viewModel.onSaveSubject()
        },
        onDismissClick = onDismissClick,
    )
}

@Composable
private fun CreateSubjectScreenContent(
    onSaveSubjectClick: () -> Unit,
    onDismissClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            CreateSubjectTopBar(
                onDismissClick = onDismissClick,
                onSaveClick = onSaveSubjectClick,
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) { padding ->
        CreateSubjectForm(
            modifier = Modifier.padding(padding),
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun CreateSubjectScreenContentPreview() {
    AppTheme {
        CreateSubjectScreenContent(
            onSaveSubjectClick = {},
            onDismissClick = {},
        )
    }
}

@Composable
private fun CreateSubjectTopBar(
    onDismissClick: () -> Unit,
    onSaveClick: () -> Unit,
) {
    TopAppBar(
        navigationIcon = {
            IconButton(
                onClick = onDismissClick,
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_close_24),
                    contentDescription = stringResource(R.string.back),
                )
            }
        },
        title = {
            Text(
                text = stringResource(R.string.create_subject_form_title)
            )
        },
        actions = {
            Button(
                onClick = onSaveClick,
                modifier = Modifier.padding(end = 12.dp),
            ) {
                Text(
                    text = stringResource(R.string.save),
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    )
}

@Composable
private fun CreateSubjectForm(
    modifier: Modifier = Modifier,
) {

}

class CreateSubjectScreenState

class CreateSubjectScreenViewModel(
    private val onSubjectSave: (Subject) -> Unit,
    private val createSubjectUseCase: CreateSubjectUseCase,
) : ViewModel() {

    companion object {
        fun create(onSubjectSave: (Subject) -> Unit) = viewModelFactory {
            initializer {
                with(getContainer()) {
                    CreateSubjectScreenViewModel(
                        onSubjectSave, createSubjectUseCase,
                    )
                }
            }
        }
    }

    private val _state = MutableStateFlow(CreateSubjectScreenState())

    val state: StateFlow<CreateSubjectScreenState> = _state.asStateFlow()

    fun onSaveSubject() {
        viewModelScope.launch {
            val student = createSubjectUseCase(
                "Test subject",
                DayOfWeek.WEDNESDAY,
                startTime = LocalTime.of(10, 20),
                endTime = LocalTime.of(12, 30)
            )
            onSubjectSave(student)
        }
    }
}
