package com.example.gymtracker.data

import com.example.gymtracker.ui.exercise.Moves
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseCatalogTest {
    private val all = ExerciseCatalog.all

    @Test
    fun eachNameAndGearIsListedOnce() {
        val keys = all.map { searchKey(it.name) + "|" + it.gear }
        assertEquals(keys.groupBy { it }.filterValues { it.size > 1 }.keys, emptySet<String>())
    }

    @Test
    fun aliasesNeverPointToADifferentMainEntry() {
        val main = all.associateBy { searchKey(it.name) + "|" + it.gear }
        for (e in all) for (a in e.aliases) {
            val other = main[searchKey(a) + "|" + e.gear]
            assertTrue("«$a» (${e.gear}) es el nombre de otro ejercicio", other == null || other == e)
        }
    }

    @Test
    fun gearsAreTheAppsAndEveryEntryHasAMainMuscle() {
        for (e in all) {
            assertTrue("${e.name}: material «${e.gear}»", e.gear in Gear.all)
            assertTrue("${e.name}: sin músculo principal", e.muscles.primary.isNotEmpty())
        }
        assertTrue(all.size in 150..200)
    }

    @Test
    fun findsByNameIgnoringAccentsCaseSpacesAndByAlias() {
        assertEquals("Jalón al pecho", ExerciseCatalog.find("  jalon AL   pecho ", "Polea")?.name)
        assertEquals("Aperturas", ExerciseCatalog.find("Contractor", "Máquina")?.name)
        // El material cuenta: "Press de hombro" con mancuernas y en máquina son dos.
        assertEquals("press_hombro_m", ExerciseCatalog.find("Press de hombro", "Mancuernas")?.move)
        assertEquals("press_hombro_maq", ExerciseCatalog.find("Press de hombro", "Máquina")?.move)
        assertNull(ExerciseCatalog.find("Mi ejercicio raro", "Otro"))
    }

    @Test
    fun everyExerciseHasAnAnimationAndEveryAnimationIsUsed() {
        val moves = all.mapNotNull { it.move }.toSet()
        for (m in moves) assertNotNull("Falta la animación «$m»", Moves.get(m))
        // Todas las animaciones las usa algún ejercicio.
        assertEquals(Moves.all.keys, moves)
        for (e in all) assertNotNull("«${e.name}» (${e.gear}) sin animación", e.move)
        assertTrue(moves.size in 140..160)
    }

    @Test
    fun infoUsesCatalogFirstThenCustomMuscles() {
        val custom = mapOf(exerciseKey("Mi ejercicio", "Otro") to MuscleSelection(setOf(Muscle.GEMELOS)))
        assertEquals(setOf(Muscle.PECHO, Muscle.PECHO_SUP), exerciseInfo("press banca", "Barra", custom).muscles.primary)
        val own = exerciseInfo("mi ejercicio", "Otro", custom)
        assertNull(own.catalog)
        assertEquals(setOf(Muscle.GEMELOS), own.muscles.primary)
        assertTrue(exerciseInfo("Otro más", "Otro", custom).muscles.isEmpty)
    }
}
