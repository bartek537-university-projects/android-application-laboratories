package com.example.assistant.data.source.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction

@Dao
interface MaintenanceDao {

    @Transaction
    suspend fun reset() {
        deleteAllGrades()
        deleteAllStudents()
        deleteAllSubjects()
    }

    @Query("DELETE FROM subject")
    suspend fun deleteAllGrades()

    @Query("DELETE FROM student")
    suspend fun deleteAllStudents()

    @Query("DELETE FROM subject")
    suspend fun deleteAllSubjects()
}
