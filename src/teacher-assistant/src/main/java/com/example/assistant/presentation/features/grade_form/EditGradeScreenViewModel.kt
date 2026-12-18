package com.example.assistant.presentation.features.grade_form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.assistant.domain.model.Grade
import com.example.assistant.domain.usecase.DeleteGradeUseCase
import com.example.assistant.domain.usecase.DeleteStudentUseCase
import com.example.assistant.domain.usecase.GetGradeUseCase
import com.example.assistant.domain.usecase.UpdateGradeUseCase
import com.example.assistant.getContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class EditGradeScreenViewModel(
    private val gradeId: Grade.Id,
    private val onDismiss: () -> Unit,
    private val onGradeUpdate: () -> Unit,
    private val getGradeUseCase: GetGradeUseCase,
    private val updateGradeUseCase: UpdateGradeUseCase,
    private val deleteGradeUseCase: DeleteGradeUseCase,
) : ViewModel() {

    companion object {
        fun create(
            gradeId: Grade.Id,
            onDismiss: () -> Unit,
            onGradeUpdate: () -> Unit,
        ) = viewModelFactory {
            initializer {
                with(getContainer()) {
                    EditGradeScreenViewModel(
                        gradeId = gradeId,
                        onDismiss = onDismiss,
                        onGradeUpdate = onGradeUpdate,
                        getGradeUseCase = getGradeUseCase,
                        updateGradeUseCase = updateGradeUseCase,
                        deleteGradeUseCase = deleteGradeUseCase,
                    )
                }
            }
        }
    }

    private val _grade = MutableStateFlow<Grade?>(null)

    val grade: StateFlow<Grade?> = _grade.asStateFlow()

    val form = GradeFormState()

    init {
        viewModelScope.launch {
            val grade = getGradeUseCase(gradeId)

            if (grade == null) {
                onDismiss()
            } else {
                form.setFrom(grade)
                _grade.value = grade
            }
        }
    }

    fun update() {
        if (_grade.value == null) {
            return
        }
        if (!form.isValid) {
            return
        }

        val value = form.gradeValue
        val comment = form.comment

        viewModelScope.launch {
            val grade = updateGradeUseCase(
                id = gradeId,
                value = value,
                comment = comment,
            )

            if (grade == null) {
                onDismiss()
            } else {
                onGradeUpdate()
            }
        }
    }

    fun delete() {
        viewModelScope.launch {
            deleteGradeUseCase(gradeId)
            onDismiss()
        }
    }
}
