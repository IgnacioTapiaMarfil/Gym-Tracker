package com.example.gymtracker.ui.progress

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymtracker.data.GymCsv
import com.example.gymtracker.data.MuscleSelection
import com.example.gymtracker.data.GymRepository
import com.example.gymtracker.data.ImportException
import com.example.gymtracker.data.Period
import com.example.gymtracker.data.PeriodSummary
import com.example.gymtracker.data.Sheet
import com.example.gymtracker.data.previous
import com.example.gymtracker.data.summarize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.FileNotFoundException
import java.time.LocalDate
import java.time.YearMonth

enum class PeriodMode(val label: String) { MONTH("Mes"), YEAR("Año"), ALL("Todo") }

val Period.mode: PeriodMode
    get() = when (this) {
        is Period.Month -> PeriodMode.MONTH
        is Period.Year -> PeriodMode.YEAR
        Period.All -> PeriodMode.ALL
    }

/** No se retrocede antes de este año (ni de enero de este año en la vista de mes). */
const val MIN_YEAR = 2000

data class ProgressUi(
    val period: Period,
    val summary: PeriodSummary,
    /** No se retrocede antes de [MIN_YEAR]. */
    val canGoPrevious: Boolean,
    /** No se avanza más allá del mes o año actual. */
    val canGoNext: Boolean,
)

/** Importar en dos pasos: primero se lee y se comprueba el archivo, y luego se pide confirmación. */
sealed interface ImportState {
    data class Confirm(val sheets: List<Sheet>, val muscles: Map<String, MuscleSelection> = emptyMap()) : ImportState {
        val days: Int get() = sheets.count { !it.isTemplate }
        val templates: Int get() = sheets.count { it.isTemplate }
    }
    data class Error(val message: String) : ImportState
}

class ProgressViewModel(private val repo: GymRepository) : ViewModel() {
    private val period = MutableStateFlow<Period>(Period.Month(YearMonth.now()))

    val ui: StateFlow<ProgressUi?> = combine(period, repo.observeAllDays()) { p, days ->
        ProgressUi(p, summarize(days, p), canGoPrevious(p), canGoNext(p))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _import = MutableStateFlow<ImportState?>(null)
    val import: StateFlow<ImportState?> = _import.asStateFlow()

    /** Aviso corto para enseñar una vez ("Datos exportados"). */
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun setMode(mode: PeriodMode) {
        period.value = when (mode) {
            PeriodMode.MONTH -> Period.Month(YearMonth.now())
            PeriodMode.YEAR -> Period.Year(LocalDate.now().year)
            PeriodMode.ALL -> Period.All
        }
    }

    fun previousPeriod() = period.update { if (canGoPrevious(it)) it.previous() ?: it else it }

    fun setYear(year: Int) {
        period.value = Period.Year(year.coerceIn(MIN_YEAR, LocalDate.now().year))
    }

    private fun canGoPrevious(p: Period): Boolean = when (p) {
        is Period.Month -> p.month > YearMonth.of(MIN_YEAR, 1)
        is Period.Year -> p.year > MIN_YEAR
        Period.All -> false
    }

    fun nextPeriod() = period.update {
        if (!canGoNext(it)) it
        else when (it) {
            is Period.Month -> Period.Month(it.month.plusMonths(1))
            is Period.Year -> Period.Year(it.year + 1)
            Period.All -> it
        }
    }

    private fun canGoNext(p: Period): Boolean = when (p) {
        is Period.Month -> p.month < YearMonth.now()
        is Period.Year -> p.year < LocalDate.now().year
        Period.All -> false
    }

    fun export(resolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            _message.value = try {
                val text = GymCsv.write(repo.allSheets(), repo.allCustomMuscles())
                withContext(Dispatchers.IO) {
                    // "wt" vacía el archivo si ya existía; algunos proveedores solo aceptan "w".
                    val stream = try {
                        resolver.openOutputStream(uri, "wt")
                    } catch (_: FileNotFoundException) {
                        resolver.openOutputStream(uri, "w")
                    } ?: error("sin acceso")
                    stream.use { it.write(text.toByteArray(Charsets.UTF_8)) }
                }
                "Datos exportados"
            } catch (_: Exception) {
                "No se pudo guardar el archivo"
            }
        }
    }

    fun readImport(resolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            _import.value = try {
                val bytes = withContext(Dispatchers.IO) {
                    resolver.openInputStream(uri)?.use { it.readBytes() } ?: error("sin acceso")
                }
                val content = withContext(Dispatchers.Default) { GymCsv.readAll(GymCsv.decode(bytes)) }
                val sheets = content.sheets
                if (sheets.isEmpty()) ImportState.Error("El archivo no tiene ningún día ni rutina")
                else ImportState.Confirm(sheets, content.muscles)
            } catch (e: ImportException) {
                ImportState.Error(e.message ?: "El archivo no es válido")
            } catch (_: Exception) {
                ImportState.Error("No se pudo abrir el archivo")
            }
        }
    }

    fun confirmImport() {
        val confirm = _import.value as? ImportState.Confirm ?: return
        _import.value = null
        viewModelScope.launch {
            _message.value = try {
                repo.replaceAll(confirm.sheets, confirm.muscles)
                "Datos importados"
            } catch (_: Exception) {
                "No se pudo importar"
            }
        }
    }

    fun dismissImport() {
        _import.value = null
    }

    fun messageShown() {
        _message.value = null
    }
}
