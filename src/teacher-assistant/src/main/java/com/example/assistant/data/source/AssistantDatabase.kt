package com.example.assistant.data.source

import android.content.Context
import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.example.assistant.data.source.converters.InstantConverter
import com.example.assistant.data.source.converters.LocalTimeConverter
import com.example.assistant.data.source.dao.EnrollmentDao
import com.example.assistant.data.source.dao.GradeDao
import com.example.assistant.data.source.dao.MaintenanceDao
import com.example.assistant.data.source.dao.StudentDao
import com.example.assistant.data.source.dao.SubjectDao
import com.example.assistant.data.source.dto.EnrollmentDto
import com.example.assistant.data.source.dto.GradeDto
import com.example.assistant.data.source.dto.StudentDto
import com.example.assistant.data.source.dto.SubjectDto

@Database(
    entities = [EnrollmentDto::class, GradeDto::class, StudentDto::class, SubjectDto::class],
    version = 1,
)
@ColumnTypeConverters(
    InstantConverter::class,
    LocalTimeConverter::class,
)
abstract class AssistantDatabase : RoomDatabase() {

    abstract fun enrollmentDao(): EnrollmentDao
    abstract fun gradeDao(): GradeDao
    abstract fun maintenanceDao(): MaintenanceDao
    abstract fun studentDao(): StudentDao
    abstract fun subjectDao(): SubjectDao

    companion object {
        const val NAME = "assistant-db"
    }
}

fun createAssistantDatabase(context: Context): AssistantDatabase {
    val builder = Room.databaseBuilder<AssistantDatabase>(context, AssistantDatabase.NAME).apply {
        setDriver(AndroidSQLiteDriver())
    }
    return builder.build()
}
