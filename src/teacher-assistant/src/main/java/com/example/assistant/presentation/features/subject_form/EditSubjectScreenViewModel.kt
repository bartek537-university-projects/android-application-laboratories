@file:OptIn(SavedStateHandleSaveableApi::class)

package com.example.assistant.presentation.features.subject_form

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.TimePickerState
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
import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.model.Validator
import com.example.assistant.domain.usecase.GetSubjectUseCase
import com.example.assistant.domain.usecase.UpdateSubjectUseCase
import com.example.assistant.domain.validators.NameValidator
import com.example.assistant.getContainer
import com.example.assistant.presentation.shared.UiText
import com.example.assistant.presentation.shared.components.DayOfWeekFormField
import com.example.assistant.presentation.shared.components.TextFormField
import com.example.assistant.presentation.shared.components.TimeFormField
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalTime

class EditSubjectScreenViewModel(
    private val subjectId: Subject.Id,
    private val onDismiss: () -> Unit,
    private val onSubjectUpdate: (Subject) -> Unit,
    private val getSubjectUseCase: GetSubjectUseCase,
    private val updateSubjectUseCase: UpdateSubjectUseCase,
    private val savedStateHandle: SavedStateHandle,
    private val nameValidator: NameValidator = NameValidator(),
) : ViewModel() {

    companion object {
        fun create(
            subjectId: Subject.Id,
            onDismiss: () -> Unit,
            onSubjectUpdate: (Subject) -> Unit,
        ) = viewModelFactory {
            initializer {
                with(getContainer()) {
                    EditSubjectScreenViewModel(
                        subjectId = subjectId,
                        onDismiss = onDismiss,
                        onSubjectUpdate = onSubjectUpdate,
                        getSubjectUseCase = getSubjectUseCase,
                        updateSubjectUseCase = updateSubjectUseCase,
                        savedStateHandle = createSavedStateHandle(),
                    )
                }
            }
        }

        private const val KEY_SUBJECT_NAME = "_subject_name"
//        private const val KEY_WEEKDAY = "_weekday"
//        private const val KEY_START_TIME = "_start_time"
//        private const val KEY_END_TIME = "_end_time"
    }

    private val _subject = MutableStateFlow<Subject?>(null)

    val subject: StateFlow<Subject?>
        get() = _subject.asStateFlow()

    var subjectNameField = TextFormField(
        state = savedTextFieldState(key = KEY_SUBJECT_NAME),
        validator = ::validateSubjectName,
    )

    var weekdayField = DayOfWeekFormField(
        initial = DayOfWeek.MONDAY,
        validator = { null },
    )

    var startTimeField = TimeFormField(
        state = TimePickerState(0, 0, is24Hour = true),
        validator = ::validateStartTime,
    )

    var endTimeField = TimeFormField(
        state = TimePickerState(0, 0, is24Hour = true),
        validator = ::validateEndTime,
    )

    private val fields = arrayOf(subjectNameField, startTimeField, endTimeField)

    val isValid by derivedStateOf {
        fields.all { it.isValid }
    }

    init {
        viewModelScope.launch {
            val subject = getSubjectUseCase(subjectId)

            if (subject == null) {
                onDismiss()
            } else {
                _subject.value = subject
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
            val subject = updateSubjectUseCase(
                id = subjectId,
                name = subjectNameField.value,
                weekday = weekdayField.value,
                startTime = startTimeField.value,
                endTime = endTimeField.value,
            )

            if (subject == null) {
                onDismiss
            } else {
                onSubjectUpdate(subject)
            }
        }
    }

    private fun setTextFieldContentsFromState() {
        val subject = _subject.value ?: return

        subjectNameField.value = subject.name.value
        weekdayField.value = subject.day
        startTimeField.value = subject.startTime
        endTimeField.value = subject.endTime
    }

    @Suppress("SameParameterValue")
    private fun savedTextFieldState(key: String): TextFieldState {
        return savedStateHandle.saveable(key, saver = TextFieldState.Saver) {
            TextFieldState()
        }
    }

    private fun validateSubjectName(value: String): UiText? {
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

    private fun validateStartTime(value: LocalTime): UiText? {
        if (value.isAfter(endTimeField.value)) {
            return UiText.Resource(R.string.error_start_time_after_end_time)
        }
        return null
    }

    private fun validateEndTime(value: LocalTime): UiText? {
        if (value.isBefore(startTimeField.value)) {
            return UiText.Resource(R.string.error_end_time_before_start_time)
        }
        return null
    }
}
