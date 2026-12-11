package com.example.assistant.data.repository

import com.example.assistant.data.source.dao.EnrollmentDao
import com.example.assistant.domain.repository.EnrollmentRepository

class RoomEnrollmentRepository(
    val enrollmentDao: EnrollmentDao,
) : EnrollmentRepository
