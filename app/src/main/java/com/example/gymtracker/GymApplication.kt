package com.example.gymtracker

import android.app.Application
import com.example.gymtracker.data.GymDatabase
import com.example.gymtracker.data.GymRepository

/** Crea la base de datos y el repositorio una sola vez para toda la app. La app empieza vacía. */
class GymApplication : Application() {
    val repository: GymRepository by lazy { GymRepository(GymDatabase.build(this)) }
}
