package com.example.gymtracker.ui

import com.example.gymtracker.data.Mark
import com.example.gymtracker.data.MarkKind
import com.example.gymtracker.data.WorkSet
import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

val Spanish: Locale = Locale.forLanguageTag("es-ES")

private val dayTitleFormat = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", Spanish)
private val dayShortFormat = DateTimeFormatter.ofPattern("EEEE d", Spanish)
private val monthFormat = DateTimeFormatter.ofPattern("MMMM yyyy", Spanish)

fun String.capitalizeFirst(): String = replaceFirstChar { if (it.isLowerCase()) it.titlecase(Spanish) else it.toString() }

/** "Domingo 20 de diciembre" */
fun dayTitle(date: LocalDate): String = date.format(dayTitleFormat).capitalizeFirst()

/** "Martes 22" */
fun dayShort(date: LocalDate): String = date.format(dayShortFormat).capitalizeFirst()

/** "Diciembre 2026" */
fun monthTitle(month: YearMonth): String = month.format(monthFormat).capitalizeFirst()

/** 80.0 -> "80", 77.5 -> "77,5" (coma decimal, como en España). */
fun formatKg(kg: Double): String {
    val rounded = (kg * 100).roundToLong() / 100.0
    return if (rounded % 1.0 == 0.0) rounded.toLong().toString() else rounded.toString().replace('.', ',')
}

fun parseNumber(text: String): Double = text.replace(',', '.').toDoubleOrNull() ?: 0.0

/** "60–80", o "80" si todos son iguales. */
fun <T : Comparable<T>> rangeText(values: List<T>, format: (T) -> String): String {
    if (values.isEmpty()) return "–"
    val lo = values.min()
    val hi = values.max()
    return if (lo == hi) format(lo) else format(lo) + "–" + format(hi)
}

/** "Press banca, press militar y 3 más" */
fun exerciseSummary(names: List<String>): String {
    if (names.isEmpty()) return "Sin ejercicios"
    val list = names.mapIndexed { i, n -> if (i == 0) n else n.replaceFirstChar { it.lowercase(Spanish) } }
    return when {
        list.size == 1 -> list[0]
        list.size <= 3 -> list.dropLast(1).joinToString(", ") + " y " + list.last()
        else -> "${list[0]}, ${list[1]} y ${list.size - 2} más"
    }
}

fun seriesText(n: Int): String = if (n == 1) "1 serie" else "$n series"
fun exercisesText(n: Int): String = if (n == 1) "1 ejercicio" else "$n ejercicios"
fun timesText(n: Int): String = if (n == 1) "1 vez" else "$n veces"
fun repsText(n: Int): String = if (n == 1) "1 rep" else "$n reps"
fun daysText(n: Int): String = if (n == 1) "1 día" else "$n días"

private val shortDateFormat = DateTimeFormatter.ofPattern("d MMM", Spanish)
private val shortDateYearFormat = DateTimeFormatter.ofPattern("d MMM yyyy", Spanish)
private val monthNameFormat = DateTimeFormatter.ofPattern("MMMM", Spanish)

/** "14 dic", o "14 dic 2025" si no es de este año. */
fun shortDate(date: LocalDate): String =
    date.format(if (date.year == LocalDate.now().year) shortDateFormat else shortDateYearFormat).replace(".", "")

/** "noviembre" */
fun monthName(month: YearMonth): String = month.format(monthNameFormat)

/** "12.340" */
fun formatInt(n: Long): String = NumberFormat.getIntegerInstance(Spanish).format(n)

/** "85 kg × 6", "12 reps", "30 min". */
fun formatMark(mark: Mark): String = when (mark.kind) {
    MarkKind.WEIGHT -> "${formatKg(mark.value)} kg × ${mark.reps}"
    MarkKind.REPS -> repsText(mark.value.toInt())
    MarkKind.MINUTES -> "${mark.value.toInt()} min"
}

/** "+5 kg", "−2,5 kg", "+2 reps", "+10 min". */
fun formatDelta(amount: Double, kind: MarkKind): String {
    val sign = if (amount >= 0) "+" else "−"
    val size = abs(amount)
    return sign + when (kind) {
        MarkKind.WEIGHT -> "${formatKg(size)} kg"
        MarkKind.REPS -> repsText(size.toInt())
        MarkKind.MINUTES -> "${size.toInt()} min"
    }
}

/**
 * Las series hechas de un día, en corto y juntando las iguales seguidas:
 * "3×12 con 15 kg", "10 con 60 kg · 2×8 con 70 kg", "12 · 10 · 8 reps" o "25 min".
 */
fun setsLine(isCardio: Boolean, sets: List<WorkSet>): String {
    if (isCardio) return "${sets.sumOf { it.minutes }} min"
    val groups = mutableListOf<Pair<Int, WorkSet>>()
    for (s in sets) {
        val last = groups.lastOrNull()
        if (last != null && last.second.reps == s.reps && last.second.weight == s.weight) {
            groups[groups.lastIndex] = last.first + 1 to last.second
        } else {
            groups += 1 to s
        }
    }
    val line = groups.joinToString(" · ") { (count, s) ->
        val reps = if (count > 1) "$count×${s.reps}" else "${s.reps}"
        if (s.weight > 0) "$reps con ${formatKg(s.weight)} kg" else reps
    }
    return if (sets.all { it.weight == 0.0 }) "$line reps" else line
}

/** "hoy", "ayer", "hace 5 días", o la fecha corta a partir de 30 días. */
fun agoText(date: LocalDate, today: LocalDate = LocalDate.now()): String {
    val days = java.time.temporal.ChronoUnit.DAYS.between(date, today)
    return when {
        days <= 0L -> "hoy"
        days == 1L -> "ayer"
        days < 30L -> "hace $days días"
        else -> shortDate(date)
    }
}
