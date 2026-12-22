package com.example.gymtracker.data

import com.example.gymtracker.data.TestData.cardioExercise
import com.example.gymtracker.data.TestData.day
import com.example.gymtracker.data.TestData.set
import com.example.gymtracker.data.TestData.strength
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class ProgressTest {

    @Test
    fun markIsHeaviestDoneSetWithItsReps() {
        val mark = markOf(isCardio = false, sets = listOf(set(10, 60.0), set(6, 80.0), set(8, 80.0)))
        assertEquals(Mark(MarkKind.WEIGHT, 80.0, 8), mark)
    }

    @Test
    fun bodyweightMarkIsMostReps() {
        val mark = markOf(isCardio = false, sets = listOf(set(8, 0.0), set(12, 0.0)))
        assertEquals(Mark(MarkKind.REPS, 12.0), mark)
    }

    @Test
    fun cardioMarkIsTotalMinutes() {
        val mark = markOf(isCardio = true, sets = listOf(TestData.cardio(25)))
        assertEquals(Mark(MarkKind.MINUTES, 25.0), mark)
    }

    @Test
    fun weightBeatsRepsWhenComparingMarks() {
        assert(Mark(MarkKind.WEIGHT, 5.0, 1) > Mark(MarkKind.REPS, 20.0))
    }

    @Test
    fun historyOnlyCountsDoneSetsNewestFirstAndIgnoresCase() {
        val days = listOf(
            day("2026-12-01", strength("Press banca", set(8, 60.0), set(8, 70.0, done = false))),
            day("2026-12-03", strength("press banca ", set(8, 0.0, done = false))), // nada hecho: no cuenta
            day("2026-12-05", strength("Press Banca", set(6, 75.0)), note = "x"),
        )
        val history = historyOf(days, "PRESS BANCA", "Barra")
        assertEquals(listOf(LocalDate.parse("2026-12-05"), LocalDate.parse("2026-12-01")), history.map { it.date })
        assertEquals(listOf(set(8, 60.0)), history.last().sets)
        assertEquals("Press Banca", history.first().name)
    }


    @Test
    fun sameNameWithOtherGearIsAnotherExercise() {
        val days = listOf(
            day("2026-12-01", strength("Press de hombro", set(10, 6.0), gear = "Mancuernas")),
            day("2026-12-03", strength("Press de hombro", set(10, 9.0), gear = "Máquina")),
        )
        assertEquals(listOf(6.0), historyOf(days, "press de hombro", "Mancuernas").map { it.mark.value })
        assertEquals(listOf(9.0), historyOf(days, "Press de hombro", "Máquina").map { it.mark.value })
    }
    @Test
    fun sameExerciseTwiceInADayIsOneSession() {
        val days = listOf(
            day("2026-12-01", strength("Sentadilla", set(5, 100.0)), strength("Sentadilla", set(3, 110.0), note = "pesada")),
        )
        val history = historyOf(days, "Sentadilla", "Barra")
        assertEquals(1, history.size)
        assertEquals(Mark(MarkKind.WEIGHT, 110.0, 3), history[0].mark)
        assertEquals("pesada", history[0].note)
    }

    @Test
    fun monthSummaryComparesBestWithPreviousMonth() {
        val days = listOf(
            day("2026-11-10", strength("Press banca", set(8, 80.0))),
            day("2026-11-20", strength("Press banca", set(5, 82.5))),
            day("2026-12-02", strength("Press banca", set(8, 80.0)), strength("Dominadas", set(10, 0.0))),
            day("2026-12-09", strength("Press banca", set(6, 85.0), set(6, 85.0))),
            day("2026-12-12", cardioExercise("Cinta", 30)),
        )
        val s = summarize(days, Period.Month(YearMonth.of(2026, 12)))

        assertEquals(3, s.trainedDays)
        assertEquals(2, s.previousTrainedDays)
        assertEquals(4, s.doneSets) // el cardio no cuenta como serie
        assertEquals(8 * 80.0 + 2 * 6 * 85.0, s.volumeKg, 0.001)
        assertEquals(30, s.cardioMinutes)

        val bench = s.exercises.first { it.name == "Press banca" }
        assertEquals(2, bench.times)
        assertEquals(3, bench.sets)
        assertEquals(20, bench.reps)
        assertEquals(Mark(MarkKind.WEIGHT, 85.0, 6), bench.best)
        assertEquals(Change.Delta(2.5, MarkKind.WEIGHT), bench.change)

        assertEquals(Change.NotBefore, s.exercises.first { it.name == "Dominadas" }.change)
        val cinta = s.exercises.first { it.name == "Cinta" }
        assertEquals(30, cinta.minutes)
        assertEquals(Mark(MarkKind.MINUTES, 30.0), cinta.best)
        // El más hecho primero.
        assertEquals("Press banca", s.exercises.first().name)
    }

    @Test
    fun dropShowsAsNegativeDelta() {
        val days = listOf(
            day("2026-11-10", strength("Remo", set(8, 60.0))),
            day("2026-12-10", strength("Remo", set(8, 55.0))),
        )
        val remo = summarize(days, Period.Month(YearMonth.of(2026, 12))).exercises.single()
        assertEquals(Change.Delta(-5.0, MarkKind.WEIGHT), remo.change)
    }

    @Test
    fun differentKindsOfMarkAreNotCompared() {
        val days = listOf(
            day("2026-11-10", strength("Fondos", set(12, 0.0))),
            day("2026-12-10", strength("Fondos", set(8, 10.0))),
        )
        val fondos = summarize(days, Period.Month(YearMonth.of(2026, 12))).exercises.single()
        assertEquals(Change.None, fondos.change)
    }

    @Test
    fun allTimeComparesFirstTimeWithBest() {
        val days = listOf(
            day("2025-03-01", strength("Press banca", set(8, 60.0))),
            day("2026-06-01", strength("Press banca", set(5, 90.0))),
            day("2026-12-01", strength("Press banca", set(5, 85.0))),
        )
        val s = summarize(days, Period.All)
        assertNull(s.previousTrainedDays)
        assertEquals(3, s.trainedDays)
        assertEquals(Change.Delta(30.0, MarkKind.WEIGHT), s.exercises.single().change)

        val once = summarize(listOf(days.first()), Period.All)
        assertEquals(Change.None, once.exercises.single().change)
    }

    @Test
    fun yearPeriodAndPrevious() {
        val days = listOf(
            day("2025-05-01", strength("Curl", set(10, 12.0))),
            day("2026-01-01", strength("Curl", set(10, 14.0))),
        )
        val s = summarize(days, Period.Year(2026))
        assertEquals(1, s.trainedDays)
        assertEquals(1, s.previousTrainedDays)
        assertEquals(Change.Delta(2.0, MarkKind.WEIGHT), s.exercises.single().change)
        assertEquals(Period.Year(2025), Period.Year(2026).previous())
        assertEquals(Period.Month(YearMonth.of(2026, 12)), Period.Month(YearMonth.of(2027, 1)).previous())
    }

    @Test
    fun templatesAndUndoneDaysAreIgnored() {
        val days = listOf(
            TestData.template("Pierna", strength("Sentadilla", set(5, 100.0))),
            day("2026-12-01", strength("Sentadilla", set(5, 100.0, done = false))),
        )
        val s = summarize(days, Period.Month(YearMonth.of(2026, 12)))
        assertEquals(0, s.trainedDays)
        assertEquals(emptyList<ExerciseSummary>(), s.exercises)
    }
}
