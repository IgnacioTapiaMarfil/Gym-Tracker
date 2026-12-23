package com.example.gymtracker.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GymDao {

    // --- Lecturas que se observan (la pantalla se actualiza sola al cambiar los datos) ---

    @Transaction
    @Query("SELECT * FROM sheets WHERE kind = 0 AND date = :date LIMIT 1")
    fun observeDay(date: Long): Flow<SheetWithExercises?>

    @Transaction
    @Query("SELECT * FROM sheets WHERE kind = 0 AND date BETWEEN :from AND :to")
    fun observeDays(from: Long, to: Long): Flow<List<SheetWithExercises>>

    /** Todos los días, para el historial y el resumen. */
    @Transaction
    @Query("SELECT * FROM sheets WHERE kind = 0 ORDER BY date")
    fun observeAllDays(): Flow<List<SheetWithExercises>>

    @Transaction
    @Query("SELECT * FROM sheets WHERE kind = 1 ORDER BY id")
    fun observeTemplates(): Flow<List<SheetWithExercises>>

    @Transaction
    @Query("SELECT * FROM sheets WHERE id = :id")
    fun observeSheet(id: Long): Flow<SheetWithExercises?>

    /** Ejercicios ya usados, el más reciente primero (para autocompletar). */
    @Query("SELECT name, gear, kind FROM exercises ORDER BY id DESC")
    fun observeExerciseNames(): Flow<List<ExerciseNameRow>>

    // --- Lecturas puntuales ---

    @Transaction
    @Query("SELECT * FROM sheets WHERE id = :id")
    suspend fun getSheet(id: Long): SheetWithExercises?

    /** Todo, para exportar: primero los días por fecha y luego las plantillas. */
    @Transaction
    @Query("SELECT * FROM sheets ORDER BY kind, date, id")
    suspend fun allSheets(): List<SheetWithExercises>

    @Query("SELECT * FROM sheets WHERE kind = 0 AND date = :date LIMIT 1")
    suspend fun getDaySheet(date: Long): SheetEntity?

    @Query("SELECT COUNT(*) FROM sheets WHERE kind = 1")
    suspend fun templateCount(): Int

    @Query("SELECT name FROM sheets WHERE kind = 1")
    suspend fun templateNames(): List<String>

    @Query("SELECT COUNT(*) FROM exercises WHERE sheetId = :sheetId")
    suspend fun exerciseCount(sheetId: Long): Int

    @Query("SELECT COALESCE(MAX(position), -1) FROM exercises WHERE sheetId = :sheetId")
    suspend fun maxExercisePosition(sheetId: Long): Int

    @Query("SELECT * FROM exercises WHERE id = :id")
    suspend fun getExercise(id: Long): ExerciseEntity?

    @Query("SELECT * FROM sets WHERE exerciseId = :exerciseId ORDER BY position, id")
    suspend fun setsOf(exerciseId: Long): List<SetEntity>

    /** El mismo ejercicio (nombre y material) en el último día anterior a [date] (para mostrar "La última vez"). */
    @Query(
        """
        SELECT e.id FROM exercises e
        JOIN sheets s ON e.sheetId = s.id
        WHERE s.kind = 0 AND s.date < :date AND e.name = :name COLLATE NOCASE AND e.gear = :gear
        ORDER BY s.date DESC, e.position
        LIMIT 1
        """,
    )
    suspend fun lastExerciseBefore(name: String, gear: String, date: Long): Long?

    /** La nota más reciente que tuvo este ejercicio en un día anterior a [date]. */
    @Query(
        """
        SELECT e.note AS note, s.date AS date FROM exercises e
        JOIN sheets s ON e.sheetId = s.id
        WHERE s.kind = 0 AND s.date < :date AND e.name = :name COLLATE NOCASE AND e.gear = :gear AND TRIM(e.note) != ''
        ORDER BY s.date DESC, e.position
        LIMIT 1
        """,
    )
    suspend fun lastNoteBefore(name: String, gear: String, date: Long): PastNoteRow?

    // --- Hojas ---

    @Insert
    suspend fun insertSheet(sheet: SheetEntity): Long

    @Update
    suspend fun updateSheet(sheet: SheetEntity)

    @Query("UPDATE sheets SET name = :name WHERE id = :id")
    suspend fun renameSheet(id: Long, name: String)

    @Query("UPDATE sheets SET colorArgb = :color WHERE id = :id")
    suspend fun recolorSheet(id: Long, color: Long)

    @Query("UPDATE sheets SET note = :note WHERE id = :id")
    suspend fun setSheetNote(id: Long, note: String)

    @Query("DELETE FROM sheets WHERE id = :id")
    suspend fun deleteSheet(id: Long)

    /** Borra todo (los ejercicios y las series se borran en cascada). Solo para importar. */
    @Query("DELETE FROM sheets")
    suspend fun deleteAllSheets()

    @Query("UPDATE sheets SET templateId = NULL WHERE kind = 0 AND templateId = :templateId")
    suspend fun unlinkTemplate(templateId: Long)


    // --- Ejercicios ---

    @Insert
    suspend fun insertExercise(exercise: ExerciseEntity): Long

    @Query("UPDATE exercises SET name = :name, gear = :gear, kind = :kind WHERE id = :id")
    suspend fun updateExerciseInfo(id: Long, name: String, gear: String, kind: Int)

    @Query("UPDATE exercises SET note = :note WHERE id = :id")
    suspend fun setExerciseNote(id: Long, note: String)

    @Query("UPDATE exercises SET position = :position WHERE id = :id")
    suspend fun setExercisePosition(id: Long, position: Int)

    @Query("DELETE FROM exercises WHERE id = :id")
    suspend fun deleteExercise(id: Long)

    @Query("DELETE FROM exercises WHERE sheetId = :sheetId")
    suspend fun deleteExercisesOf(sheetId: Long)

    // --- Series ---

    @Insert
    suspend fun insertSet(set: SetEntity): Long

    @Insert
    suspend fun insertSets(sets: List<SetEntity>)

    @Query("UPDATE sets SET reps = :reps, weight = :weight WHERE id = :id")
    suspend fun updateSetValues(id: Long, reps: Int, weight: Double)

    @Query("UPDATE sets SET minutes = :minutes WHERE id = :id")
    suspend fun setMinutes(id: Long, minutes: Int)

    @Query("UPDATE sets SET position = :position WHERE id = :id")
    suspend fun setPosition(id: Long, position: Int)

    @Query("UPDATE sets SET reps = :reps WHERE exerciseId = :exerciseId")
    suspend fun setAllReps(exerciseId: Long, reps: Int)

    @Query("UPDATE sets SET weight = :weight WHERE exerciseId = :exerciseId")
    suspend fun setAllWeight(exerciseId: Long, weight: Double)

    @Query("UPDATE sets SET done = :done WHERE id = :id")
    suspend fun setDone(id: Long, done: Boolean)

    @Query("UPDATE sets SET done = :done WHERE exerciseId = :exerciseId")
    suspend fun setAllDone(exerciseId: Long, done: Boolean)

    @Query("DELETE FROM sets WHERE id = :id")
    suspend fun deleteSet(id: Long)

    @Query("DELETE FROM sets WHERE exerciseId = :exerciseId")
    suspend fun deleteSetsOf(exerciseId: Long)

    // --- Músculos de los ejercicios propios ---

    @Query("SELECT * FROM custom_muscles")
    fun observeCustomMuscles(): Flow<List<CustomMusclesEntity>>

    @Query("SELECT * FROM custom_muscles")
    suspend fun allCustomMuscles(): List<CustomMusclesEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomMuscles(row: CustomMusclesEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomMuscles(rows: List<CustomMusclesEntity>)

    @Query("DELETE FROM custom_muscles WHERE `key` = :key")
    suspend fun deleteCustomMuscles(key: String)

    @Query("DELETE FROM custom_muscles")
    suspend fun deleteAllCustomMuscles()
}
