package com.example.assistant

import android.content.Context
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.assistant.data.repository.RoomStudentRepository
import com.example.assistant.data.repository.RoomSubjectRepository
import com.example.assistant.data.source.AssistantDatabase
import com.example.assistant.data.source.createAssistantDatabase
import com.example.assistant.domain.repository.StudentRepository
import com.example.assistant.domain.repository.SubjectRepository
import com.example.assistant.domain.usecase.CreateStudentUseCase
import com.example.assistant.domain.usecase.DeleteStudentUseCase
import com.example.assistant.domain.usecase.GetStudentListUseCase
import com.example.assistant.domain.usecase.GetStudentProfileUseCase

interface AppContainer {
    val studentRepository: StudentRepository
    val subjectRepository: SubjectRepository

    val getStudentListUseCase: GetStudentListUseCase
    val getStudentProfileUseCase: GetStudentProfileUseCase
    val createStudentUseCase: CreateStudentUseCase
    val deleteStudentUseCase: DeleteStudentUseCase
}

fun CreationExtras.getContainer(): AppContainer {
    return (this[APPLICATION_KEY] as AssistantApplication).container
}

class DefaultAppContainer(context: Context) : AppContainer {

    private val database: AssistantDatabase = createAssistantDatabase(context)

    override val studentRepository: StudentRepository by lazy {
        RoomStudentRepository(database.studentDao())
    }
    override val subjectRepository: SubjectRepository by lazy {
        RoomSubjectRepository(database.subjectDao())
    }

    override val getStudentListUseCase: GetStudentListUseCase
        get() = GetStudentListUseCase(studentRepository)
    override val getStudentProfileUseCase: GetStudentProfileUseCase
        get() = GetStudentProfileUseCase(studentRepository)
    override val createStudentUseCase: CreateStudentUseCase
        get() = CreateStudentUseCase(studentRepository)
    override val deleteStudentUseCase: DeleteStudentUseCase
        get() = DeleteStudentUseCase(studentRepository)
}
