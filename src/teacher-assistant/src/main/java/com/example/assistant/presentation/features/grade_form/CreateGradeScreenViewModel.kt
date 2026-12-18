package com.example.assistant.presentation.features.grade_form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.usecase.CreateGradeUseCase
import com.example.assistant.getContainer
import kotlinx.coroutines.launch

class CreateGradeScreenViewModel(
    private val subjectId: Subject.Id,
    private val studentId: Student.Id,
    private val onGradeSave: () -> Unit,
    private val createGradeUseCase: CreateGradeUseCase,
) : ViewModel() {

    companion object {
        fun create(
            studentId: Student.Id,
            subjectId: Subject.Id,
            onGradeSave: () -> Unit,
        ) = viewModelFactory {
            initializer {
                with(getContainer()) {
                    CreateGradeScreenViewModel(
                        subjectId = subjectId,
                        studentId = studentId,
                        onGradeSave = onGradeSave,
                        createGradeUseCase = createGradeUseCase,
                    )
                }
            }
        }
    }

    val form = GradeFormState()

    fun save() {
        val value = form.gradeValue
        val comment = form.comment

        viewModelScope.launch {
            createGradeUseCase(
                studentId = studentId,
                subjectId = subjectId,
                value = value,
                comment = comment,
            )

            onGradeSave()
        }
    }
}
