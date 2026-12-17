package com.example.assistant.domain.repository

import com.example.assistant.domain.model.Grade
import com.example.assistant.domain.model.Student
import com.example.assistant.domain.model.Subject
import kotlinx.coroutines.flow.Flow

interface GradeRepository {

    fun observeAllByStudentIdAndSubjectId(
        studentId: Student.Id, subjectId: Subject.Id,
    ): Flow<List<Grade>>

    suspend fun upsert(grade: Grade)
}
