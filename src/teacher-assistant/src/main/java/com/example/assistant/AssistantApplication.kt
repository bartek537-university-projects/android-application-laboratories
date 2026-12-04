package com.example.assistant

import android.app.Application
import com.example.assistant.data.source.AssistantDatabase
import com.example.assistant.data.source.createAssistantDatabase

class AssistantApplication : Application() {

    lateinit var database: AssistantDatabase
        private set

    override fun onCreate() {
        super.onCreate()

        database = createAssistantDatabase(applicationContext)
    }
}
