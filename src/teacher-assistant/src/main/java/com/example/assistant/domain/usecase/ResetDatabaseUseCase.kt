package com.example.assistant.domain.usecase

import com.example.assistant.domain.repository.MaintenanceRepository

class ResetDatabaseUseCase(
    private val maintenanceRepository: MaintenanceRepository,
) {

    suspend operator fun invoke() {
        maintenanceRepository.reset()
    }
}
