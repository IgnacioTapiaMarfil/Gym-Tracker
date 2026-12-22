package com.example.gymtracker.data

import java.time.LocalDate
import java.time.YearMonth

// Cálculos del historial de un ejercicio y del resumen por periodos.
// Solo cuentan las series marcadas como hechas, igual que el calendario.

enum class MarkKind { WEIGHT, REPS, MINUTES }

/**
 * La "marca" de un ejercicio en un día, que es lo que se compara para ver si subes o bajas:
 * el peso más alto (con sus repeticiones), las repeticiones si es sin peso, o los minutos de cardio.
 * Una marca con peso siempre gana a una sin peso.
 */
data class Mark(val kind: MarkKind, val value: Double, val reps: Int = 0) : Comparable<Mark> {
    override fun compareTo(other: Mark): Int =
        compareValuesBy(this, other, { it.kind == MarkKind.WEIGHT }, { it.value }, { it.reps })
}

/** La marca de unas series ya hechas, o null si no hay ninguna. */
fun markOf(isCardio: Boolean, sets: List<WorkSet>): Mark? {
    if (sets.isEmpty()) return null
    if (isCardio) return Mark(MarkKind.MINUTES, sets.sumOf { it.minutes }.toDouble())
    val heaviest = sets.maxOf { it.weight }
    return if (heaviest > 0) {
        Mark(MarkKind.WEIGHT, heaviest, sets.filter { it.weight == heaviest }.maxOf { it.reps })
    } else {
        Mark(MarkKind.REPS, sets.maxOf { it.reps }.toDouble())
    }
}

/** Un día en que se hizo un ejercicio: solo sus series hechas. */
data class Session(
    val date: LocalDate,
    val dayName: String,
    /** El nombre tal como se escribió ese día. */
    val name: String,
    val gear: String,
    val isCardio: Boolean,
    val sets: List<WorkSet>,
    val note: String,
) {
    val mark: Mark = markOf(isCardio, sets) ?: Mark(MarkKind.REPS, 0.0)
}

/**
 * Cada ejercicio (por [exerciseKey]: nombre y material) con los días en que se hizo, del más antiguo al más reciente.
 * Si un ejercicio aparece dos veces el mismo día, cuenta como una sola vez.
 */
fun sessionsByExercise(days: List<Sheet>): Map<String, List<Session>> {
    val result = LinkedHashMap<String, MutableList<Session>>()
    for (day in days.filter { !it.isTemplate && it.date != null }.sortedBy { it.date }) {
        day.exercises.groupBy { exerciseKey(it.name, it.gear) }.forEach { (key, same) ->
            val done = same.flatMap { e -> e.sets.filter { it.done } }
            if (done.isEmpty()) return@forEach
            val first = same.first()
            result.getOrPut(key) { mutableListOf() } += Session(
                date = day.date!!,
                dayName = day.name,
                name = first.name.trim(),
                gear = first.gear,
                isCardio = first.isCardio,
                sets = done,
                note = same.map { it.note.trim() }.filter { it.isNotEmpty() }.joinToString("\n"),
            )
        }
    }
    return result
}

/** Historial de un ejercicio (nombre y material), del día más reciente al más antiguo. */
fun historyOf(days: List<Sheet>, name: String, gear: String): List<Session> =
    sessionsByExercise(days)[exerciseKey(name, gear)].orEmpty().reversed()

sealed interface Period {
    data class Month(val month: YearMonth) : Period
    data class Year(val year: Int) : Period
    data object All : Period
}

fun Period.contains(date: LocalDate): Boolean = when (this) {
    is Period.Month -> YearMonth.from(date) == month
    is Period.Year -> date.year == year
    Period.All -> true
}

/** El periodo con el que se compara: el mes o el año anterior. "Todo" no tiene. */
fun Period.previous(): Period? = when (this) {
    is Period.Month -> Period.Month(month.minusMonths(1))
    is Period.Year -> Period.Year(year - 1)
    Period.All -> null
}

/** Subida o bajada de un ejercicio respecto al periodo anterior (o, en "Todo", desde la primera vez). */
sealed interface Change {
    /** No hay con qué comparar: una sola vez en "Todo", o marcas que no se pueden comparar (con y sin peso). */
    data object None : Change
    /** No se hizo en el periodo anterior. */
    data object NotBefore : Change
    /** Diferencia de la mejor marca, en kilos, repeticiones o minutos según [kind]. */
    data class Delta(val amount: Double, val kind: MarkKind) : Change
}

data class ExerciseSummary(
    val name: String,
    val gear: String,
    val isCardio: Boolean,
    /** Días en que se hizo. */
    val times: Int,
    val sets: Int,
    val reps: Int,
    val minutes: Int,
    val best: Mark,
    val change: Change,
)

data class PeriodSummary(
    val trainedDays: Int,
    /** Días entrenados en el periodo anterior; null en "Todo". */
    val previousTrainedDays: Int?,
    /** Series de fuerza hechas (el cardio no cuenta). */
    val doneSets: Int,
    /** Suma de repeticiones × peso de las series hechas. */
    val volumeKg: Double,
    val cardioMinutes: Int,
    /** El ejercicio más hecho primero. */
    val exercises: List<ExerciseSummary>,
)

fun summarize(days: List<Sheet>, period: Period): PeriodSummary {
    val previous = period.previous()
    val realDays = days.filter { !it.isTemplate && it.date != null }
    val trainedDates = realDays.filter { it.doneSets > 0 }.map { it.date!! }

    val exercises = sessionsByExercise(realDays).values.mapNotNull { all ->
        val inPeriod = all.filter { period.contains(it.date) }
        if (inPeriod.isEmpty()) return@mapNotNull null
        val best = inPeriod.maxOf { it.mark }
        val change = if (previous == null) {
            val first = all.first().mark
            if (all.size < 2 || first.kind != best.kind) Change.None
            else Change.Delta(best.value - first.value, best.kind)
        } else {
            val before = all.filter { previous.contains(it.date) }.maxOfOrNull { it.mark }
            when {
                before == null -> Change.NotBefore
                before.kind != best.kind -> Change.None
                else -> Change.Delta(best.value - before.value, best.kind)
            }
        }
        val latest = inPeriod.last()
        ExerciseSummary(
            name = latest.name,
            gear = latest.gear,
            isCardio = latest.isCardio,
            times = inPeriod.size,
            sets = if (latest.isCardio) 0 else inPeriod.sumOf { it.sets.size },
            reps = if (latest.isCardio) 0 else inPeriod.sumOf { s -> s.sets.sumOf { it.reps } },
            minutes = if (latest.isCardio) inPeriod.sumOf { s -> s.sets.sumOf { it.minutes } } else 0,
            best = best,
            change = change,
        )
    }.sortedWith(compareByDescending<ExerciseSummary> { it.times }.thenBy { it.name.lowercase() })

    val doneInPeriod = realDays
        .filter { period.contains(it.date!!) }
        .flatMap { it.exercises }
        .map { e -> e to e.sets.filter { it.done } }

    return PeriodSummary(
        trainedDays = trainedDates.count { period.contains(it) },
        previousTrainedDays = previous?.let { p -> trainedDates.count { p.contains(it) } },
        doneSets = doneInPeriod.filter { !it.first.isCardio }.sumOf { it.second.size },
        volumeKg = doneInPeriod.filter { !it.first.isCardio }.sumOf { (_, sets) -> sets.sumOf { it.reps * it.weight } },
        cardioMinutes = doneInPeriod.filter { it.first.isCardio }.sumOf { (_, sets) -> sets.sumOf { it.minutes } },
        exercises = exercises,
    )
}
