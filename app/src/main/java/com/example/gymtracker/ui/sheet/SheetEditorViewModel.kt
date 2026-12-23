package com.example.gymtracker.ui.sheet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymtracker.data.Exercise
import com.example.gymtracker.data.ExerciseSuggestion
import com.example.gymtracker.data.GymRepository
import com.example.gymtracker.data.Session
import com.example.gymtracker.data.sessionsByExercise
import com.example.gymtracker.data.PastNote
import com.example.gymtracker.data.WorkSet
import com.example.gymtracker.data.ExerciseCatalog
import com.example.gymtracker.data.MuscleSelection
import com.example.gymtracker.data.withCatalog
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class EditField { WEIGHT, REPS }

/** Qué serie se está editando en la pantalla "Cambiar peso". */
data class SetEditTarget(
    val exerciseId: Long,
    val setIndex: Int,
    val field: EditField,
    val lastTime: WorkSet? = null,
)

/**
 * Lógica común a cualquier tabla de ejercicios (un día o una plantilla):
 * desplegar, añadir, ordenar y borrar ejercicios y series, marcar hechas, editar valores y notas.
 */
abstract class SheetEditorViewModel(protected val repo: GymRepository) : ViewModel() {

    private val _expanded = MutableStateFlow<Set<Long>>(emptySet())
    val expanded: StateFlow<Set<Long>> = _expanded.asStateFlow()

    private val _editing = MutableStateFlow<SetEditTarget?>(null)
    val editing: StateFlow<SetEditTarget?> = _editing.asStateFlow()

    /** Ejercicios ya usados y los de la lista, para autocompletar el nombre al añadir uno. */
    val suggestions: StateFlow<List<ExerciseSuggestion>> = repo.observeExerciseSuggestions()
        .map { withCatalog(it, ExerciseCatalog.suggestions) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Por [com.example.gymtracker.data.exerciseKey], los músculos marcados en ejercicios propios. */
    val customMuscles: StateFlow<Map<String, MuscleSelection>> = repo.observeCustomMuscles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    /** Los días en que se hizo cada ejercicio, para las marcas de la ficha. */
    val sessions: StateFlow<Map<String, List<Session>>> = repo.observeAllDays()
        .map { sessionsByExercise(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    fun setCustomMuscles(name: String, gear: String, muscles: MuscleSelection) {
        viewModelScope.launch { repo.setCustomMuscles(name, gear, muscles) }
    }

    /** Por id de ejercicio, la última nota que tuvo en un día anterior (solo en los días). */
    open val pastNotes: StateFlow<Map<Long, PastNote>> = MutableStateFlow(emptyMap())

    /** Id de la hoja donde escribir (un día se crea al añadirle el primer ejercicio). */
    protected abstract suspend fun sheetIdForWrite(): Long

    /** Valores de la última vez que se hizo el ejercicio, si tiene sentido. */
    protected open suspend fun lastTimeFor(exercise: Exercise, setIndex: Int): WorkSet? = null

    fun toggleExpanded(exerciseId: Long) {
        _expanded.update { if (exerciseId in it) it - exerciseId else it + exerciseId }
    }

    /** Al abrir una hoja, despliega el primer ejercicio sin terminar (como en el diseño). */
    fun expandFirstIfNone(exercises: List<Exercise>) {
        if (exercises.none { it.id in _expanded.value }) {
            val first = exercises.firstOrNull { !it.allDone } ?: return
            _expanded.update { it + first.id }
        }
    }

    fun addExercise(name: String, gear: String, kind: Int) {
        viewModelScope.launch {
            val id = repo.addExercise(sheetIdForWrite(), name, gear, kind)
            _expanded.update { it + id }
        }
    }

    fun editExercise(id: Long, name: String, gear: String, kind: Int) {
        viewModelScope.launch { repo.editExercise(id, name, gear, kind) }
    }

    fun deleteExercise(id: Long) {
        viewModelScope.launch { repo.deleteExercise(id) }
    }

    /** Guarda el nuevo orden de los ejercicios tras arrastrar uno. */
    fun reorder(orderedIds: List<Long>) {
        viewModelScope.launch { repo.reorderExercises(orderedIds) }
    }

    fun setExerciseNote(exerciseId: Long, note: String) {
        viewModelScope.launch { repo.setExerciseNote(exerciseId, note) }
    }

    /** Nota del día o de la plantilla. */
    fun setSheetNote(note: String) {
        viewModelScope.launch { repo.setSheetNote(sheetIdForWrite(), note) }
    }

    fun addSet(exerciseId: Long) {
        viewModelScope.launch { repo.addSet(exerciseId) }
    }

    fun toggleSet(set: WorkSet) {
        viewModelScope.launch { repo.setDone(set.id, !set.done) }
    }

    fun toggleExercise(exercise: Exercise) {
        viewModelScope.launch { repo.setExerciseDone(exercise.id, !exercise.allDone) }
    }

    /** Minutos de un ejercicio de cardio. */
    fun setMinutes(exercise: Exercise, minutes: Int) {
        val set = exercise.sets.firstOrNull() ?: return
        viewModelScope.launch { repo.setMinutes(set.id, minutes) }
    }

    fun startEdit(exercise: Exercise, setIndex: Int, field: EditField) {
        val target = SetEditTarget(exercise.id, setIndex, field)
        _editing.value = target
        viewModelScope.launch {
            val last = lastTimeFor(exercise, setIndex) ?: return@launch
            _editing.update { if (it == target) it.copy(lastTime = last) else it }
        }
    }

    fun dismissEdit() {
        _editing.value = null
    }

    /**
     * Guarda la serie. Con [applyToAll] copia a las demás series el valor que se estaba viendo
     * ([activeField]) y lo que haya cambiado, pero no el resto: así cambiar solo el peso
     * no pisa las repeticiones de una pirámide.
     */
    fun saveSet(
        exerciseId: Long,
        set: WorkSet,
        reps: Int,
        weight: Double,
        activeField: EditField,
        applyToAll: Boolean,
    ) {
        _editing.value = null
        viewModelScope.launch {
            repo.updateSet(set.id, reps, weight)
            if (applyToAll) {
                repo.applyToAllSets(
                    exerciseId,
                    reps = reps.takeIf { activeField == EditField.REPS || it != set.reps },
                    weight = weight.takeIf { activeField == EditField.WEIGHT || it != set.weight },
                )
            }
        }
    }

    fun deleteSet(setId: Long) {
        _editing.value = null
        viewModelScope.launch { repo.deleteSet(setId) }
    }

    fun duplicateSet(exerciseId: Long, setId: Long) {
        viewModelScope.launch { repo.duplicateSet(exerciseId, setId) }
    }
}
