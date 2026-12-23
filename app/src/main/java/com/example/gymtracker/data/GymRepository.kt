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

    /** Todos los días, del más antiguo al más reciente. */
    fun observeAllDays(): Flow<List<Sheet>> =
        dao.observeAllDays().map { list -> list.map { it.toModel() } }

    fun observeTemplates(): Flow<List<Sheet>> =
        dao.observeTemplates().map { list -> list.map { it.toModel() } }

    fun observeSheet(id: Long): Flow<Sheet?> =
        dao.observeSheet(id).map { it?.toModel() }

    /** Ejercicios ya usados en días o plantillas, sin repetir nombre y material; el más reciente primero. */
    fun observeExerciseSuggestions(): Flow<List<ExerciseSuggestion>> =
        dao.observeExerciseNames().map { rows ->
            rows.filter { it.name.isNotBlank() }
                .distinctBy { exerciseKey(it.name, it.gear) }
                .map { ExerciseSuggestion(it.name.trim(), it.gear, it.kind) }
        }

    suspend fun getSheet(id: Long): Sheet? = dao.getSheet(id)?.toModel()

    suspend fun getDay(date: LocalDate): Sheet? =
        dao.getDaySheet(date.toEpochDay())?.let { dao.getSheet(it.id)?.toModel() }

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
     * La nota de la plantilla pasa al día si el día no tenía ya una.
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
                        note = template.sheet.note,
                        templateId = templateId,
                    ),
                )
                replace || dao.exerciseCount(existing.id) == 0 -> {
                    dao.deleteExercisesOf(existing.id)
                    dao.updateSheet(
                        existing.copy(
                            name = template.sheet.name,
                            colorArgb = template.sheet.colorArgb,
                            note = existing.note.ifBlank { template.sheet.note },
                            templateId = templateId,
                        ),
                    )
                    existing.id
                }
                else -> existing.id
            }
            // Las series (cuántas, reps y peso) salen de la última vez que se hizo cada ejercicio.
            copyExercises(template, dayId, fromLastTimeBefore = epochDay)
        }
    }

    /**
     * Crea una plantilla con los ejercicios del día (y sus notas) y el nombre y color elegidos.
     * El día toma ese nombre y color y queda vinculado a ella. La nota del día no se copia.
     * Devuelve su id, o null si el día no existe.
     */
    suspend fun saveDayAsTemplate(date: LocalDate, name: String, color: Long): Long? = db.withTransaction {
        val day = dao.getDaySheet(date.toEpochDay())?.let { dao.getSheet(it.id) } ?: return@withTransaction null
        val finalName = name.trim().ifEmpty { "Nueva rutina" }
        val id = dao.insertSheet(
            SheetEntity(kind = SheetKind.TEMPLATE, date = null, name = finalName, colorArgb = color),
        )
        copyExercises(day, id)
        dao.updateSheet(day.sheet.copy(name = finalName, colorArgb = color, templateId = id))
        id
    }

    /**
     * "Actualizar plantilla": la plantilla pasa a tener los ejercicios del día (con sus series y notas,
     * sin marcar). Nombre, color y nota de la plantilla no cambian, y los demás días no se tocan.
     */
    suspend fun updateTemplateFromDay(date: LocalDate, templateId: Long) {
        db.withTransaction {
            val day = dao.getDaySheet(date.toEpochDay())?.let { dao.getSheet(it.id) } ?: return@withTransaction
            if (dao.getSheet(templateId) == null) return@withTransaction
            dao.deleteExercisesOf(templateId)
            copyExercises(day, templateId)
            if (day.sheet.templateId != templateId) dao.updateSheet(day.sheet.copy(templateId = templateId))
        }
    }

    /** Borra el día entero: ejercicios, series y nota. */
    suspend fun deleteDay(date: LocalDate) {
        dao.getDaySheet(date.toEpochDay())?.let { dao.deleteSheet(it.id) }
    }

    /**
     * Copia ejercicios con sus series y notas, sin marcar nada como hecho.
     * Con [fromLastTimeBefore] (un epochDay), las series de cada ejercicio se toman de la última vez
     * que se hizo antes de ese día, si se ha hecho alguna vez; si no, las de [from].
     */
    private suspend fun copyExercises(from: SheetWithExercises, toSheetId: Long, fromLastTimeBefore: Long? = null) {
        var position = dao.maxExercisePosition(toSheetId) + 1
        for (e in from.exercises.sortedWith(compareBy({ it.exercise.position }, { it.exercise.id }))) {
            val newId = dao.insertExercise(
                e.exercise.copy(id = 0, sheetId = toSheetId, position = position++),
            )
            val source = fromLastTimeBefore?.let { lastSetsOf(e.exercise.name, e.exercise.gear, e.exercise.kind, it) }
                ?: e.sets.sortedWith(compareBy({ it.position }, { it.id }))
            dao.insertSets(
                source.mapIndexed { i, s ->
                    SetEntity(exerciseId = newId, position = i, reps = s.reps, weight = s.weight, minutes = s.minutes)
                },
            )
        }
    }

    /** Las series de este ejercicio la última vez que se hizo antes de [beforeEpochDay]; null si nunca. */
    private suspend fun lastSetsOf(name: String, gear: String, kind: Int, beforeEpochDay: Long): List<SetEntity>? {
        val id = dao.lastExerciseBefore(name.trim(), gear, beforeEpochDay) ?: return null
        if (dao.getExercise(id)?.kind != kind) return null
        return dao.setsOf(id).takeIf { it.isNotEmpty() }
    }

    // --- Plantillas ---

    suspend fun createTemplate(): Long {
        val count = dao.templateCount()
        return dao.insertSheet(
            SheetEntity(
                kind = SheetKind.TEMPLATE,
                date = null,
                name = "Nueva rutina",
                colorArgb = SheetColors.all[count % SheetColors.all.size],
            ),
        )
    }

    /** Cambiar nombre o color de una plantilla no toca los días: cada día guarda los suyos. */
    suspend fun renameSheet(id: Long, name: String) = dao.renameSheet(id, name)
    suspend fun recolorSheet(id: Long, color: Long) = dao.recolorSheet(id, color)

    /** Nombre y color de un día concreto; su rutina no cambia. */
    suspend fun editDay(date: LocalDate, name: String, color: Long) = db.withTransaction {
        val id = ensureDaySheet(date)
        dao.renameSheet(id, name.trim())
        dao.recolorSheet(id, color)
    }

    suspend fun setSheetNote(id: Long, note: String) = dao.setSheetNote(id, note.trim())

    suspend fun deleteSheet(id: Long) = db.withTransaction {
        dao.unlinkTemplate(id)
        dao.deleteSheet(id)
    }

    // --- Ejercicios ---

    /** La serie con la que empieza un ejercicio nuevo: 10 reps con un peso típico, o los minutos de cardio. */
    private fun firstSet(exerciseId: Long, gear: String, kind: Int): SetEntity =
        if (kind == ExerciseKind.CARDIO) {
            SetEntity(exerciseId = exerciseId, position = 0, reps = 0, weight = 0.0, minutes = DEFAULT_CARDIO_MINUTES)
        } else {
            SetEntity(exerciseId = exerciseId, position = 0, reps = 10, weight = Gear.defaultWeight(gear))
        }

    /**
     * Añade un ejercicio y devuelve su id. Si ya se ha hecho antes, empieza con las series de la última vez;
     * si no, con una serie típica.
     */
    suspend fun addExercise(sheetId: Long, name: String, gear: String, kind: Int): Long = db.withTransaction {
        val position = dao.maxExercisePosition(sheetId) + 1
        val id = dao.insertExercise(
            ExerciseEntity(sheetId = sheetId, position = position, name = name.trim(), gear = gearFor(gear, kind), kind = kind),
        )
        // En un día, la última vez antes de ese día; en una plantilla, la última vez que se hizo.
        val before = dao.getSheet(sheetId)?.sheet?.date ?: Long.MAX_VALUE
        val last = lastSetsOf(name, gearFor(gear, kind), kind, before)
        if (last == null) {
            dao.insertSet(firstSet(id, gear, kind))
        } else {
            dao.insertSets(
                last.mapIndexed { i, s ->
                    SetEntity(exerciseId = id, position = i, reps = s.reps, weight = s.weight, minutes = s.minutes)
                },
            )
        }
        id
    }

    /** Cambia nombre, material y tipo. Si pasa de fuerza a cardio o al revés, sus series empiezan de nuevo. */
    suspend fun editExercise(id: Long, name: String, gear: String, kind: Int) {
        db.withTransaction {
            val old = dao.getExercise(id) ?: return@withTransaction
            dao.updateExerciseInfo(id, name.trim(), gearFor(gear, kind), kind)
            if (old.kind != kind) {
                dao.deleteSetsOf(id)
                dao.insertSet(firstSet(id, gear, kind))
            }
        }
    }

    private fun gearFor(gear: String, kind: Int) = if (kind == ExerciseKind.CARDIO) "" else gear

    suspend fun setExerciseNote(id: Long, note: String) = dao.setExerciseNote(id, note.trim())
    suspend fun deleteExercise(id: Long) = dao.deleteExercise(id)

    /** Guarda el orden de los ejercicios de una hoja tal como queda tras arrastrarlos. */
    suspend fun reorderExercises(orderedIds: List<Long>) {
        db.withTransaction {
            orderedIds.forEachIndexed { i, id -> dao.setExercisePosition(id, i) }
        }
    }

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
                    minutes = last?.minutes ?: 0,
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
                SetEntity(
                    exerciseId = exerciseId,
                    position = index + 1,
                    reps = source.reps,
                    weight = source.weight,
                    minutes = source.minutes,
                ),
            )
        }
    }

    suspend fun updateSet(setId: Long, reps: Int, weight: Double) = dao.updateSetValues(setId, reps, weight)
    suspend fun setMinutes(setId: Long, minutes: Int) = dao.setMinutes(setId, minutes)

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
    suspend fun lastTime(exerciseName: String, gear: String, setIndex: Int, before: LocalDate): WorkSet? {
        val exerciseId = dao.lastExerciseBefore(exerciseName.trim(), gear, before.toEpochDay()) ?: return null
        val sets = dao.setsOf(exerciseId)
        val s = sets.getOrNull(setIndex) ?: sets.lastOrNull() ?: return null
        return WorkSet(s.id, s.reps, s.weight, s.done, s.minutes)
    }

    /** La última nota que se le puso a este ejercicio en un día anterior a [before]. */
    suspend fun lastNote(exerciseName: String, gear: String, before: LocalDate): PastNote? =
        dao.lastNoteBefore(exerciseName.trim(), gear, before.toEpochDay())
            ?.let { PastNote(it.note.trim(), LocalDate.ofEpochDay(it.date)) }

    // --- Músculos de los ejercicios propios ---

    /** Por [exerciseKey], los músculos que el usuario marcó en sus ejercicios propios. */
    fun observeCustomMuscles(): Flow<Map<String, MuscleSelection>> =
        dao.observeCustomMuscles().map { rows -> rows.associate { it.key to it.toSelection() } }

    suspend fun allCustomMuscles(): Map<String, MuscleSelection> =
        dao.allCustomMuscles().associate { it.key to it.toSelection() }

    /** Guarda los músculos de un ejercicio propio; sin ninguno marcado, los borra. */
    suspend fun setCustomMuscles(name: String, gear: String, muscles: MuscleSelection) {
        val key = exerciseKey(name, gear)
        if (muscles.isEmpty) dao.deleteCustomMuscles(key)
        else dao.upsertCustomMuscles(muscles.toEntity(key))
    }

    private fun CustomMusclesEntity.toSelection() =
        MuscleSelection(MuscleSelection.decode(primary), MuscleSelection.decode(secondary))

    private fun MuscleSelection.toEntity(key: String) =
        CustomMusclesEntity(key, MuscleSelection.encode(primary), MuscleSelection.encode(secondary))

    // --- Exportar e importar ---

    /** Todos los días (por fecha) y después todas las plantillas. */
    suspend fun allSheets(): List<Sheet> = dao.allSheets().map { it.toModel() }

    /**
     * Sustituye todo lo que hay en la app por [sheets] y los músculos de los ejercicios propios por [muscles].
     * Si algo falla, no cambia nada.
     */
    suspend fun replaceAll(sheets: List<Sheet>, muscles: Map<String, MuscleSelection> = emptyMap()) {
        db.withTransaction {
            dao.deleteAllCustomMuscles()
            dao.upsertCustomMuscles(muscles.filterValues { !it.isEmpty }.map { (key, m) -> m.toEntity(key) })
            dao.deleteAllSheets()
            for (s in sheets) {
                val sheetId = dao.insertSheet(
                    SheetEntity(
                        kind = if (s.isTemplate) SheetKind.TEMPLATE else SheetKind.DAY,
                        date = if (s.isTemplate) null else s.date?.toEpochDay(),
                        name = s.name,
                        colorArgb = s.colorArgb,
                        note = s.note,
                    ),
                )
                s.exercises.forEachIndexed { i, e ->
                    val exerciseId = dao.insertExercise(
                        ExerciseEntity(
                            sheetId = sheetId,
                            position = i,
                            name = e.name,
                            gear = e.gear,
                            kind = e.kind,
                            note = e.note,
                        ),
                    )
                    dao.insertSets(
                        e.sets.mapIndexed { j, w ->
                            SetEntity(
                                exerciseId = exerciseId,
                                position = j,
                                reps = w.reps,
                                weight = w.weight,
                                done = w.done && !s.isTemplate,
                                minutes = w.minutes,
                            )
                        },
                    )
                }
            }
        }
    }
}
