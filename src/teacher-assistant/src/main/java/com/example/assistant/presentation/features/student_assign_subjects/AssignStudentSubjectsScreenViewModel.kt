package com.example.assistant.presentation.features.student_assign_subjects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.usecase.EnrollStudentUseCase
import com.example.assistant.domain.usecase.GetStudentEnrollmentsUseCase
import com.example.assistant.domain.usecase.GetStudentUseCase
import com.example.assistant.getContainer
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AssignStudentSubjectsScreenViewModel(
    private val studentId: Student.Id,
    private val onSubjectsAssign: () -> Unit,
    private val getStudentUseCase: GetStudentUseCase,
    private val getStudentEnrollmentsUseCase: GetStudentEnrollmentsUseCase,
    private val enrollStudentUseCase: EnrollStudentUseCase,
) : ViewModel() {

    companion object {
        fun create(studentId: Student.Id, onSubjectsAssign: () -> Unit) = viewModelFactory {
            initializer {
                with(getContainer()) {
                    AssignStudentSubjectsScreenViewModel(
                        studentId = studentId,
                        onSubjectsAssign = onSubjectsAssign,
                        getStudentUseCase = getStudentUseCase,
                        getStudentEnrollmentsUseCase = getStudentEnrollmentsUseCase,
                        enrollStudentUseCase = enrollStudentUseCase,
                    )
                }
            }
        }
    }

    private val _state = MutableStateFlow(AssignStudentSubjectsScreenState())

    val state: StateFlow<AssignStudentSubjectsScreenState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val student = getStudentUseCase(
                studentId = studentId,
            )
            _state.update {
                it.copy(student = student)
            }
        }
        viewModelScope.launch {
            val enrollments = getStudentEnrollmentsUseCase(
                studentId = studentId,
            )
            val subjects = enrollments.map {
                SubjectAssignment(
                    subject = it.subject,
                    isSelected = it.isEnrolled,
                    isEnrolled = it.isEnrolled,
                )
            }
            _state.update {
                it.copy(assignments = subjects)
            }
        }
    }

    fun assignSubject(subjectId: Subject.Id, isAssigned: Boolean) {
        val assignment = _state.value.assignments.firstOrNull {
            it.subject.id == subjectId
        }

        if (assignment == null) {
            return
        }
        if (assignment.isEnrolled) {
            return
        }

        _state.update { state ->
            val assignments = state.assignments.map {
                if (it.subject.id != subjectId) {
                    return@map it
                }
                assignment.copy(
                    isSelected = isAssigned,
                )
            }

            state.copy(
                assignments = assignments,
            )
        }
    }

    fun save() {
        val subjectsToAssign = _state.value.assignments //
            .filter { it.isSelected && !it.isEnrolled }.map { it.subject }

        viewModelScope.launch {
            subjectsToAssign.map { subject ->
                async {
                    enrollStudentUseCase(studentId, subject.id)
                }
            }.awaitAll()

            onSubjectsAssign()
        }
    }
}
