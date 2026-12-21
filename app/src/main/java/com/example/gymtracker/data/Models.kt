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

/**
 * Colores de los días tipo. Los seis primeros son los del diseño; el resto, con el mismo brillo,
 * para que se lean igual sobre el fondo oscuro. Los valores guardados no cambian si se reordena.
 */
object SheetColors {
    const val RED = 0xFFFF6B61
    const val ORANGE = 0xFFFF9A3D
    const val YELLOW = 0xFFFFC629
    const val LIME = 0xFFA6D84A
    const val GREEN = 0xFF4CC38A
    const val TEAL = 0xFF36C5D1
    const val BLUE = 0xFF5AA5FF
    const val PURPLE = 0xFFB18CFF
    const val PINK = 0xFFFF7EB6
    const val BROWN = 0xFFC4946C
    const val GREY = 0xFFA9B6CC
    const val WHITE = 0xFFEEF2F8

    /** En el orden del selector: dos filas de seis. */
    val all = listOf(RED, ORANGE, YELLOW, LIME, GREEN, TEAL, BLUE, PURPLE, PINK, BROWN, GREY, WHITE)
    val names = listOf(
        "Rojo", "Naranja", "Amarillo", "Lima", "Verde", "Turquesa",
        "Azul", "Morado", "Rosa", "Marrón", "Gris", "Blanco",
    )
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
