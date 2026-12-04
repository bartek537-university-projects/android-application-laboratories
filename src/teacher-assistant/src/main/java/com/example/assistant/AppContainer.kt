package com.example.assistant

import android.content.Context
import com.example.assistant.data.repository.RoomStudentRepository
import com.example.assistant.data.source.AssistantDatabase
import com.example.assistant.data.source.createAssistantDatabase
import com.example.assistant.domain.repository.StudentRepository
import com.example.assistant.domain.usecase.GetStudentListUseCase

interface AppContainer {
    val studentRepository: StudentRepository

    val getStudentListUseCase: GetStudentListUseCase
}

class DefaultAppContainer(context: Context) : AppContainer {

    private val database: AssistantDatabase = createAssistantDatabase(context)

    override val studentRepository: StudentRepository by lazy {
        RoomStudentRepository(database.studentDao())
    }

    override val getStudentListUseCase: GetStudentListUseCase
        get() = GetStudentListUseCase(studentRepository)
}
