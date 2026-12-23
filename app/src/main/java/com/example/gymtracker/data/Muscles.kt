package com.example.gymtracker.data

/** Los músculos que se pueden marcar en el dibujo del cuerpo. */
enum class Muscle(val label: String, val group: MuscleGroup) {
    CUELLO("Cuello", MuscleGroup.ESPALDA),
    TRAPECIO("Trapecio", MuscleGroup.ESPALDA),
    HOMBRO_ANT("Hombro frontal", MuscleGroup.HOMBRO),
    HOMBRO_LAT("Hombro lateral", MuscleGroup.HOMBRO),
    HOMBRO_POST("Hombro posterior", MuscleGroup.HOMBRO),
    PECHO_SUP("Pecho superior", MuscleGroup.PECHO),
    PECHO("Pecho", MuscleGroup.PECHO),
    SERRATO("Serrato", MuscleGroup.ABDOMEN),
    BICEPS("Bíceps", MuscleGroup.BRAZOS),
    BRAQUIAL("Braquial", MuscleGroup.BRAZOS),
    ANTEBRAZO("Antebrazo", MuscleGroup.BRAZOS),
    TRICEPS("Tríceps", MuscleGroup.BRAZOS),
    ABDOMINALES("Abdominales", MuscleGroup.ABDOMEN),
    OBLICUOS("Oblicuos", MuscleGroup.ABDOMEN),
    REDONDO("Redondo", MuscleGroup.ESPALDA),
    DORSAL("Dorsal", MuscleGroup.ESPALDA),
    LUMBARES("Lumbares", MuscleGroup.ESPALDA),
    GLUTEO_MEDIO("Glúteo medio", MuscleGroup.GLUTEOS),
    GLUTEOS("Glúteos", MuscleGroup.GLUTEOS),
    ABDUCTORES("Abductores", MuscleGroup.GLUTEOS),
    ADUCTORES("Aductores", MuscleGroup.PIERNA),
    CUADRICEPS("Cuádriceps", MuscleGroup.PIERNA),
    ISQUIOS("Isquios", MuscleGroup.PIERNA),
    GEMELOS("Gemelos", MuscleGroup.GEMELOS),
    TIBIAL("Tibial", MuscleGroup.GEMELOS),
}

/** Grupos de la lista de ejercicios, en el orden en que se enseñan. */
enum class MuscleGroup(val label: String) {
    PECHO("Pecho"),
    ESPALDA("Espalda"),
    HOMBRO("Hombro"),
    BRAZOS("Brazos"),
    PIERNA("Pierna"),
    GLUTEOS("Glúteos"),
    GEMELOS("Gemelos"),
    ABDOMEN("Abdomen"),
}

/** Músculos principales y secundarios de un ejercicio. */
data class MuscleSelection(val primary: Set<Muscle> = emptySet(), val secondary: Set<Muscle> = emptySet()) {
    val isEmpty: Boolean get() = primary.isEmpty() && secondary.isEmpty()

    /** Cómo se ve cada músculo en el dibujo; si sale en las dos listas, cuenta como principal. */
    fun levelOf(m: Muscle): MuscleLevel? = when (m) {
        in primary -> MuscleLevel.PRIMARY
        in secondary -> MuscleLevel.SECONDARY
        else -> null
    }

    companion object {
        /** "PECHO,TRICEPS" -> músculos; lo que no se reconoce se ignora. */
        fun decode(text: String): Set<Muscle> =
            text.split(',').mapNotNull { name -> Muscle.entries.firstOrNull { it.name == name.trim() } }.toSet()

        fun encode(muscles: Set<Muscle>): String = muscles.sortedBy { it.ordinal }.joinToString(",") { it.name }

        /** "Pecho, Tríceps" -> músculos, por su nombre (sin tildes ni mayúsculas). */
        fun parseLabels(text: String): Set<Muscle> =
            text.split(',').mapNotNull { label ->
                val key = searchKey(label)
                Muscle.entries.firstOrNull { searchKey(it.label) == key }
            }.toSet()
    }
}

enum class MuscleLevel { PRIMARY, SECONDARY }

/**
 * Los nombres de los músculos para la leyenda: "Pecho superior" y "Pecho" juntos se dicen "Pecho".
 */
fun muscleLabels(muscles: Set<Muscle>): List<String> {
    val both = Muscle.PECHO_SUP in muscles && Muscle.PECHO in muscles
    return muscles.sortedBy { it.ordinal }
        .filter { !(both && it == Muscle.PECHO_SUP) }
        .map { it.label }
}

/** Lo que enseña la ficha de un ejercicio: de la lista o con los músculos que marcó el usuario. */
data class ExerciseInfo(
    val name: String,
    val gear: String,
    val muscles: MuscleSelection,
    /** El ejercicio de la lista que le corresponde; null si es propio. */
    val catalog: CatalogExercise?,
) {
    val move: String? get() = catalog?.move
}

fun exerciseInfo(name: String, gear: String, custom: Map<String, MuscleSelection>): ExerciseInfo {
    val entry = ExerciseCatalog.find(name, gear)
    val muscles = entry?.muscles ?: custom[exerciseKey(name, gear)] ?: MuscleSelection()
    return ExerciseInfo(name.trim(), gear, muscles, entry)
}
