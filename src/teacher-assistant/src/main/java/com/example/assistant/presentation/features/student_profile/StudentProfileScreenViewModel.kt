package com.example.assistant.presentation.features.student_profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.usecase.DeleteStudentUseCase
import com.example.assistant.domain.usecase.ObserveStudentUseCase
import com.example.assistant.domain.usecase.ObserveSubjectsWithGradesUseCase
import com.example.assistant.getContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StudentProfileScreenViewModel(
    private val studentId: Student.Id,
    private val onStudentDelete: () -> Unit,
    private val observeStudentUseCase: ObserveStudentUseCase,
    private val observeSubjectsWithGradesUseCase: ObserveSubjectsWithGradesUseCase,
    private val deleteStudentUseCase: DeleteStudentUseCase,
) : ViewModel() {

    companion object {
        fun create(studentId: Student.Id, onStudentDelete: () -> Unit) = viewModelFactory {
            initializer {
                with(getContainer()) {
                    StudentProfileScreenViewModel(
                        studentId, onStudentDelete,
                        observeStudentUseCase,
                        observeSubjectsWithGradesUseCase,
                        deleteStudentUseCase,
                    )
                }
            }
        }
    }

    private val _state = MutableStateFlow(StudentProfileScreenState())

    val state: StateFlow<StudentProfileScreenState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val student = observeStudentUseCase(studentId)

            student.collect {
                _state.update { state ->
                    state.copy(student = it)
                }
            }
        }
        viewModelScope.launch {
            val subjectsWithGrades = observeSubjectsWithGradesUseCase(studentId)

            subjectsWithGrades.collect {
                _state.update { state ->
                    state.copy(subjects = it)
                }
            }
        }
    }

    fun onDeleteStudent() {
        viewModelScope.launch {
            deleteStudentUseCase(studentId)
            onStudentDelete.invoke()
        }
    }
}
