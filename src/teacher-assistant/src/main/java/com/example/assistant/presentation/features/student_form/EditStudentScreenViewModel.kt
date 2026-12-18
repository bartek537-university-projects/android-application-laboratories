package com.example.assistant.presentation.features.student_form

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.assistant.R
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.Validator
import com.example.assistant.domain.usecase.GetStudentUseCase
import com.example.assistant.domain.usecase.UpdateStudentUseCase
import com.example.assistant.domain.validators.AlbumValidator
import com.example.assistant.domain.validators.NameValidator
import com.example.assistant.getContainer
import com.example.assistant.presentation.shared.UiText
import com.example.assistant.presentation.shared.components.TextFormField
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@OptIn(SavedStateHandleSaveableApi::class)
class EditStudentScreenViewModel(
    private val studentId: Student.Id,
    private val onDismiss: () -> Unit,
    private val onStudentUpdate: (Student) -> Unit,
    private val getStudentUseCase: GetStudentUseCase,
    private val updateStudentUseCase: UpdateStudentUseCase,
    private val savedStateHandle: SavedStateHandle,
    private val nameValidator: NameValidator = NameValidator(),
    private val albumValidator: AlbumValidator = AlbumValidator(),
) : ViewModel() {

    companion object {
        fun create(
            studentId: Student.Id,
            onDismiss: () -> Unit,
            onStudentUpdate: (Student) -> Unit,
        ) = viewModelFactory {
            initializer {
                with(getContainer()) {
                    EditStudentScreenViewModel(
                        studentId = studentId,
                        onDismiss = onDismiss,
                        onStudentUpdate = onStudentUpdate,
                        getStudentUseCase = getStudentUseCase,
                        updateStudentUseCase = updateStudentUseCase,
                        savedStateHandle = createSavedStateHandle(),
                    )
                }
            }
        }

        private const val KEY_FIRST_NAME = "_first_name"
        private const val KEY_LAST_NAME = "_last_name"
        private const val KEY_ALBUM_NUMBER = "_album_number"
    }

    private val _student = MutableStateFlow<Student?>(null)

    val student: StateFlow<Student?>
        get() = _student.asStateFlow()

    val firstName = TextFormField(
        state = savedTextFieldState(key = KEY_FIRST_NAME),
        validator = ::validatePersonName,
    )

    val lastName = TextFormField(
        state = savedTextFieldState(key = KEY_LAST_NAME),
        validator = ::validatePersonName,
    )

    val albumNumber = TextFormField(
        state = savedTextFieldState(key = KEY_ALBUM_NUMBER),
        validator = ::validateAlbumNumber,
    )

    private val fields = arrayOf(firstName, lastName, albumNumber)

    val isValid by derivedStateOf {
        fields.all { it.isValid }
    }

    init {
        viewModelScope.launch {
            val student = getStudentUseCase(studentId)

            if (student == null) {
                onDismiss()
            } else {
                _student.value = student
                setTextFieldContentsFromState()
            }
        }
    }

    fun update() {
        fields.forEach {
            it.validate()
        }
        if (!isValid) {
            return
        }

        viewModelScope.launch {
            val student = updateStudentUseCase(
                id = studentId,
                firstName = firstName.value,
                lastName = lastName.value,
                albumNumber = albumNumber.value,
            )

            if (student == null) {
                onDismiss()
            } else {
                onStudentUpdate(student)
            }
        }
    }

    private fun savedTextFieldState(key: String): TextFieldState {
        return savedStateHandle.saveable(key, saver = TextFieldState.Saver) {
            TextFieldState()
        }
    }

    private fun setTextFieldContentsFromState() {
        val student = _student.value ?: return

        firstName.value = student.firstName.value
        lastName.value = student.lastName.value
        albumNumber.value = student.albumNumber.value
    }

    private fun validatePersonName(value: String): UiText? {
        val result = nameValidator.validate(value)

        if (result !is Validator.Result.Invalid) {
            return null
        }

        return when (val error = result.error) {
            // @formatter:off
            is NameValidator.Error.IllegalCharacters -> UiText.Resource(R.string.error_invalid_name_characters)
            is NameValidator.Error.InvalidLength -> UiText.Resource(R.string.error_invalid_name_length, error.minimum, error.maximum)
            // @formatter:on
        }
    }

    private fun validateAlbumNumber(value: String): UiText? {
        val result = albumValidator.validate(value)

        if (result !is Validator.Result.Invalid) {
            return null
        }

        return when (result.error) {
            is AlbumValidator.Error.InvalidFormat -> UiText.Resource(R.string.error_invalid_album_format)
        }
    }
}
