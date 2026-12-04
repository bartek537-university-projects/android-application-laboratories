package com.example.assistant.data.source.dao

import androidx.room3.Dao
import androidx.room3.Query
import com.example.assistant.data.source.dto.StudentDto

@Dao
interface StudentDao {

    @Query("SELECT * FROM student")
    suspend fun getAll(): List<StudentDto>
}
