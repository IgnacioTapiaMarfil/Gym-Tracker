package com.example.gymtracker.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/** Única puerta de entrada a los datos. Las pantallas nunca hablan con Room directamente. */
class GymRepository(private val db: GymDatabase) {
    private val dao = db.dao()

    // --- Observar ---

    fun observeDay(date: LocalDate): Flow<Sheet?> =
        dao.observeDay(date.toEpochDay()).map { it?.toModel() }

    fun observeRange(from: LocalDate, to: LocalDate): Flow<Map<LocalDate, Sheet>> =
        dao.observeDays(from.toEpochDay(), to.toEpochDay()).map { list ->
            list.map { it.toModel() }.associateBy { it.date!! }
        }

    fun observeTemplates(): Flow<List<Sheet>> =
        dao.observeTemplates().map { list -> list.map { it.toModel() } }

    fun observeSheet(id: Long): Flow<Sheet?> =
        dao.observeSheet(id).map { it?.toModel() }

    suspend fun getSheet(id: Long): Sheet? = dao.getSheet(id)?.toModel()

    suspend fun getDay(date: LocalDate): Sheet? =
        dao.getDaySheet(date.toEpochDay())?.let { dao.getSheet(it.id)?.toModel() }

    suspend fun templateCount(): Int = dao.templateCount()

    // --- Días ---

    /** Devuelve la hoja del día, creándola vacía si todavía no existe. */
    suspend fun ensureDaySheet(date: LocalDate): Long = db.withTransaction {
        dao.getDaySheet(date.toEpochDay())?.id ?: dao.insertSheet(
            SheetEntity(
                kind = SheetKind.DAY,
                date = date.toEpochDay(),
                name = "Entrenamiento",
                colorArgb = SheetColors.GREY,
            ),
        )
    }

    /**
     * Copia los ejercicios de una plantilla en un día.
     * Con [replace] se borra antes lo que tuviera el día y el día toma el nombre y color de la plantilla.
     */
    suspend fun applyTemplate(templateId: Long, date: LocalDate, replace: Boolean) {
        db.withTransaction {
            val template = dao.getSheet(templateId) ?: return@withTransaction
            val epochDay = date.toEpochDay()
            val existing = dao.getDaySheet(epochDay)
            val dayId = when {
                existing == null -> dao.insertSheet(
                    SheetEntity(
                        kind = SheetKind.DAY,
                        date = epochDay,
                        name = template.sheet.name,
                        colorArgb = template.sheet.colorArgb,
                    ),
                )
                replace || dao.exerciseCount(existing.id) == 0 -> {
                    dao.deleteExercisesOf(existing.id)
                    dao.updateSheet(existing.copy(name = template.sheet.name, colorArgb = template.sheet.colorArgb))
                    existing.id
                }
                else -> existing.id
            }
            copyExercises(template, dayId)
        }
    }

    /**
     * Crea una plantilla nueva con los ejercicios del día, con el nombre y el color del día.
     * Si ya hay una plantilla con ese nombre añade "(copia)" para distinguirlas.
     * Devuelve su id, o null si el día no existe.
     */
    suspend fun saveDayAsTemplate(date: LocalDate): Long? = db.withTransaction {
        val day = dao.getDaySheet(date.toEpochDay())?.let { dao.getSheet(it.id) } ?: return@withTransaction null
        val taken = dao.templateNames().map { it.trim().lowercase() }.toSet()
        val base = day.sheet.name.trim().ifEmpty { "Nueva plantilla" }
        val name = generateSequence(1) { it + 1 }
            .map { n -> if (n == 1) base else if (n == 2) "$base (copia)" else "$base (copia $n)" }
            .first { it.lowercase() !in taken }
        val id = dao.insertSheet(
            SheetEntity(kind = SheetKind.TEMPLATE, date = null, name = name, colorArgb = day.sheet.colorArgb),
        )
        copyExercises(day, id)
        id
    }

    private suspend fun copyExercises(from: SheetWithExercises, toSheetId: Long) {
        var position = dao.maxExercisePosition(toSheetId) + 1
        for (e in from.exercises.sortedWith(compareBy({ it.exercise.position }, { it.exercise.id }))) {
            val newId = dao.insertExercise(
                ExerciseEntity(sheetId = toSheetId, position = position++, name = e.exercise.name, gear = e.exercise.gear),
            )
            dao.insertSets(
                e.sets.sortedWith(compareBy({ it.position }, { it.id })).mapIndexed { i, s ->
                    SetEntity(exerciseId = newId, position = i, reps = s.reps, weight = s.weight)
                },
            )
        }
    }

    // --- Plantillas ---

    suspend fun createTemplate(): Long {
        val count = dao.templateCount()
        return dao.insertSheet(
            SheetEntity(
                kind = SheetKind.TEMPLATE,
                date = null,
                name = "Nueva plantilla",
                colorArgb = SheetColors.all[count % SheetColors.all.size],
            ),
        )
    }

    /** Para cargar las plantillas de ejemplo. Cada serie es (repeticiones, peso). */
    suspend fun insertTemplate(name: String, color: Long, exercises: List<Triple<String, String, List<Pair<Int, Double>>>>) {
        db.withTransaction {
            val id = dao.insertSheet(SheetEntity(kind = SheetKind.TEMPLATE, date = null, name = name, colorArgb = color))
            exercises.forEachIndexed { i, (exName, gear, sets) ->
                val exId = dao.insertExercise(ExerciseEntity(sheetId = id, position = i, name = exName, gear = gear))
                dao.insertSets(sets.mapIndexed { j, (reps, kg) -> SetEntity(exerciseId = exId, position = j, reps = reps, weight = kg) })
            }
        }
    }

    suspend fun renameSheet(id: Long, name: String) = dao.renameSheet(id, name)
    suspend fun recolorSheet(id: Long, color: Long) = dao.recolorSheet(id, color)
    suspend fun deleteSheet(id: Long) = dao.deleteSheet(id)

    // --- Ejercicios ---

    /** Añade un ejercicio con una primera serie y devuelve su id. */
    suspend fun addExercise(sheetId: Long, name: String, gear: String): Long = db.withTransaction {
        val position = dao.maxExercisePosition(sheetId) + 1
        val id = dao.insertExercise(ExerciseEntity(sheetId = sheetId, position = position, name = name.trim(), gear = gear))
        dao.insertSet(SetEntity(exerciseId = id, position = 0, reps = 10, weight = Gear.defaultWeight(gear)))
        id
    }

    suspend fun editExercise(id: Long, name: String, gear: String) = dao.updateExerciseInfo(id, name.trim(), gear)
    suspend fun deleteExercise(id: Long) = dao.deleteExercise(id)

    // --- Series ---

    /** Añade una serie copiando la última (lo normal en el gimnasio). */
    suspend fun addSet(exerciseId: Long) {
        db.withTransaction {
            val sets = dao.setsOf(exerciseId)
            val last = sets.lastOrNull()
            dao.insertSet(
                SetEntity(
                    exerciseId = exerciseId,
                    position = (sets.maxOfOrNull { it.position } ?: -1) + 1,
                    reps = last?.reps ?: 10,
                    weight = last?.weight ?: 0.0,
                ),
            )
        }
    }

    /** Inserta una copia de la serie justo detrás de ella, con las mismas reps y peso y sin marcar. */
    suspend fun duplicateSet(exerciseId: Long, setId: Long) {
        db.withTransaction {
            val sets = dao.setsOf(exerciseId)
            val index = sets.indexOfFirst { it.id == setId }
            if (index < 0) return@withTransaction
            val source = sets[index]
            // Renumera las series para dejar libre la posición siguiente a la original.
            sets.forEachIndexed { i, s ->
                val position = if (i <= index) i else i + 1
                if (s.position != position) dao.setPosition(s.id, position)
            }
            dao.insertSet(
                SetEntity(exerciseId = exerciseId, position = index + 1, reps = source.reps, weight = source.weight),
            )
        }
    }

    suspend fun updateSet(setId: Long, reps: Int, weight: Double) = dao.updateSetValues(setId, reps, weight)

    /** "Usar en todas las series": copia solo los valores indicados a todas las series del ejercicio. */
    suspend fun applyToAllSets(exerciseId: Long, reps: Int?, weight: Double?) {
        db.withTransaction {
            reps?.let { dao.setAllReps(exerciseId, it) }
            weight?.let { dao.setAllWeight(exerciseId, it) }
        }
    }

    suspend fun setDone(setId: Long, done: Boolean) = dao.setDone(setId, done)
    suspend fun setExerciseDone(exerciseId: Long, done: Boolean) = dao.setAllDone(exerciseId, done)
    suspend fun deleteSet(setId: Long) = dao.deleteSet(setId)

    /** La serie número [setIndex] de este ejercicio la última vez que se hizo antes de [before]. */
    suspend fun lastTime(exerciseName: String, setIndex: Int, before: LocalDate): WorkSet? {
        val exerciseId = dao.lastExerciseBefore(exerciseName.trim(), before.toEpochDay()) ?: return null
        val sets = dao.setsOf(exerciseId)
        val s = sets.getOrNull(setIndex) ?: sets.lastOrNull() ?: return null
        return WorkSet(s.id, s.reps, s.weight, s.done)
    }
}
