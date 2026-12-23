package com.example.gymtracker.data

import com.example.gymtracker.data.TestData.cardioExercise
import com.example.gymtracker.data.TestData.day
import com.example.gymtracker.data.TestData.set
import com.example.gymtracker.data.TestData.strength
import com.example.gymtracker.data.TestData.template
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.time.LocalDate

class GymCsvTest {

    private val sample = listOf(
        day(
            "2026-12-21",
            strength("Press banca", set(10, 60.0), set(6, 82.5, done = false), note = "Agarre \"cerrado\"; ojo hombro"),
            cardioExercise("Cinta", 25),
            name = "Empuje",
            note = "Dormí poco\nsegunda línea",
        ),
        day("2026-12-22", name = "Descanso"),
        template("Pierna", strength("Sentadilla", gear = "Barra"), strength("Prensa", set(10, 140.0, done = false), gear = "Máquina"), note = "Calentar"),
    )

    @Test
    fun roundTripKeepsEverything() {
        val back = GymCsv.read(GymCsv.write(sample))
        assertEquals(sample, back)
    }

    @Test
    fun writesSemicolonsCommaDecimalsAndBomForExcel() {
        val text = GymCsv.write(sample)
        assertTrue(text.startsWith("\uFEFFHoja;Tipo;Fecha;Nombre"))
        assertTrue(text.contains(";6;82,5;;No;;\r\n"))
        assertTrue(text.contains("\"Agarre \"\"cerrado\"\"; ojo hombro\""))
    }

    @Test
    fun readsWhatExcelSavesBack() {
        // Excel en español cambia la fecha a dd/mm/aaaa y quita las comillas que no hacen falta.
        val text = """
            Hoja;Tipo;Fecha;Nombre;Color;Nota general;Ejercicio nº;Ejercicio;Tipo de ejercicio;Material;Nota del ejercicio;Serie;Repeticiones;Peso (kg);Minutos;Hecha
            1;Día;21/12/2026;Empuje;#FF6B61;;1;Press banca;Fuerza;Barra;;1;8;77,5;;Sí
            1;Día;21/12/2026;Empuje;#FF6B61;;1;Press banca;Fuerza;Barra;;2;8;77,5;;no
            2;Plantilla;;Cardio;;;1;Bici;Cardio;;;1;;;40;
        """.trimIndent()
        val sheets = GymCsv.read(text)
        assertEquals(LocalDate.of(2026, 12, 21), sheets[0].date)
        assertEquals(listOf(WorkSet(0, 8, 77.5, true), WorkSet(0, 8, 77.5, false)), sheets[0].exercises[0].sets)
        assertTrue(sheets[1].isTemplate) // "Plantilla": archivo de antes de llamarlas rutinas
        assertEquals(SheetColors.GREY, sheets[1].colorArgb)
        assertEquals(40, sheets[1].exercises[0].minutes)
        assertTrue(sheets[1].exercises[0].isCardio)
    }

    @Test
    fun readsCommaSeparatedFilesWithoutOptionalColumns() {
        // Así lo guardaría un Excel en inglés, y sin las columnas que no son imprescindibles.
        val parsed = GymCsv.read(
            "Hoja,Tipo,Fecha,Nombre,Ejercicio nº,Ejercicio,Serie,Repeticiones,Peso (kg),Hecha\n" +
                "1,Día,2026-12-21,Empuje,1,Curl,1,12,14.5,Sí\n",
        )
        assertEquals(14.5, parsed[0].exercises[0].sets[0].weight, 0.0)
    }

    @Test
    fun decodesUtf8AndWindows1252() {
        val text = "Hoja;Nombre\n1;Jalón\n"
        assertEquals(text, GymCsv.decode(("\uFEFF" + text).toByteArray(Charsets.UTF_8)))
        assertEquals(text, GymCsv.decode(text.toByteArray(Charsets.UTF_8)))
        assertEquals(text, GymCsv.decode(text.toByteArray(charset("windows-1252"))))
    }

    @Test
    fun rejectsFilesThatAreNotOurs() {
        assertImportError("Hoja") { GymCsv.read("Nombre;Peso\nPress;80\n") }
        assertImportError("vacío") { GymCsv.read("") }
    }

    @Test
    fun reportsTheLineOfABadValue() {
        val text = GymCsv.write(sample).replaceFirst(";10;60;", ";diez;60;")
        assertImportError("Línea 2") { GymCsv.read(text) }
    }

    @Test
    fun rejectsTwoDaysWithTheSameDate() {
        val twice = listOf(day("2026-12-21", name = "A"), day("2026-12-21", name = "B"))
        assertImportError("21/12/2026") { GymCsv.read(GymCsv.write(twice)) }
    }

    private fun assertImportError(contains: String, block: () -> Unit) {
        try {
            block()
            fail("Debería haber fallado")
        } catch (e: ImportException) {
            assertTrue("«${e.message}» debería contener «$contains»", e.message!!.contains(contains))
        }
    }

    @Test
    fun customMusclesTravelWithTheFile() {
        val muscles = mapOf(
            exerciseKey("Sentadilla", "Barra") to MuscleSelection(setOf(Muscle.CUADRICEPS), setOf(Muscle.GLUTEOS, Muscle.ADUCTORES)),
        )
        val text = GymCsv.write(sample, muscles)
        assertTrue(text.contains(";Cuádriceps;Glúteos, Aductores\r\n"))
        val back = GymCsv.readAll(text)
        assertEquals(sample, back.sheets)
        assertEquals(muscles, back.muscles)
    }

    @Test
    fun filesWithoutMuscleColumnsStillImport() {
        // Un archivo exportado antes de que existieran las columnas de músculos.
        val lines = GymCsv.write(sample).split("\r\n").filter { it.isNotEmpty() }
            .map { it.removeSuffix(";;").replace(";Músculos principales;Músculos secundarios", "") }
        val back = GymCsv.readAll(lines.joinToString("\r\n"))
        assertEquals(sample, back.sheets)
        assertTrue(back.muscles.isEmpty())
    }
}
