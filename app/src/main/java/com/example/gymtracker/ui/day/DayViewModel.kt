package com.example.gymtracker.ui.day

import androidx.lifecycle.viewModelScope
import com.example.gymtracker.data.Exercise
import com.example.gymtracker.data.GymRepository
import com.example.gymtracker.data.PastNote
import com.example.gymtracker.data.Sheet
import com.example.gymtracker.data.WorkSet
import com.example.gymtracker.ui.sheet.SheetEditorViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class DayUi(
    val date: LocalDate,
    val sheet: Sheet?,
    val loading: Boolean,
)

@OptIn(ExperimentalCoroutinesApi::class)
class DayViewModel(
    repo: GymRepository,
    initialDate: LocalDate,
    templateToApply: Long?,
) : SheetEditorViewModel(repo) {

    private val date = MutableStateFlow(initialDate)

    val ui: StateFlow<DayUi> = date
        .flatMapLatest { d -> repo.observeDay(d).map { DayUi(d, it, loading = false) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DayUi(initialDate, null, loading = true))

    val templates: StateFlow<List<Sheet>> = repo.observeTemplates()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Se vuelve a buscar solo cuando cambia el día o sus ejercicios, no al marcar series. */
    override val pastNotes: StateFlow<Map<Long, PastNote>> = ui
        .map { u -> u.date to u.sheet?.exercises.orEmpty().map { Triple(it.id, it.name, it.gear) } }
        .distinctUntilChanged()
        .mapLatest { (d, exercises) ->
            exercises.mapNotNull { (id, name, gear) -> repo.lastNote(name, gear, before = d)?.let { id to it } }.toMap()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    /** Plantilla elegida para un día que ya tiene ejercicios: hay que preguntar qué hacer. */
    private val _pendingTemplate = MutableStateFlow<Sheet?>(null)
    val pendingTemplate: StateFlow<Sheet?> = _pendingTemplate.asStateFlow()

    /**
     * Días vacíos en los que ya se ha contestado o cerrado "¿Qué rutina vas a hacer hoy?".
     * Si se llega desde "Usar", ese día ya tiene rutina y no se pregunta.
     */
    private val _routineAsked = MutableStateFlow(if (templateToApply != null) setOf(initialDate) else emptySet())
    val routineAsked: StateFlow<Set<LocalDate>> = _routineAsked.asStateFlow()

    fun markRoutineAsked() = _routineAsked.update { it + date.value }

    /** "Nueva rutina" → "Sí, guardar": crea la rutina vacía y el día queda unido a ella. */
    fun startNewRoutine(name: String, color: Long) {
        viewModelScope.launch {
            repo.ensureDaySheet(date.value)
            repo.saveDayAsTemplate(date.value, name, color)
        }
    }

    init {
        // Viene de "Usar" en Plantillas.
        if (templateToApply != null) {
            viewModelScope.launch { repo.getSheet(templateToApply)?.let { chooseTemplate(it) } }
        }
    }

    fun previousDay() = date.update { it.minusDays(1) }
    fun nextDay() = date.update { it.plusDays(1) }
    fun showToday() { date.value = LocalDate.now() }

    fun chooseTemplate(template: Sheet) {
        viewModelScope.launch {
            val day = repo.getDay(date.value)
            if (day == null || day.exercises.isEmpty()) {
                repo.applyTemplate(template.id, date.value, replace = true)
            } else {
                _pendingTemplate.value = template
            }
        }
    }

    fun confirmTemplate(replace: Boolean) {
        val template = _pendingTemplate.value ?: return
        _pendingTemplate.value = null
        viewModelScope.launch { repo.applyTemplate(template.id, date.value, replace) }
    }

    fun cancelTemplate() {
        _pendingTemplate.value = null
    }

    /** Guarda el día como plantilla con ese nombre y color; el día también los toma. */
    fun saveAsTemplate(name: String, color: Long) {
        viewModelScope.launch {
            repo.saveDayAsTemplate(date.value, name, color)
        }
    }

    fun editDay(name: String, color: Long) {
        viewModelScope.launch { repo.editDay(date.value, name, color) }
    }

    override suspend fun sheetIdForWrite(): Long = repo.ensureDaySheet(date.value)

    override suspend fun lastTimeFor(exercise: Exercise, setIndex: Int): WorkSet? =
        repo.lastTime(exercise.name, exercise.gear, setIndex, before = date.value)

    fun updateTemplateFromDay(templateId: Long) {
        viewModelScope.launch { repo.updateTemplateFromDay(date.value, templateId) }
    }

    fun deleteDay() {
        viewModelScope.launch { repo.deleteDay(date.value) }
    }
}
