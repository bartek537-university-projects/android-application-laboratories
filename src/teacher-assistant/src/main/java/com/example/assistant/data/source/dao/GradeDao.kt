package com.example.assistant.data.source.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.example.assistant.data.source.dto.GradeDto
import kotlinx.coroutines.flow.Flow
import kotlin.uuid.Uuid

@Dao
interface GradeDao {

    @Query(
        """
        SELECT *
        FROM grade
        WHERE
            student_id = :studentId
            AND subject_id = :subjectId
        """
    )
    fun observeAllByStudentIdAndSubjectId(studentId: Uuid, subjectId: Uuid): Flow<List<GradeDto>>

    @Upsert
    suspend fun upsert(gradeDao: GradeDto)
}
