package com.example.assistant.presentation.features.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.assistant.BuildConfig
import com.example.assistant.domain.usecase.ResetDatabaseUseCase
import com.example.assistant.getContainer
import kotlinx.coroutines.launch

class SettingsScreenViewModel(
    private val resetDatabaseUseCase: ResetDatabaseUseCase,
) : ViewModel() {

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                with(getContainer()) {
                    SettingsScreenViewModel(
                        resetDatabaseUseCase = resetDatabaseUseCase,
                    )
                }
            }
        }
    }

    val version: String = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"

    fun reset() {
        viewModelScope.launch {
            resetDatabaseUseCase()
        }
    }
}
