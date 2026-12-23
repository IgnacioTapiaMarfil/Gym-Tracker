# Pestaña Ejercicios — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Quinta pestaña «Ejercicios» con todos los ejercicios por grupo, y marcas personales (4 cuadros) en la ficha grande, igual desde el día.

**Architecture:** Cálculos puros en `data/` sobre `sessionsByExercise(days)` (ya existe). La ficha (`ExerciseInfoSheet`) recibe las sesiones del ejercicio y pinta la cuadrícula. La pestaña es una pantalla nueva con su ViewModel.

**Tech Stack:** Kotlin, Jetpack Compose, Room (sin cambios de esquema), JUnit4.

**Spec:** `docs/superpowers/specs/2026-12-23-pestana-ejercicios-design.md`

## Global Constraints
- Textos escuetos, sin frases explicativas. Sin título encima de la cuadrícula.
- Orden de la cuadrícula: Mejor marca | Gráfica / Veces | Última vez.
- Menú ⋮ del día: «Ver ficha» en fuerza y cardio (cardio abre el historial).
- Pestañas: Calendario, Hoy, Rutinas, Ejercicios, Progreso.
- Sin borrar datos ni cambiar el esquema de la base de datos.

## Review Focus
- Un ejercicio propio con el mismo nombre que uno de la lista pero otro material → va a Propios, no se mezcla.
- Nombre escrito con otras mayúsculas/acentos que el de la lista («press Banca») → cuenta como el de la lista.
- Ejercicio hecho solo sin peso → «Mejor marca» en reps, sin «kg».
- Hecho una sola vez → la gráfica no falla con un punto.
- Última vez hoy/ayer → «hoy», «ayer».

---

### Task 1: Cálculos (marcas de un ejercicio y lista de la pestaña)

**Files:**
- Create: `app/src/main/java/com/example/gymtracker/data/ExerciseDirectory.kt`
- Modify: `app/src/main/java/com/example/gymtracker/ui/Format.kt` (añadir `agoText`)
- Test: `app/src/test/java/com/example/gymtracker/data/ExerciseDirectoryTest.kt`

**Interfaces — Produces:**
- `data class DirectoryEntry(val name: String, val gear: String, val isCardio: Boolean, val catalog: CatalogExercise?, val sessions: List<Session>)` con `val best: Mark?` (max de marcas) y `val done: Boolean`.
- `data class DirectorySection(val title: String, val entries: List<DirectoryEntry>)`
- `fun buildDirectory(sessions: Map<String, List<Session>>, catalog: List<CatalogExercise> = ExerciseCatalog.all): List<DirectorySection>`
  - Secciones en orden de `MuscleGroup`, luego «Cardio», luego «Propios». Secciones vacías fuera.
  - En cada grupo de la lista: primero los hechos (el más reciente primero), luego el resto en orden de la lista.
  - Una sesión de fuerza se asocia a la lista con `ExerciseCatalog.find(name, gear)`; si no, Propios. Cardio → «Cardio».
  - `entries[i].sessions` va del más antiguo al más reciente (como `sessionsByExercise`).
- `fun filterDirectory(sections: List<DirectorySection>, query: String): List<DirectorySection>` — mismas reglas que `filterCatalog` (palabras sin acentos sobre nombre, material, título del grupo, alias y músculos); quita secciones vacías.
- `fun agoText(date: LocalDate, today: LocalDate = LocalDate.now()): String` — «hoy», «ayer», «hace N días» (2–29), si no `shortDate(date)`.

- [ ] Tests: `doneExercisesGoFirstInTheirGroup`, `ownExercisesAndCardioHaveTheirOwnGroups` (incluye «Press banca | Otro» → Propios), `nameMatchesTheListIgnoringCaseAndAccents`, `emptyGroupsAreLeftOut`, `filterKeepsMatchesAndDropsEmptyGroups`, `agoTextSaysTodayYesterdayAndDays`.
- [ ] Implementar, `./gradlew.bat testDebugUnitTest` en verde, commit.

### Task 2: Cuadrícula de marcas en la ficha

**Files:**
- Create: `app/src/main/java/com/example/gymtracker/ui/exercise/ExerciseStatsGrid.kt`
- Modify: `ui/history/HistoryScreen.kt` (sacar la gráfica a `internal fun MarkChart(sessions: List<Session>, modifier: Modifier)`, sesiones de más reciente a más antiguo, como hoy)
- Modify: `ui/exercise/ExerciseInfoSheet.kt` — nuevos parámetros `sessions: List<Session> = emptyList()` (más antiguo → más reciente) y `onOpenHistory: (() -> Unit)? = null`. En la vista grande, debajo de la tarjeta MOVIMIENTO, `ExerciseStatsGrid` si `sessions` no está vacía.

**Interfaces — Produces:** `@Composable fun ExerciseStatsGrid(sessions: List<Session>, onOpenHistory: (() -> Unit)?, modifier: Modifier = Modifier)` — 2×2 de cuadros `CardColor`: «Mejor marca» + `formatMark(best)`, gráfica (tocar → `onOpenHistory`), «Veces» + número, «Última vez» + `agoText` y `formatMark(last.mark)`.

- [ ] Compilar, commit.

### Task 3: Pestaña Ejercicios

**Files:**
- Create: `app/src/main/java/com/example/gymtracker/ui/exercises/ExercisesScreen.kt` (pantalla + `ExercisesViewModel(repo)`)
- Modify: `ui/components/Common.kt` (`Tab.EXERCISES("Ejercicios", GymIcons.Dumbbell)` entre TEMPLATES y PROGRESS), `ui/components/GymIcons.kt` (icono `Dumbbell`), `ui/GymApp.kt` (ruta `exercises`, tab, factory del ViewModel).

**Interfaces — Consumes:** Task 1 (`buildDirectory`, `filterDirectory`), Task 2 (`ExerciseInfoSheet` con `sessions`, `onOpenHistory`), `MuscleEditorDialog`, `repo.setCustomMuscles`, `repo.observeCustomMuscles`.

- ViewModel: `sections: StateFlow<List<DirectorySection>>` de `repo.observeAllDays().map { buildDirectory(sessionsByExercise(it)) }`; `customMuscles`; `setCustomMuscles(...)`.
- Pantalla: título «Ejercicios» (estilo de Progreso), buscador, `LazyColumn` con cabecera por sección (título + número, flecha) que despliega/pliega; con búsqueda, todas desplegadas. Fila: nombre | material, y a la derecha `formatMark(best)` si se ha hecho. Tocar: fuerza → ficha (editar músculos solo si `catalog == null`); cardio → historial.
- [ ] Compilar, commit.

### Task 4: Día — quitar ⓘ, «Ver ficha» en ⋮

**Files:** Modify `ui/sheet/SheetTable.kt`, `ui/sheet/SheetEditorViewModel.kt` (exponer `sessions: StateFlow<Map<String, List<Session>>>`).
- Quitar el parámetro/ícono `onInfo` de `ExerciseItem`. El ítem «Ver historial» pasa a «Ver ficha»: fuerza → `infoFor = ex`; cardio → `onOpenHistory`. La ficha recibe `sessions[exerciseKey(name, gear)]` y `onOpenHistory`.
- [ ] Compilar, tests, probar en emulador (pestaña, ficha con marcas, ⋮ del día), commit.
