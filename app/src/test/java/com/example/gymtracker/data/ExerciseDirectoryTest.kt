package com.example.gymtracker.data

import com.example.gymtracker.data.TestData.cardioExercise
import com.example.gymtracker.data.TestData.day
import com.example.gymtracker.data.TestData.set
import com.example.gymtracker.data.TestData.strength
import com.example.gymtracker.ui.agoText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ExerciseDirectoryTest {

    private val days = listOf(
        day("2026-12-01", strength("Press inclinado", set(10, 50.0)), strength("Press banca", set(8, 70.0))),
        day("2026-12-10", strength("press Banca", set(6, 80.0)), cardioExercise("Cinta", 20)),
        day("2026-12-12", strength("Press banca", set(10, 60.0), gear = "Otro"), strength("Mi remo", set(12, 30.0))),
        day("2026-12-13", strength("Fondos", set(12, 0.0), gear = "Peso corporal")),
    )
    private val sections = buildDirectory(sessionsByExercise(days))
    private fun section(title: String) = sections.first { it.title == title }

    @Test
    fun doneExercisesGoFirstInTheirGroupMostRecentFirst() {
        val chest = section("Pecho").entries
        assertEquals(listOf("Fondos", "Press banca", "Press inclinado"), chest.take(3).map { it.name })
        assertEquals(listOf("Peso corporal", "Barra", "Barra"), chest.take(3).map { it.gear })
        assertTrue(chest.take(3).all { it.done })
        assertFalse(chest[3].done)
        assertNull(chest[3].best)
        // El resto sigue en el orden de la lista y no se repite lo ya hecho.
        val rest = chest.drop(3).map { it.name + "|" + it.gear }
        assertEquals(rest.distinct(), rest)
        assertFalse("Press banca|Barra" in rest)
        assertEquals(ExerciseCatalog.all.count { it.group == MuscleGroup.PECHO }, chest.size)
    }

    @Test
    fun ownExercisesAndCardioHaveTheirOwnGroupsAtTheEnd() {
        assertEquals(listOf("Cardio", "Propios"), sections.takeLast(2).map { it.title })
        assertEquals(listOf("Mi remo|Barra", "Press banca|Otro"), section("Propios").entries.map { it.name + "|" + it.gear })
        assertEquals(listOf("Cinta"), section("Cardio").entries.map { it.name })
        assertTrue(section("Cardio").entries.single().isCardio)
    }

    @Test
    fun nameMatchesTheListIgnoringCaseAndBestIsTheHighest() {
        val bench = section("Pecho").entries.first { it.name == "Press banca" && it.gear == "Barra" }
        assertEquals(2, bench.sessions.size)
        assertEquals(Mark(MarkKind.WEIGHT, 80.0, 6), bench.best)
        assertEquals(MarkKind.REPS, section("Pecho").entries.first { it.name == "Fondos" }.best?.kind)
    }

    @Test
    fun emptyGroupsAreLeftOut() {
        val none = buildDirectory(emptyMap())
        assertFalse(none.any { it.title == "Cardio" || it.title == "Propios" })
        assertEquals(MuscleGroup.entries.map { it.label }, none.map { it.title })
    }

    @Test
    fun filterKeepsMatchesAndDropsEmptyGroups() {
        val found = filterDirectory(sections, "remo")
        assertTrue(found.all { s -> s.entries.all { "remo" in searchKey(it.name) || it.catalog?.aliases?.any { a -> "remo" in searchKey(a) } == true } })
        assertTrue(found.any { it.title == "Propios" })
        assertFalse(found.any { it.title == "Cardio" })
        assertEquals(listOf("Cinta"), filterDirectory(sections, "cardio").flatMap { it.entries }.map { it.name })
        assertEquals(sections, filterDirectory(sections, "  "))
    }

    @Test
    fun agoTextSaysTodayYesterdayAndDays() {
        val today = LocalDate.of(2026, 12, 23)
        assertEquals("hoy", agoText(today, today))
        assertEquals("ayer", agoText(today.minusDays(1), today))
        assertEquals("hace 5 días", agoText(today.minusDays(5), today))
        assertEquals("23 oct", agoText(LocalDate.of(2026, 10, 23), today))
    }

    @Test
    fun sessionsForJoinsOtherNamesOfTheSameListExercise() {
        val withAlias = days + day("2026-12-20", strength("Dips", set(10, 0.0), gear = "Peso corporal"))
        val all = sessionsByExercise(withAlias)
        assertEquals(2, sessionsFor("fondos", "Peso corporal", all).size)
        assertEquals(1, sessionsFor("Mi remo", "Barra", all).size)
        assertEquals(1, sessionsFor("Press banca", "Otro", all).size)
        assertTrue(sessionsFor("Nada", "Barra", all).isEmpty())
    }
}
