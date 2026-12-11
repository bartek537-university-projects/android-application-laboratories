package com.example.assistant.data.repository

import com.example.assistant.data.source.dao.GradeDao
import com.example.assistant.domain.repository.GradeRepository

class RoomGradeRepository(
    val gradeDao: GradeDao,
) : GradeRepository
