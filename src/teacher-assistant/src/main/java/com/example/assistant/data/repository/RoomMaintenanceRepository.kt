package com.example.assistant.data.repository

import com.example.assistant.data.source.dao.MaintenanceDao
import com.example.assistant.domain.repository.MaintenanceRepository

class RoomMaintenanceRepository(
    val maintenanceDao: MaintenanceDao,
) : MaintenanceRepository {

    override suspend fun reset() {
        maintenanceDao.reset()
    }
}
