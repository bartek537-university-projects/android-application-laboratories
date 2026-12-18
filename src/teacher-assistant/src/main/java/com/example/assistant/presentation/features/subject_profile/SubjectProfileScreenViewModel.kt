package com.example.assistant.presentation.features.subject_profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.assistant.domain.model.Subject
import com.example.assistant.domain.usecase.DeleteSubjectUseCase
import com.example.assistant.domain.usecase.ObserveStudentsWithGradesUseCase
import com.example.assistant.domain.usecase.ObserveSubjectUseCase
import com.example.assistant.getContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SubjectProfileScreenViewModel(
    private val subjectId: Subject.Id,
    private val onSubjectDelete: () -> Unit,
    private val observeSubjectUseCase: ObserveSubjectUseCase,
    private val observeStudentsWithGradesUseCase: ObserveStudentsWithGradesUseCase,
    private val deleteSubjectUseCase: DeleteSubjectUseCase,
) : ViewModel() {

    companion object {
        fun create(subjectId: Subject.Id, onSubjectDelete: () -> Unit) = viewModelFactory {
            initializer {
                with(getContainer()) {
                    SubjectProfileScreenViewModel(
                        subjectId, onSubjectDelete,
                        observeSubjectUseCase,
                        observeStudentsWithGradesUseCase,
                        deleteSubjectUseCase,
                    )
                }
            }
        }
    }

    private val _state = MutableStateFlow(SubjectProfileScreenState())

    val state: StateFlow<SubjectProfileScreenState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val subject = observeSubjectUseCase(subjectId)

            subject.collect {
                _state.update { state ->
                    state.copy(subject = it)
                }
            }
        }
        viewModelScope.launch {
            val studentsWithGrades = observeStudentsWithGradesUseCase(subjectId)

            studentsWithGrades.collect {
                _state.update { state ->
                    state.copy(studentsWithGrades = it)
                }
            }
        }
    }

    fun onDeleteSubject() {
        viewModelScope.launch {
            deleteSubjectUseCase(subjectId)
            onSubjectDelete.invoke()
        }
    }
}
