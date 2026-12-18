package com.example.assistant.data.source.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import com.example.assistant.data.source.dto.EnrollmentDto
import com.example.assistant.data.source.dto.aggregates.StudentEnrollmentDto
import com.example.assistant.data.source.dto.aggregates.StudentWithGradesDto
import com.example.assistant.data.source.dto.aggregates.SubjectEnrollmentDto
import com.example.assistant.data.source.dto.aggregates.SubjectWithGradesDto
import kotlinx.coroutines.flow.Flow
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

    @Query(
        """
        SELECT
            subject.*,
            EXISTS(
                SELECT 1
                FROM enrollment
                WHERE
                    enrollment.student_id == :studentId
                    AND enrollment.subject_id == subject.subject_id
            ) AS is_enrolled
        FROM subject
        """
    )
    suspend fun getAllStudentEnrollments(studentId: Uuid): List<StudentEnrollmentDto>

    @Transaction
    @Query(
        """
        SELECT subject.*, enrollment.student_id
        FROM enrollment
        JOIN subject
            ON subject.subject_id = enrollment.subject_id
        WHERE enrollment.student_id = :studentId
        """
    )
    fun observeSubjectsWithGradesByStudentId(studentId: Uuid): Flow<List<SubjectWithGradesDto>>

    @Transaction
    @Query(
        """
        SELECT student.*, enrollment.subject_id
        FROM student
        JOIN enrollment
            ON student.student_id = enrollment.student_id
        WHERE enrollment.subject_id = :subjectId
        """
    )
    fun observeStudentsWithGradesBySubjectId(subjectId: Uuid): Flow<List<StudentWithGradesDto>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(enrollment: EnrollmentDto)

    @Query("DELETE FROM enrollment WHERE student_id = :studentId AND subject_id = :subjectId")
    suspend fun delete(studentId: Uuid, subjectId: Uuid)
}
