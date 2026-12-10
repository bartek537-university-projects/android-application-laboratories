package com.example.assistant.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.Validator
import com.example.assistant.domain.usecase.CreateStudentUseCase
import com.example.assistant.domain.validators.AlbumValidator
import com.example.assistant.domain.validators.NameValidator
import com.example.assistant.getContainer
import com.example.assistant.presentation.design.AppTheme
import com.example.assistant.presentation.shared.UiText
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Composable
fun CreateStudentScreen(
    onDismissClick: () -> Unit,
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
        onDismissClick = onDismissClick,
        firstName = state.value.firstName,
        lastName = state.value.lastName,
        albumNumber = state.value.albumNumber,
        onFirstNameChange = viewModel::onFirstnameChanged,
        onLastNameChange = viewModel::onLastNameChanged,
        onAlbumNumberChange = viewModel::onAlbumNumberChanged,
    )
}

@Composable
private fun CreateStudentScreenContent(
    onSaveStudentClick: () -> Unit,
    onDismissClick: () -> Unit,
    firstName: TextFieldState,
    lastName: TextFieldState,
    albumNumber: TextFieldState,
    onFirstNameChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit,
    onAlbumNumberChange: (String) -> Unit,
) {
    Scaffold(
        topBar = {
            CreateStudentTopBar(
                onDismissClick = onDismissClick,
                onSaveClick = onSaveStudentClick,
            )
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) { padding ->
        CreateStudentForm(
            modifier = Modifier.padding(padding),
            firstName = firstName,
            lastName = lastName,
            albumNumber = albumNumber,
            onFirstNameChange = onFirstNameChange,
            onLastNameChange = onLastNameChange,
            onAlbumNumberChange = onAlbumNumberChange,
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun CreateStudentScreenContentPreview() {
    AppTheme {
        CreateStudentScreenContent(
            onSaveStudentClick = {},
            onDismissClick = {},
            firstName = TextFieldState(text = "Toby"),
            lastName = TextFieldState(text = "S", error = UiText.Dynamic("Name is too short.")),
            albumNumber = TextFieldState(),
            onFirstNameChange = { },
            onLastNameChange = { },
            onAlbumNumberChange = { },
        )
    }
}

@Composable
private fun CreateStudentTopBar(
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
                text = stringResource(R.string.create_student_form_title)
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
private fun CreateStudentForm(
    firstName: TextFieldState,
    lastName: TextFieldState,
    albumNumber: TextFieldState,
    onFirstNameChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit,
    onAlbumNumberChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        CreateStudentTextField(
            state = firstName,
            onValueChange = onFirstNameChange,
            label = stringResource(R.string.create_student_first_name_label),
            placeholder = stringResource(R.string.create_student_first_name_placeholder),
            modifier = Modifier.fillMaxWidth()
        )
        CreateStudentTextField(
            state = lastName,
            onValueChange = onLastNameChange,
            label = stringResource(R.string.create_student_last_name_label),
            placeholder = stringResource(R.string.create_student_last_name_placeholder),
            modifier = Modifier.fillMaxWidth()
        )
        CreateStudentTextField(
            state = albumNumber,
            onValueChange = onAlbumNumberChange,
            label = stringResource(R.string.create_student_album_number_label),
            placeholder = stringResource(R.string.create_student_album_number_placeholder),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun CreateStudentTextField(
    state: TextFieldState,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    hint: String? = null,
) {
    val line = state.error?.asString() ?: hint

    OutlinedTextField(
        value = state.text,
        onValueChange = onValueChange,
        label = {
            Text(label)
        },
        placeholder = {
            Text(placeholder)
        },
        supportingText = line?.let { @Composable { Text(it) } },
        isError = state.isError,
        modifier = modifier,
    )
}

data class TextFieldState(
    val text: String = "",
    val error: UiText? = null,
) {
    val isError: Boolean
        get() = error != null
}

data class CreateStudentScreenState(
    val firstName: TextFieldState = TextFieldState(),
    val lastName: TextFieldState = TextFieldState(),
    val albumNumber: TextFieldState = TextFieldState(),
)

class CreateStudentScreenViewModel(
    private val onStudentSave: (Student) -> Unit,
    private val createStudentUseCase: CreateStudentUseCase,
    private val nameValidator: NameValidator = NameValidator(),
    private val albumValidator: AlbumValidator = AlbumValidator(),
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

    fun onSaveStudent() {
        if (!validateAllFields()) {
            return
        }

        viewModelScope.launch {
            val student = with(_state.value) {
                createStudentUseCase(firstName.text, lastName.text, albumNumber.text)
            }
            onStudentSave(student)
        }
    }

    fun onFirstnameChanged(value: String) = _state.update {
        it.copy(
            firstName = TextFieldState(
                text = value,
                error = validateName(value),
            )
        )
    }

    fun onLastNameChanged(value: String) = _state.update {
        it.copy(
            lastName = TextFieldState(
                text = value,
                error = validateName(value),
            )
        )
    }

    fun onAlbumNumberChanged(value: String) = _state.update {
        it.copy(
            albumNumber = TextFieldState(
                text = value,
                error = validateAlbumNumber(value),
            )
        )
    }

    private fun validateAllFields(): Boolean {
        val currentState = _state.value

        val validatedState = currentState.copy(
            firstName = currentState.firstName.copy(
                error = validateName(currentState.firstName.text),
            ),
            lastName = currentState.lastName.copy(
                error = validateName(currentState.lastName.text),
            ),
            albumNumber = currentState.albumNumber.copy(
                error = validateAlbumNumber(currentState.albumNumber.text),
            ),
        )

        _state.value = validatedState

        val hasError = listOf(
            validatedState.firstName,
            validatedState.lastName,
            validatedState.albumNumber,
        ).any { it.isError }

        return !hasError
    }

    private fun validateName(text: String): UiText? {
        val result = nameValidator.validate(text)

        if (result !is Validator.Result.Invalid) {
            return null
        }

        return when (val error = result.error) {
            is NameValidator.Error.IllegalCharacters -> UiText.Resource(
                R.string.error_invalid_name_characters,
            )
            is NameValidator.Error.InvalidLength -> UiText.Resource(
                R.string.error_invalid_name_length, error.minimum, error.maximum,
            )
        }
    }

    private fun validateAlbumNumber(text: String): UiText? {
        val result = albumValidator.validate(text)

        if (result !is Validator.Result.Invalid) {
            return null
        }

        return when (result.error) {
            AlbumValidator.Error.InvalidFormat -> UiText.Resource(
                R.string.error_invalid_album_format
            )
        }
    }
}
