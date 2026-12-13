package com.example.assistant.data.source.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Query
import androidx.room3.Upsert
import com.example.assistant.data.source.dto.SubjectDto
import kotlinx.coroutines.flow.Flow
import kotlin.uuid.Uuid

@Dao
interface SubjectDao {

    @Query("SELECT * FROM subject")
    suspend fun getAll(): List<SubjectDto>

    @Query("SELECT * FROM subject WHERE subject_id = :subjectId LIMIT 1")
    suspend fun findSingleById(subjectId: Uuid): SubjectDto?

    @Query("SELECT * FROM subject")
    fun observeAll(): Flow<List<SubjectDto>>

    @Query("SELECT * FROM subject WHERE subject_id = :subjectId")
    fun observeSingleById(subjectId: Uuid): Flow<SubjectDto?>

    @Upsert
    suspend fun upsert(subject: SubjectDto)

    @Delete
    suspend fun delete(subject: SubjectDto)
}
