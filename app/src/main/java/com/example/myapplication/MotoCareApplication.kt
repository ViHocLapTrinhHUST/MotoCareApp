package com.example.myapplication

import android.app.Application
import com.example.myapplication.data.local.MotoCareDatabase
import com.example.myapplication.data.local.UserPreferencesRepository
import com.example.myapplication.data.repository.MotoCareRepository
import com.example.myapplication.worker.MaintenanceReminderWorker

class AppContainer(application: Application) {
    val database: MotoCareDatabase by lazy { MotoCareDatabase.getInstance(application) }
    val repository: MotoCareRepository by lazy { MotoCareRepository(database.motoCareDao()) }
    val preferences: UserPreferencesRepository by lazy { UserPreferencesRepository(application) }
}

class MotoCareApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        MaintenanceReminderWorker.scheduleDaily(this)
    }
}
