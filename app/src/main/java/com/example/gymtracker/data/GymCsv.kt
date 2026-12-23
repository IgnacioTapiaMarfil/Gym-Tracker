package com.example.gymtracker.data

import java.math.BigDecimal
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.CodingErrorAction
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

/** El archivo no se puede importar; el mensaje está pensado para enseñarlo tal cual. */
class ImportException(message: String) : Exception(message)

/**
 * Exportar e importar todos los datos en un CSV que abre Excel.
 *
 * Una fila por serie, con los datos del día y del ejercicio repetidos en cada fila para poder filtrar
 * en Excel. "Hoja" numera cada día o plantilla del archivo y "Ejercicio nº" el orden del ejercicio
 * dentro de ella: al importar se agrupa todo con esos dos números. Un día sin ejercicios o un ejercicio
 * sin series ocupan una fila con esas columnas vacías.
 *
 * Se escribe con ";" y coma decimal, que es lo que espera Excel en español. Al leer también se aceptan
 * "," como separador, punto decimal, fechas dd/mm/aaaa y archivos guardados en ANSI (Windows-1252).
 */
object GymCsv {
    private const val SHEET = "Hoja"
    private const val TYPE = "Tipo"
    private const val DATE = "Fecha"
    private const val NAME = "Nombre"
    private const val COLOR = "Color"
    private const val SHEET_NOTE = "Nota general"
    private const val EX_NUMBER = "Ejercicio nº"
    private const val EXERCISE = "Ejercicio"
    private const val EX_KIND = "Tipo de ejercicio"
    private const val GEAR = "Material"
    private const val EX_NOTE = "Nota del ejercicio"
    private const val SET_NUMBER = "Serie"
    private const val REPS = "Repeticiones"
    private const val WEIGHT = "Peso (kg)"
    private const val MINUTES = "Minutos"
    private const val DONE = "Hecha"
    private const val MUSCLES_P = "Músculos principales"
    private const val MUSCLES_S = "Músculos secundarios"

    private val COLUMNS = listOf(
        SHEET, TYPE, DATE, NAME, COLOR, SHEET_NOTE,
        EX_NUMBER, EXERCISE, EX_KIND, GEAR, EX_NOTE,
        SET_NUMBER, REPS, WEIGHT, MINUTES, DONE, MUSCLES_P, MUSCLES_S,
    )
    private val REQUIRED = listOf(SHEET, TYPE, DATE, NAME, EX_NUMBER, EXERCISE, SET_NUMBER, REPS, WEIGHT)

    private const val DAY = "Día"
    private const val TEMPLATE = "Rutina"
    private const val STRENGTH = "Fuerza"
    private const val CARDIO = "Cardio"
    private const val YES = "Sí"
    private const val NO = "No"

    private val displayDate = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private val dateFormats = listOf(
        DateTimeFormatter.ISO_LOCAL_DATE,
        DateTimeFormatter.ofPattern("d/M/uuuu"),
        DateTimeFormatter.ofPattern("d-M-uuuu"),
        DateTimeFormatter.ofPattern("d/M/uu"),
    )

    // ---------------------------------------------------------------- escribir

    fun write(sheets: List<Sheet>, muscles: Map<String, MuscleSelection> = emptyMap()): String {
        val out = StringBuilder("\uFEFF")
        out.appendRow(COLUMNS)
        sheets.forEachIndexed { i, sheet ->
            val sheetCells = listOf(
                (i + 1).toString(),
                if (sheet.isTemplate) TEMPLATE else DAY,
                if (sheet.isTemplate) "" else sheet.date?.toString().orEmpty(),
                sheet.name,
                colorText(sheet.colorArgb),
                sheet.note,
            )
            if (sheet.exercises.isEmpty()) out.appendRow(sheetCells + List(12) { "" })
            sheet.exercises.forEachIndexed { j, e ->
                val exerciseCells = listOf((j + 1).toString(), e.name, if (e.isCardio) CARDIO else STRENGTH, e.gear, e.note)
                val own = muscles[exerciseKey(e.name, e.gear)]
                val muscleCells = listOf(own?.primary, own?.secondary).map { m -> m?.sortedBy { it.ordinal }?.joinToString(", ") { it.label }.orEmpty() }
                if (e.sets.isEmpty()) out.appendRow(sheetCells + exerciseCells + List(5) { "" } + muscleCells)
                e.sets.forEachIndexed { k, s ->
                    val done = if (sheet.isTemplate) "" else if (s.done) YES else NO
                    val setCells = if (e.isCardio) {
                        listOf((k + 1).toString(), "", "", s.minutes.toString(), done)
                    } else {
                        listOf((k + 1).toString(), s.reps.toString(), decimalText(s.weight), "", done)
                    }
                    out.appendRow(sheetCells + exerciseCells + setCells + muscleCells)
                }
            }
        }
        return out.toString()
    }

    private fun StringBuilder.appendRow(cells: List<String>) {
        cells.joinTo(this, ";") { escape(it) }
        append("\r\n")
    }

    private fun escape(cell: String): String {
        val text = cell.replace("\r\n", "\n").replace('\r', '\n')
        val needsQuotes = text.any { it == ';' || it == '"' || it == '\n' } ||
            text != text.trim()
        return if (needsQuotes) "\"" + text.replace("\"", "\"\"") + "\"" else text
    }

    /** 82.5 -> "82,5"; 80.0 -> "80". */
    private fun decimalText(value: Double): String =
        BigDecimal.valueOf(value).stripTrailingZeros().toPlainString().replace('.', ',')

    private fun colorText(argb: Long): String = "#%06X".format(argb and 0xFFFFFF)

    // ---------------------------------------------------------------- leer

    /** Los bytes del archivo como texto: UTF-8 (con o sin BOM) o, si no lo es, Windows-1252. */
    fun decode(bytes: ByteArray): String {
        val utf8 = Charsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
        val text = try {
            utf8.decode(ByteBuffer.wrap(bytes)).toString()
        } catch (_: CharacterCodingException) {
            String(bytes, charset("windows-1252"))
        }
        return text.removePrefix("\uFEFF")
    }

    private class Row(val line: Int, val cells: List<String>)

    private class SheetDraft(val number: Int, val isTemplate: Boolean, val date: LocalDate?, val name: String, val color: Long, val note: String) {
        val exercises = sortedMapOf<Int, ExerciseDraft>()
    }

    private class ExerciseDraft(val name: String, val isCardio: Boolean, val gear: String, val note: String) {
        val sets = sortedMapOf<Int, WorkSet>()
    }

    /** Lo que trae un archivo: los días y rutinas, y los músculos de los ejercicios propios. */
    data class Content(val sheets: List<Sheet>, val muscles: Map<String, MuscleSelection>)

    /** Lee un archivo exportado. Lanza [ImportException] si algo no cuadra, sin importar nada a medias. */
    fun read(text: String): List<Sheet> = readAll(text).sheets

    /** Como [read], con los músculos de los ejercicios propios (archivos antiguos no los traen). */
    fun readAll(text: String): Content {
        val clean = text.removePrefix("\uFEFF")
        val headerLine = clean.substringBefore('\n')
        val separator = if (headerLine.count { it == ',' } > headerLine.count { it == ';' }) ',' else ';'
        val rows = parse(clean, separator)
        if (rows.isEmpty()) throw ImportException("El archivo está vacío.")

        val header = rows.first().cells.map { it.trim() }
        val index = COLUMNS.associateWith { header.indexOf(it) }
        REQUIRED.firstOrNull { index.getValue(it) < 0 }?.let {
            throw ImportException("Este archivo no es una exportación de GymTracker: falta la columna «$it».")
        }

        val sheets = sortedMapOf<Int, SheetDraft>()
        val muscles = mutableMapOf<String, MuscleSelection>()
        for (row in rows.drop(1)) {
            fun cell(column: String): String = index.getValue(column).let { i -> if (i < 0) "" else row.cells.getOrElse(i) { "" } }
            fun fail(message: String): Nothing = throw ImportException("Línea ${row.line}: $message")
            fun number(column: String): Double {
                val raw = cell(column).trim()
                if (raw.isEmpty()) return 0.0
                return raw.replace(',', '.').toDoubleOrNull() ?: fail("«$raw» no es un número válido en «$column».")
            }
            fun position(column: String): Int? {
                val raw = cell(column).trim()
                if (raw.isEmpty()) return null
                val n = number(column)
                if (n < 1 || n % 1.0 != 0.0) fail("«$raw» no es válido en «$column».")
                return n.toInt()
            }

            val sheetNumber = position(SHEET) ?: fail("falta el número de «$SHEET».")
            val sheet = sheets.getOrPut(sheetNumber) {
                val isTemplate = when (searchKey(cell(TYPE))) {
                    "dia" -> false
                    "rutina", "plantilla" -> true // "Plantilla": archivos exportados antes del cambio de nombre
                    else -> fail("«${cell(TYPE)}» en «$TYPE» debería ser «$DAY» o «$TEMPLATE».")
                }
                val date = if (isTemplate) null else parseDate(cell(DATE)) ?: fail("«${cell(DATE)}» no es una fecha válida.")
                SheetDraft(sheetNumber, isTemplate, date, cell(NAME).trim(), parseColor(cell(COLOR)), cell(SHEET_NOTE).trim())
            }

            val exerciseNumber = position(EX_NUMBER) ?: continue
            val exercise = sheet.exercises.getOrPut(exerciseNumber) {
                val isCardio = searchKey(cell(EX_KIND)) == "cardio"
                ExerciseDraft(cell(EXERCISE).trim(), isCardio, if (isCardio) "" else cell(GEAR).trim(), cell(EX_NOTE).trim())
            }
            val own = MuscleSelection(MuscleSelection.parseLabels(cell(MUSCLES_P)), MuscleSelection.parseLabels(cell(MUSCLES_S)))
            if (!own.isEmpty) muscles[exerciseKey(exercise.name, exercise.gear)] = own

            val setNumber = position(SET_NUMBER) ?: continue
            if (setNumber in exercise.sets) fail("la serie $setNumber de «${exercise.name}» está repetida.")
            exercise.sets[setNumber] = WorkSet(
                id = 0,
                reps = number(REPS).toInt(),
                weight = number(WEIGHT),
                done = !sheet.isTemplate && isYes(cell(DONE)),
                minutes = number(MINUTES).toInt(),
            )
        }

        sheets.values.filter { !it.isTemplate }.groupBy { it.date }.values.firstOrNull { it.size > 1 }?.let { same ->
            throw ImportException(
                "Hay más de un día con la fecha ${same.first().date!!.format(displayDate)} " +
                    "(hojas ${same.joinToString(" y ") { it.number.toString() }}).",
            )
        }

        val result = sheets.values.map { s ->
            Sheet(
                id = 0,
                isTemplate = s.isTemplate,
                date = s.date,
                name = s.name,
                colorArgb = s.color,
                note = s.note,
                exercises = s.exercises.values.map { e ->
                    Exercise(
                        id = 0,
                        name = e.name,
                        gear = e.gear,
                        sets = e.sets.values.toList(),
                        kind = if (e.isCardio) ExerciseKind.CARDIO else ExerciseKind.STRENGTH,
                        note = e.note,
                    )
                },
            )
        }
        return Content(result, muscles)
    }

    /** Separa el texto en filas y celdas, con celdas entre comillas que pueden tener saltos de línea. */
    private fun parse(text: String, separator: Char): List<Row> {
        val rows = mutableListOf<Row>()
        var cells = mutableListOf<String>()
        val cell = StringBuilder()
        var inQuotes = false
        var line = 1
        var rowStart = 1
        var i = 0
        while (i < text.length) {
            val c = text[i]
            when {
                c == '\r' -> Unit
                inQuotes && c == '"' && text.getOrNull(i + 1) == '"' -> { cell.append('"'); i++ }
                c == '"' -> inQuotes = !inQuotes
                inQuotes -> { if (c == '\n') line++; cell.append(c) }
                c == separator -> { cells += cell.toString(); cell.clear() }
                c == '\n' -> {
                    cells += cell.toString(); cell.clear()
                    rows += Row(rowStart, cells)
                    cells = mutableListOf()
                    line++
                    rowStart = line
                }
                else -> cell.append(c)
            }
            i++
        }
        if (cell.isNotEmpty() || cells.isNotEmpty()) {
            cells += cell.toString()
            rows += Row(rowStart, cells)
        }
        return rows.filter { r -> r.cells.any { it.isNotBlank() } }
    }

    private fun parseDate(text: String): LocalDate? {
        val t = text.trim()
        for (format in dateFormats) {
            try {
                return LocalDate.parse(t, format)
            } catch (_: DateTimeParseException) {
            }
        }
        return null
    }

    private fun parseColor(text: String): Long {
        val hex = text.trim().removePrefix("#")
        val value = hex.toLongOrNull(16) ?: return SheetColors.GREY
        return when (hex.length) {
            6 -> 0xFF000000 or value
            8 -> value
            else -> SheetColors.GREY
        }
    }

    private fun isYes(text: String): Boolean =
        searchKey(text) in setOf("si", "s", "yes", "y", "1", "true", "x", "verdadero")
}
