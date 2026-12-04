package com.example.assistant

import android.content.Context
import com.example.assistant.data.repository.RoomStudentRepository
import com.example.assistant.data.source.AssistantDatabase
import com.example.assistant.data.source.createAssistantDatabase
import com.example.assistant.domain.repository.StudentRepository

interface AppContainer {
    val studentRepository: StudentRepository
}

class DefaultAppContainer(context: Context) : AppContainer {

    private val database: AssistantDatabase = createAssistantDatabase(context)

    override val studentRepository: StudentRepository by lazy {
        RoomStudentRepository(database.studentDao())
    }
}
