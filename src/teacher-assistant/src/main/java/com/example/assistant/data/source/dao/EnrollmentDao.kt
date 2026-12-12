package com.example.assistant.data.source.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.example.assistant.data.source.dto.EnrollmentDto
import com.example.assistant.data.source.dto.aggregates.SubjectEnrollmentDto
import kotlin.uuid.Uuid

@Dao
interface EnrollmentDao {

    @Query(
        """
        SELECT
            student.*,
            EXISTS(
                SELECT 1
                FROM enrollment
                WHERE
                    enrollment.subject_id == :subjectId
                    AND enrollment.student_id == student.student_id
            ) AS is_enrolled
        FROM student
    """
    )
    suspend fun getAllSubjectEnrollments(subjectId: Uuid): List<SubjectEnrollmentDto>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(enrollment: EnrollmentDto)

    @Delete
    suspend fun delete(enrollment: EnrollmentDto)
}
