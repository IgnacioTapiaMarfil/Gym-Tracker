package com.example.gymtracker.data

import java.text.Normalizer
import java.time.LocalDate
import java.util.Locale

/** Lo que ven las pantallas: un día o una plantilla con sus ejercicios ya ordenados. */
data class Sheet(
    val id: Long,
    val isTemplate: Boolean,
    val date: LocalDate?,
    val name: String,
    val colorArgb: Long,
    val exercises: List<Exercise>,
    val note: String = "",
    /** En un día: la plantilla vinculada (para "Actualizar plantilla"). */
    val templateId: Long? = null,
) {
    val allSets: List<WorkSet> get() = exercises.flatMap { it.sets }
    val doneSets: Int get() = allSets.count { it.done }
}

data class Exercise(
    val id: Long,
    val name: String,
    val gear: String,
    val sets: List<WorkSet>,
    val kind: Int = ExerciseKind.STRENGTH,
    val note: String = "",
) {
    val isCardio: Boolean get() = kind == ExerciseKind.CARDIO
    val usesBarbell: Boolean get() = !isCardio && gear == Gear.BARBELL
    val allDone: Boolean get() = sets.isNotEmpty() && sets.all { it.done }
    /** Minutos de un ejercicio de cardio (están en su única serie). */
    val minutes: Int get() = sets.firstOrNull()?.minutes ?: 0
}

data class WorkSet(
    val id: Long,
    val reps: Int,
    val weight: Double,
    val done: Boolean,
    val minutes: Int = 0,
)

/** La nota que tenía un ejercicio la última vez que se le puso una. */
data class PastNote(val text: String, val date: LocalDate)

/**
 * Un ejercicio que se ofrece al escribir el nombre de uno nuevo: uno ya usado o uno de la lista.
 * [aliases] son otros nombres con los que también se encuentra.
 */
data class ExerciseSuggestion(val name: String, val gear: String, val kind: Int, val aliases: List<String> = emptyList())

object Gear {
    const val BARBELL = "Barra"
    val all = listOf("Barra", "Mancuernas", "Polea", "Máquina", "Peso corporal", "Con lastre", "Otro")

    fun defaultWeight(gear: String): Double = when (gear) {
        BARBELL -> 20.0
        "Peso corporal" -> 0.0
        else -> 10.0
    }
}

/** Minutos con los que empieza un ejercicio de cardio nuevo. */
const val DEFAULT_CARDIO_MINUTES = 20

/** El nombre sin distinguir mayúsculas ni espacios de más (para reconocer una rutina por su nombre). */
fun nameKey(name: String): String = name.trim().replace(Regex("\\s+"), " ").lowercase(Locale.ROOT)

/**
 * Cómo se reconoce que dos ejercicios son el mismo (para "Última vez", el historial y el resumen):
 * por el nombre, sin distinguir mayúsculas ni espacios de más, y por el material.
 * "Press de hombro" con mancuernas y en máquina son dos ejercicios distintos.
 */
fun exerciseKey(name: String, gear: String): String = nameKey(name) + "|" + gear.trim()

/** "Press de hombro | Mancuernas"; en cardio o sin material, solo el nombre. */
fun exerciseLabel(name: String, gear: String): String =
    if (gear.isBlank()) name.trim() else "${name.trim()} | ${gear.trim()}"

/** Para buscar sin tildes ni mayúsculas: "Jalón" encuentra "jalon". */
fun searchKey(text: String): String =
    Normalizer.normalize(text.trim().lowercase(Locale.ROOT), Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")

/**
 * Sugerencias para lo escrito en [query]: primero las que empiezan igual, luego las que tienen
 * una palabra que empieza igual y luego el resto; dentro de cada grupo, en el orden de [all]
 * (las más recientes primero). No se sugiere lo que ya está escrito tal cual con el mismo material
 * ([gear], vacío en cardio): si el nombre existe con otro material, sí sale para poder elegirlo.
 */
fun matchSuggestions(query: String, all: List<ExerciseSuggestion>, gear: String? = null, limit: Int = 4): List<ExerciseSuggestion> {
    val q = searchKey(query)
    if (q.isEmpty()) return emptyList()
    fun rank(key: String): Int = when {
        key.startsWith(q) -> 0
        key.split(' ').any { it.startsWith(q) } -> 1
        q in key -> 2
        else -> 3
    }
    return all
        .map { s -> s to (listOf(s.name) + s.aliases).map(::searchKey) }
        .filter { (s, keys) -> keys.any { q in it } && !(keys.any { it == q } && (gear == null || s.gear == gear)) }
        .sortedBy { (_, keys) -> keys.minOf(::rank) }
        .map { it.first }
        .take(limit)
}

/** Los ejercicios ya usados y, detrás, los de la lista que no estén ya entre ellos. */
fun withCatalog(used: List<ExerciseSuggestion>, catalog: List<ExerciseSuggestion>): List<ExerciseSuggestion> {
    val usedKeys = used.map { searchKey(it.name) + "|" + it.gear }.toSet()
    return used + catalog.filter { searchKey(it.name) + "|" + it.gear !in usedKeys }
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
    note = sheet.note,
    templateId = sheet.templateId,
    exercises = exercises
        .sortedWith(compareBy({ it.exercise.position }, { it.exercise.id }))
        .map { e ->
            Exercise(
                id = e.exercise.id,
                name = e.exercise.name,
                gear = e.exercise.gear,
                kind = e.exercise.kind,
                note = e.exercise.note,
                sets = e.sets
                    .sortedWith(compareBy({ it.position }, { it.id }))
                    .map { WorkSet(it.id, it.reps, it.weight, it.done, it.minutes) },
            )
        },
)
