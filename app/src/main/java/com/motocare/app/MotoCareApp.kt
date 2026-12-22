package com.motocare.app

import android.app.Application
import android.content.Context
import com.motocare.app.data.AppDatabase
import com.motocare.app.data.MotoRepository
import com.motocare.app.data.backup.CloudBackupManager
import com.motocare.app.data.nearby.NearbyRepairService

class MotoCareApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

/** Dependency container đơn giản (không cần Hilt). */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database: AppDatabase by lazy { AppDatabase.get(appContext) }
    val repository: MotoRepository by lazy { MotoRepository(database) }
    val nearbyService: NearbyRepairService by lazy { NearbyRepairService(appContext) }
    val backupManager: CloudBackupManager by lazy { CloudBackupManager(appContext, repository) }
}
