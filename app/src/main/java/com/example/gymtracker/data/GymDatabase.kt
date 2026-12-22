package com.example.gymtracker.data

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Versión 2: notas en días, plantillas y ejercicios, y ejercicios de cardio.
 * Versión 3: cada día recuerda su plantilla (columna templateId).
 * Las migraciones solo añaden columnas, así que los datos que ya había se conservan.
 */
@Database(
    entities = [SheetEntity::class, ExerciseEntity::class, SetEntity::class],
    version = 3,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 1, to = 2), AutoMigration(from = 2, to = 3)],
)
abstract class GymDatabase : RoomDatabase() {
    abstract fun dao(): GymDao

    companion object {
        fun build(context: Context): GymDatabase =
            Room.databaseBuilder(context, GymDatabase::class.java, "gymtracker.db").build()
    }
}
