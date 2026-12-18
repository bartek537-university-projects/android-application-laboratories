package com.example.assistant.domain.repository

interface MaintenanceRepository {
    suspend fun reset()
}
