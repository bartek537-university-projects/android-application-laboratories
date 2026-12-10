package com.example.assistant.data.source.dao

import androidx.room3.Dao
import androidx.room3.Query
import com.example.assistant.data.source.dto.SubjectDto

@Dao
interface SubjectDao {

    @Query("SELECT * FROM subject")
    suspend fun getAll(): List<SubjectDto>
}
