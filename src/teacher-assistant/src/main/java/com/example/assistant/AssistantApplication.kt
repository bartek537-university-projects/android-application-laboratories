package com.example.assistant

import android.app.Application

class AssistantApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()

        container = DefaultAppContainer(applicationContext)
    }
}
