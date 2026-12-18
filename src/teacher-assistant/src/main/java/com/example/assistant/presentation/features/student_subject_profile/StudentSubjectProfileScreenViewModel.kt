package com.example.assistant.presentation.features.student_subject_profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.usecase.GetStudentUseCase
import com.example.assistant.domain.usecase.GetSubjectUseCase
import com.example.assistant.domain.usecase.ObserveGradesUseCase
import com.example.assistant.domain.usecase.UnenrollStudentUseCase
import com.example.assistant.getContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class StudentSubjectProfileScreenViewModel(
    private val studentId: Student.Id,
    private val subjectId: Subject.Id,
    private val onStudentUnenroll: () -> Unit,
    private val getStudentUseCase: GetStudentUseCase,
    private val getSubjectUseCase: GetSubjectUseCase,
    private val observeGradesUseCase: ObserveGradesUseCase,
    private val unenrollStudentUseCase: UnenrollStudentUseCase,
) : ViewModel() {

    companion object {
        fun create(
            studentId: Student.Id,
            subjectId: Subject.Id,
            onStudentUnenroll: () -> Unit,
        ) = viewModelFactory {
            initializer {
                with(getContainer()) {
                    StudentSubjectProfileScreenViewModel(
                        studentId = studentId,
                        subjectId = subjectId,
                        onStudentUnenroll = onStudentUnenroll,
                        getStudentUseCase = getStudentUseCase,
                        getSubjectUseCase = getSubjectUseCase,
                        observeGradesUseCase = observeGradesUseCase,
                        unenrollStudentUseCase = unenrollStudentUseCase,
                    )
                }
            }
        }
    }

    private val _state = MutableStateFlow(StudentSubjectProfileScreenState())

    val state: StateFlow<StudentSubjectProfileScreenState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val student = getStudentUseCase(studentId)
            _state.update { it.copy(student = student) }
        }
        viewModelScope.launch {
            val subject = getSubjectUseCase(subjectId)
            _state.update { it.copy(subject = subject) }
        }
        viewModelScope.launch {
            val grades = observeGradesUseCase(studentId, subjectId)

            grades.collect { grades ->
                _state.update {
                    it.copy(grades = grades)
                }
            }
        }
    }

    fun unenrollStudent() {
        viewModelScope.launch {
            unenrollStudentUseCase.invoke(studentId, subjectId)
            onStudentUnenroll()
        }
    }
}
