package com.example.gymtracker.data

import java.time.LocalDate

/** Lo que ven las pantallas: un día o una plantilla con sus ejercicios ya ordenados. */
data class Sheet(
    val id: Long,
    val isTemplate: Boolean,
    val date: LocalDate?,
    val name: String,
    val colorArgb: Long,
    val exercises: List<Exercise>,
) {
    val allSets: List<WorkSet> get() = exercises.flatMap { it.sets }
    val doneSets: Int get() = allSets.count { it.done }
}

data class Exercise(
    val id: Long,
    val name: String,
    val gear: String,
    val sets: List<WorkSet>,
) {
    val usesBarbell: Boolean get() = gear == Gear.BARBELL
    val allDone: Boolean get() = sets.isNotEmpty() && sets.all { it.done }
}

data class WorkSet(
    val id: Long,
    val reps: Int,
    val weight: Double,
    val done: Boolean,
)

object Gear {
    const val BARBELL = "Barra"
    val all = listOf("Barra", "Mancuernas", "Polea", "Máquina", "Peso corporal", "Con lastre", "Otro")

    fun defaultWeight(gear: String): Double = when (gear) {
        BARBELL -> 20.0
        "Peso corporal" -> 0.0
        else -> 10.0
    }
}

/** Colores de los días tipo, los mismos del diseño. */
object SheetColors {
    const val RED = 0xFFFF6B61
    const val BLUE = 0xFF5AA5FF
    const val YELLOW = 0xFFFFC629
    const val GREEN = 0xFF4CC38A
    const val PURPLE = 0xFFB18CFF
    const val GREY = 0xFFA9B6CC

    val all = listOf(RED, BLUE, YELLOW, GREEN, PURPLE, GREY)
    val names = listOf("Rojo", "Azul", "Amarillo", "Verde", "Morado", "Gris")
}

fun SheetWithExercises.toModel(): Sheet = Sheet(
    id = sheet.id,
    isTemplate = sheet.kind == SheetKind.TEMPLATE,
    date = sheet.date?.let(LocalDate::ofEpochDay),
    name = sheet.name,
    colorArgb = sheet.colorArgb,
    exercises = exercises
        .sortedWith(compareBy({ it.exercise.position }, { it.exercise.id }))
        .map { e ->
            Exercise(
                id = e.exercise.id,
                name = e.exercise.name,
                gear = e.exercise.gear,
                sets = e.sets
                    .sortedWith(compareBy({ it.position }, { it.id }))
                    .map { WorkSet(it.id, it.reps, it.weight, it.done) },
            )
        },
)
