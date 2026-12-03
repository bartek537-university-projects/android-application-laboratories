@file:Suppress("MoveVariableDeclarationIntoWhen")

package com.example.assistant

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.assistant.UiText.Resource
import com.example.assistant.ui.theme.StudentAssistantTheme
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

sealed interface NameError {
    data class InvalidLength(val minimum: Int, val maximum: Int) : NameError
    data object InvalidCharacters : NameError
}

sealed interface AlbumError {
    data object InvalidFormat : AlbumError
}

sealed interface ValidationResult<out E> {
    data object Valid : ValidationResult<Nothing>
    data class Invalid<out E>(val error: E) : ValidationResult<E>
}

interface Validator<out E> {
    fun validate(text: String): ValidationResult<E>
}

class NameValidator : Validator<NameError> {
    companion object {
        private const val FIRST_NAME_MIN_LENGTH = 2
        private const val FIRST_NAME_MAX_LENGTH = 24

        private val regex = Regex("^[\\p{L}\\p{M}'`\\- ]+$")
    }


    override fun validate(text: String): ValidationResult<NameError> {
        val trimmed = text.trim()

        return when {
            trimmed.length !in FIRST_NAME_MIN_LENGTH..FIRST_NAME_MAX_LENGTH -> ValidationResult.Invalid(
                error = NameError.InvalidLength(FIRST_NAME_MIN_LENGTH, FIRST_NAME_MAX_LENGTH),
            )
            !regex.matches(text) -> ValidationResult.Invalid(
                error = NameError.InvalidCharacters,
            )
            else -> ValidationResult.Valid
        }
    }
}

class AlbumValidator : Validator<AlbumError> {
    companion object {
        private val regex = Regex("^[A-Za-z]{2}[0-9]+$")
    }

    override fun validate(text: String): ValidationResult<AlbumError> {
        val trimmed = text.trim()

        return when {
            !trimmed.matches(regex) -> ValidationResult.Invalid(
                error = AlbumError.InvalidFormat,
            )
            else -> ValidationResult.Valid
        }
    }
}

sealed interface UiText {
    data class Dynamic(
        val value: String,
    ) : UiText

    class Resource(
        @StringRes val id: Int, vararg val arguments: Any
    ) : UiText

    @Composable
    fun asString(): String = when (this) {
        is Dynamic -> value
        is Resource -> stringResource(id, arguments)
    }

    fun asString(context: Context): String = when (this) {
        is Dynamic -> value
        is Resource -> context.getString(id, arguments)
    }
}

data class TextFieldState(
    val text: String = "",
    val error: UiText? = null,
) {
    val valid: Boolean
        get() = error != null
}

data class EditStudentUiState(
    val firstName: TextFieldState = TextFieldState(),
    val lastName: TextFieldState = TextFieldState(),
    val albumNumber: TextFieldState = TextFieldState(),
)

sealed interface EditStudentUiEffect {
    data object Saved : EditStudentUiEffect // TODO:
    data object Dismissed : EditStudentUiEffect
}

sealed interface EditStudentAction {
    data object SaveClicked : EditStudentAction
    data object DismissClicked : EditStudentAction
    data class FirstNameChanged(val value: String) : EditStudentAction
    data class LastNameChanged(val value: String) : EditStudentAction
    data class AlbumNumberChanged(val value: String) : EditStudentAction
}

class EditStudentViewModel(
    private val nameValidator: NameValidator = NameValidator(),
    private val albumValidator: AlbumValidator = AlbumValidator(),
) : ViewModel() {

    private val _state = MutableStateFlow(EditStudentUiState())
    private val _effects = Channel<EditStudentUiEffect>()

    val state = _state.asStateFlow()
    val effects = _effects.receiveAsFlow()

    fun handle(action: EditStudentAction) = when (action) {
        EditStudentAction.SaveClicked -> handleSaveClicked()
        EditStudentAction.DismissClicked -> handleDismissClicked()
        is EditStudentAction.FirstNameChanged -> ::handleFirstNameChanged
        is EditStudentAction.LastNameChanged -> ::handleLastNameChanged
        is EditStudentAction.AlbumNumberChanged -> ::handleAlbumNumberChanged
    }

    private fun handleSaveClicked() {
        if (!validateAllFields()) {
            return
        }
        // TODO:
        _effects.trySend(EditStudentUiEffect.Saved)
    }

    private fun handleDismissClicked() {
        // TODO:
        _effects.trySend(EditStudentUiEffect.Dismissed)
    }

    private fun handleFirstNameChanged(action: EditStudentAction.FirstNameChanged) = _state.update {
        it.copy(
            firstName = TextFieldState(
                text = action.value,
                error = validateName(action.value),
            )
        )
    }

    private fun handleLastNameChanged(action: EditStudentAction.LastNameChanged) = _state.update {
        it.copy(
            lastName = TextFieldState(
                text = action.value,
                error = validateName(action.value),
            )
        )
    }

    private fun handleAlbumNumberChanged(action: EditStudentAction.AlbumNumberChanged) =
        _state.update {
            it.copy(
                albumNumber = TextFieldState(
                    text = action.value,
                    error = validateAlbumNumber(action.value),
                )
            )
        }

    /**
     * @return `true`, gdy formularz nie zawiera błędów.
     */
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
                error = validateName(currentState.albumNumber.text),
            ),
        )

        _state.value = validatedState

        val hasError = listOf(
            validatedState.firstName, validatedState.lastName, validatedState.albumNumber
        ).any {
            !it.valid
        }

        return !hasError
    }

    private fun validateName(text: String): UiText? {
        val result = nameValidator.validate(text)

        if (result !is ValidationResult.Invalid) {
            return null
        }

        val error = result.error

        return when (error) {
            is NameError.InvalidCharacters -> Resource(
                R.string.error_invalid_name_characters,
            )
            is NameError.InvalidLength -> Resource(
                R.string.error_invalid_name_length, error.minimum, error.maximum,
            )
        }
    }

    private fun validateAlbumNumber(text: String): UiText? {
        val result = albumValidator.validate(text)

        if (result !is ValidationResult.Invalid) {
            return null
        }

        val error = result.error

        return when (error) {
            AlbumError.InvalidFormat -> Resource(
                R.string.error_invalid_album_format
            )
        }
    }
}

@Composable
fun EditStudentDialog(
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    viewModel: EditStudentViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(viewModel.effects) {
        viewModel.effects.collect { effect ->

        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
        ),
    ) {
        EditStudentContent(
            state = state,
            onAction = viewModel::handle,
        )
    }
}

@Preview(showSystemUi = true)
@Composable
private fun EditStudentDialogPreview() {
    StudentAssistantTheme {
        EditStudentDialog(
            onSave = {},
            onDismiss = {},
        )
    }
}

@Composable
private fun EditStudentContent(
    state: EditStudentUiState,
    onAction: (EditStudentAction) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
    ) {
        Scaffold(
            topBar = {
                EditStudentTopBar(
                    onSave = { onAction(EditStudentAction.SaveClicked) },
                    onDismiss = { onAction(EditStudentAction.DismissClicked) },
                )
            },
        ) { padding ->
            EditStudentForm(
                state = state, onAction = onAction, modifier = Modifier.padding(padding)
            )
        }
    }
}

@Composable
private fun EditStudentTopBar(
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    TopAppBar(
        title = {
            Text(stringResource(R.string.edit_student_form_title))
        },
        navigationIcon = {
            IconButton(
                onClick = onDismiss,
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_close_outline_24),
                    contentDescription = stringResource(R.string.action_dismiss),
                )
            }
        },
        actions = {
            Button(
                onClick = onSave, modifier = Modifier.padding(end = 12.dp)
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
    )
}

@Preview
@Composable
private fun EditStudentTopBarPreview() {
    StudentAssistantTheme {
        EditStudentTopBar(
            onSave = {},
            onDismiss = {},
        )
    }
}

@Composable
private fun EditStudentForm(
    state: EditStudentUiState,
    onAction: (EditStudentAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        EditStudentTextField(
            state = state.firstName,
            onValueChange = {
                onAction(EditStudentAction.FirstNameChanged(it))
            },
            label = stringResource(R.string.student_first_name_label),
            placeholder = stringResource(R.string.student_first_name_placeholder),
        )
        EditStudentTextField(
            state = state.lastName,
            onValueChange = {
                onAction(EditStudentAction.LastNameChanged(it))
            },
            label = stringResource(R.string.student_last_name_label),
            placeholder = stringResource(R.string.student_last_name_placeholder),
        )
        EditStudentTextField(
            state = state.albumNumber,
            onValueChange = {
                onAction(EditStudentAction.AlbumNumberChanged(it))
            },
            label = stringResource(R.string.student_album_number_label),
            placeholder = stringResource(R.string.student_album_number_placeholder),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EditStudentFormPreview() {
    StudentAssistantTheme {
        EditStudentForm(
            state = EditStudentUiState(
                firstName = TextFieldState(
                    text = "Toby",
                ),
                lastName = TextFieldState(
                    text = "Smith!",
                    error = UiText.Dynamic(
                        value = stringResource(R.string.error_invalid_name_characters),
                    ),
                ),
            ),
            onAction = {},
        )
    }
}

@Composable
private fun EditStudentTextField(
    state: TextFieldState,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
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
        isError = state.error != null,
        modifier = Modifier.fillMaxWidth(),
    )
}
