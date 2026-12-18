package com.example.assistant.presentation.features.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.assistant.domain.usecase.GetStudentListUseCase
import com.example.assistant.domain.usecase.GetSubjectListUseCase
import com.example.assistant.getContainer
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainScreenViewModel(
    private val getStudentListUseCase: GetStudentListUseCase,
    private val getSubjectListUseCase: GetSubjectListUseCase,
) : ViewModel() {

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                with(getContainer()) {
                    MainScreenViewModel(getStudentListUseCase, getSubjectListUseCase)
                }
            }
        }
    }

    private val _state = MutableStateFlow(MainScreenState())

    val state: StateFlow<MainScreenState> = _state.asStateFlow()

    fun navigateTo(destination: MainScreenDestination) {
        _state.value = _state.value.copy(tab = destination)
    }

    init {
        observeStudentList()
        observeSubjectList()
    }

    private var observeStudentListJob: Job? = null
    private var observeSubjectListJob: Job? = null

    fun observeStudentList() {
        observeStudentListJob?.cancel()

        observeStudentListJob = viewModelScope.launch {
            getStudentListUseCase().collect { students ->
                _state.update {
                    it.copy(students = students)
                }
            }
        }
    }

    fun observeSubjectList() {
        observeSubjectListJob?.cancel()

        observeSubjectListJob = viewModelScope.launch {
            getSubjectListUseCase().collect { subjects ->
                _state.update {
                    it.copy(subjects = subjects)
                }
            }
        }
    }
}
