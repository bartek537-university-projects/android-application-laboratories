package com.example.assistant.presentation.features.subject_assign_students

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.usecase.EnrollStudentUseCase
import com.example.assistant.domain.usecase.GetSubjectEnrollmentsUseCase
import com.example.assistant.domain.usecase.GetSubjectUseCase
import com.example.assistant.getContainer
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AssignSubjectStudentsScreenViewModel(
    private val subjectId: Subject.Id,
    private val onStudentsAssign: () -> Unit,
    private val getSubjectUseCase: GetSubjectUseCase,
    private val getSubjectEnrollmentsUseCase: GetSubjectEnrollmentsUseCase,
    private val enrollStudentUseCase: EnrollStudentUseCase,
) : ViewModel() {

    companion object {
        fun create(subjectId: Subject.Id, onStudentsAssign: () -> Unit) = viewModelFactory {
            initializer {
                with(getContainer()) {
                    AssignSubjectStudentsScreenViewModel(
                        subjectId = subjectId,
                        onStudentsAssign = onStudentsAssign,
                        getSubjectUseCase = getSubjectUseCase,
                        getSubjectEnrollmentsUseCase = getSubjectEnrollmentsUseCase,
                        enrollStudentUseCase = enrollStudentUseCase,
                    )
                }
            }
        }
    }

    private val _state = MutableStateFlow(AssignSubjectStudentsScreenState())

    val state: StateFlow<AssignSubjectStudentsScreenState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val subject = getSubjectUseCase(
                subjectId = subjectId,
            )
            _state.update {
                it.copy(subject = subject)
            }
        }
        viewModelScope.launch {
            val enrollments = getSubjectEnrollmentsUseCase(
                subjectId = subjectId,
            )
            val students = enrollments.map {
                StudentAssignment(
                    student = it.student,
                    isSelected = it.isEnrolled,
                    isEnrolled = it.isEnrolled,
                )
            }
            _state.update {
                it.copy(assignments = students)
            }
        }
    }

    fun assignStudent(studentId: Student.Id, isAssigned: Boolean) {
        val assignment = _state.value.assignments.firstOrNull {
            it.student.id == studentId
        }

        if (assignment == null) {
            return
        }
        if (assignment.isEnrolled) {
            return
        }

        _state.update { state ->
            val assignments = state.assignments.map {
                // Rewrite only the changed student.
                if (it.student.id != studentId) {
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
        val studentsToAssign = _state.value.assignments //
            .filter { it.isSelected && !it.isEnrolled } //
            .map { it.student }

        viewModelScope.launch {
            studentsToAssign.map { student ->
                async {
                    enrollStudentUseCase(student.id, subjectId)
                }
            }.awaitAll()

            onStudentsAssign()
        }
    }
}
