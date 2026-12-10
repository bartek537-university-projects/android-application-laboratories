package com.example.assistant.data.source.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.example.assistant.data.source.dto.SubjectDto
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {

    @Query("SELECT * FROM subject")
    suspend fun getAll(): List<SubjectDto>

    @Query("SELECT * FROM subject")
    fun observeAll(): Flow<List<SubjectDto>>

    @Upsert
    suspend fun upsert(subject: SubjectDto)
}
