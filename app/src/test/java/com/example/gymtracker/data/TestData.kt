package com.example.gymtracker.data

import java.time.LocalDate

/** Atajos para escribir días de prueba sin ruido. */
object TestData {
    fun set(reps: Int, kg: Double, done: Boolean = true) = WorkSet(0, reps, kg, done)

    fun cardio(minutes: Int, done: Boolean = true) = WorkSet(0, 0, 0.0, done, minutes)

    fun strength(name: String, vararg sets: WorkSet, gear: String = "Barra", note: String = "") =
        Exercise(0, name, gear, sets.toList(), ExerciseKind.STRENGTH, note)

    fun cardioExercise(name: String, minutes: Int, done: Boolean = true, note: String = "") =
        Exercise(0, name, "", listOf(cardio(minutes, done)), ExerciseKind.CARDIO, note)

    fun day(date: String, vararg exercises: Exercise, name: String = "Día", note: String = "") =
        Sheet(0, false, LocalDate.parse(date), name, SheetColors.RED, exercises.toList(), note)

    fun template(name: String, vararg exercises: Exercise, note: String = "") =
        Sheet(0, true, null, name, SheetColors.BLUE, exercises.toList(), note)
}
