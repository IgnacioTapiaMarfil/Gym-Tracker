package com.example.gymtracker

import android.app.Application
import com.example.gymtracker.data.GymDatabase
import com.example.gymtracker.data.GymRepository
import com.example.gymtracker.data.SampleData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Crea la base de datos y el repositorio una sola vez para toda la app. */
class GymApplication : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val repository: GymRepository by lazy { GymRepository(GymDatabase.build(this)) }

    override fun onCreate() {
        super.onCreate()
        appScope.launch { SampleData.seedIfNeeded(this@GymApplication, repository) }
    }
}
