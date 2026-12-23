package com.example.gymtracker.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class SuggestionsTest {
    private val all = listOf(
        ExerciseSuggestion("Jalón al pecho", "Polea", ExerciseKind.STRENGTH),
        ExerciseSuggestion("Press inclinado", "Mancuernas", ExerciseKind.STRENGTH),
        ExerciseSuggestion("Press banca", "Barra", ExerciseKind.STRENGTH),
        ExerciseSuggestion("Cinta", "", ExerciseKind.CARDIO),
        ExerciseSuggestion("Curl con barra", "Barra", ExerciseKind.STRENGTH),
    )

    private fun names(query: String) = matchSuggestions(query, all).map { it.name }

    @Test
    fun startsWithFirstThenWordsThenAnywhereKeepingRecentOrder() {
        // Las dos empiezan por "pre": en el orden de la lista (más reciente primero).
        assertEquals(listOf("Press inclinado", "Press banca"), names("pre"))
        // "ba" empieza una palabra en las dos.
        assertEquals(listOf("Press banca", "Curl con barra"), names("ba"))
        // "c": "Cinta" y "Curl…" empiezan así; "Press banca" lo tiene dentro de una palabra.
        assertEquals(listOf("Cinta", "Curl con barra", "Jalón al pecho", "Press inclinado"), names("c"))
    }

    @Test
    fun ignoresAccentsAndCase() {
        assertEquals(listOf("Jalón al pecho"), names("JALON"))
        assertEquals(listOf("Cinta"), names("cin"))
    }

    @Test
    fun emptyQueryOrExactNameGivesNothing() {
        assertEquals(emptyList<String>(), names("  "))
        assertEquals(emptyList<String>(), matchSuggestions("press banca", all, gear = "Barra").map { it.name })
    }


    @Test
    fun exactNameWithOtherGearIsStillSuggested() {
        val both = all + ExerciseSuggestion("Press banca", "Mancuernas", ExerciseKind.STRENGTH)
        val gears = matchSuggestions("press banca", both, gear = "Barra").map { it.gear }
        assertEquals(listOf("Mancuernas"), gears)
    }
    @Test
    fun exerciseKeyIgnoresCaseAndSpaces() {
        assertEquals(exerciseKey("Press banca", "Barra"), exerciseKey("  press   BANCA ", "Barra"))
        assertNotEquals(exerciseKey("Press banca", "Barra"), exerciseKey("Press banca", "Mancuernas"))
    }
}

class CatalogSuggestionsTest {
    @Test
    fun aliasesFindTheExerciseAndUsedOnesGoFirst() {
        val used = listOf(ExerciseSuggestion("Aperturas", "Mancuernas", ExerciseKind.STRENGTH))
        val all = withCatalog(used, ExerciseCatalog.suggestions)
        // "Aperturas | Mancuernas" ya está usado: no sale repetido.
        assertEquals(1, all.count { it.name == "Aperturas" && it.gear == "Mancuernas" })
        assertEquals(used.first(), all.first())
        val found = matchSuggestions("contrac", all)
        assertEquals(listOf("Aperturas|Máquina"), found.map { it.name + "|" + it.gear }.take(1))
    }
}
