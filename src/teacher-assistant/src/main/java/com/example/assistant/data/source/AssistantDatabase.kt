package com.example.assistant.data.source

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.example.assistant.data.source.dao.StudentDao
import com.example.assistant.data.source.dto.StudentDto

@Database(
    entities = [StudentDto::class],
    version = 1,
)
abstract class AssistantDatabase : RoomDatabase() {
    abstract fun studentDao(): StudentDao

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
