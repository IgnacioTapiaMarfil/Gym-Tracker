package com.example.gymtracker.data

// La lista de la pestaña Ejercicios: los de la lista por grupo muscular, más Cardio y Propios.

/** Un ejercicio de la pestaña, con los días en que se hizo (del más antiguo al más reciente). */
data class DirectoryEntry(
    val name: String,
    val gear: String,
    val isCardio: Boolean,
    /** null si no está en la lista (propio o cardio). */
    val catalog: CatalogExercise?,
    val sessions: List<Session>,
) {
    val done: Boolean get() = sessions.isNotEmpty()
    val best: Mark? get() = sessions.maxOfOrNull { it.mark }
}

data class DirectorySection(val title: String, val entries: List<DirectoryEntry>)

const val CARDIO_TITLE = "Cardio"
const val OWN_TITLE = "Propios"

/**
 * Grupos en el orden de [MuscleGroup], luego Cardio y Propios; sin grupos vacíos.
 * Dentro de cada grupo de la lista, primero lo ya hecho (lo más reciente primero) y luego el resto en el orden de la lista.
 */
fun buildDirectory(
    sessions: Map<String, List<Session>>,
    catalog: List<CatalogExercise> = ExerciseCatalog.all,
): List<DirectorySection> {
    // Sesiones de cada ejercicio de la lista. Un mismo ejercicio puede venir escrito de varias formas (alias, mayúsculas).
    val byCatalog = LinkedHashMap<CatalogExercise, MutableList<Session>>()
    val cardio = mutableListOf<DirectoryEntry>()
    val own = mutableListOf<DirectoryEntry>()
    for (list in sessions.values) {
        val first = list.firstOrNull() ?: continue
        val last = list.last()
        when {
            first.isCardio -> cardio += DirectoryEntry(last.name, last.gear, true, null, list)
            else -> {
                val match = ExerciseCatalog.find(first.name, first.gear)?.takeIf { it in catalog }
                if (match != null) byCatalog.getOrPut(match) { mutableListOf() } += list
                else own += DirectoryEntry(last.name, last.gear, false, null, list)
            }
        }
    }

    val byName = compareBy<DirectoryEntry> { searchKey(it.name) }.thenBy { it.gear }
    val groups = MuscleGroup.entries.mapNotNull { group ->
        val inGroup = catalog.filter { it.group == group }
        if (inGroup.isEmpty()) return@mapNotNull null
        val entries = inGroup.map { e ->
            DirectoryEntry(e.name, e.gear, false, e, byCatalog[e].orEmpty().sortedBy { it.date })
        }
        val (done, rest) = entries.partition { it.done }
        DirectorySection(group.label, done.sortedByDescending { it.sessions.last().date } + rest)
    }
    return groups +
        listOfNotNull(
            cardio.takeIf { it.isNotEmpty() }?.let { DirectorySection(CARDIO_TITLE, it.sortedWith(byName)) },
            own.takeIf { it.isNotEmpty() }?.let { DirectorySection(OWN_TITLE, it.sortedWith(byName)) },
        )
}

/** Búsqueda por palabras sin acentos en nombre, material, grupo, otros nombres y músculos. Quita los grupos vacíos. */
fun filterDirectory(sections: List<DirectorySection>, query: String): List<DirectorySection> {
    val words = searchKey(query).split(' ').filter { it.isNotEmpty() }
    if (words.isEmpty()) return sections
    return sections.mapNotNull { section ->
        val entries = section.entries.filter { e ->
            val c = e.catalog
            val parts = listOf(e.name, e.gear, section.title) +
                (c?.aliases.orEmpty()) +
                (c?.let { (it.muscles.primary + it.muscles.secondary).map { m -> m.label } }.orEmpty())
            val text = searchKey(parts.joinToString(" "))
            words.all { it in text }
        }
        entries.takeIf { it.isNotEmpty() }?.let { section.copy(entries = it) }
    }
}

/**
 * Los días en que se hizo un ejercicio, del más antiguo al más reciente. Si está en la lista, junta todas las formas
 * de escribirlo (otros nombres, mayúsculas), igual que la pestaña Ejercicios.
 */
fun sessionsFor(name: String, gear: String, all: Map<String, List<Session>>): List<Session> {
    val match = ExerciseCatalog.find(name, gear) ?: return all[exerciseKey(name, gear)].orEmpty()
    return all.values
        .filter { list -> list.firstOrNull()?.let { !it.isCardio && ExerciseCatalog.find(it.name, it.gear) == match } == true }
        .flatten()
        .sortedBy { it.date }
}
