package com.example.gymtracker.ui

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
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
    if (names.isEmpty()) return "Sin ejercicios todavía"
    val list = names.mapIndexed { i, n -> if (i == 0) n else n.replaceFirstChar { it.lowercase(Spanish) } }
    return when {
        list.size == 1 -> list[0]
        list.size <= 3 -> list.dropLast(1).joinToString(", ") + " y " + list.last()
        else -> "${list[0]}, ${list[1]} y ${list.size - 2} más"
    }
}

fun seriesText(n: Int): String = if (n == 1) "1 serie" else "$n series"
fun exercisesText(n: Int): String = if (n == 1) "1 ejercicio" else "$n ejercicios"
