package com.example.assistant.data.source.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Upsert
import com.example.assistant.data.source.dto.EnrollmentDto

@Dao
interface EnrollmentDao {

    @Upsert
    suspend fun upsert(enrollment: EnrollmentDto)

    @Delete
    suspend fun delete(enrollment: EnrollmentDto)
}
