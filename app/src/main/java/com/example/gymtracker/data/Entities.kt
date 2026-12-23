package com.example.gymtracker.data

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

/**
 * Una "hoja" es una tabla de ejercicios. Puede ser un día concreto del calendario
 * o una plantilla (día tipo). Las dos se guardan igual, así el mismo editor sirve para ambas.
 */
object SheetKind {
    const val DAY = 0
    const val TEMPLATE = 1
}

/** De fuerza (series con repeticiones y peso) o de cardio (solo minutos). */
object ExerciseKind {
    const val STRENGTH = 0
    const val CARDIO = 1
}

// Los campos con defaultValue se añadieron en la versión 2 de la base de datos: el valor por defecto
// es el que reciben los datos que ya existían al actualizar la app.

@Entity(
    tableName = "sheets",
    indices = [Index(value = ["kind", "date"], unique = true)],
)
data class SheetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kind: Int,
    /** LocalDate.toEpochDay() en los días; null en las plantillas. */
    val date: Long?,
    val name: String,
    val colorArgb: Long,
    /** Nota del día o de la plantilla. */
    @ColumnInfo(defaultValue = "") val note: String = "",
    /**
     * Versión 3. En un día: la plantilla que se cargó en él o que se creó a partir de él.
     */
    val templateId: Long? = null,
)

@Entity(
    tableName = "exercises",
    foreignKeys = [
        ForeignKey(
            entity = SheetEntity::class,
            parentColumns = ["id"],
            childColumns = ["sheetId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("sheetId")],
)
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sheetId: Long,
    val position: Int,
    val name: String,
    /** Material ("Barra", "Polea"…); vacío en cardio. */
    val gear: String,
    @ColumnInfo(defaultValue = "0") val kind: Int = ExerciseKind.STRENGTH,
    @ColumnInfo(defaultValue = "") val note: String = "",
)

/** Una serie. Un ejercicio de cardio tiene una sola, que guarda los minutos y si está hecho. */
@Entity(
    tableName = "sets",
    foreignKeys = [
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("exerciseId")],
)
data class SetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseId: Long,
    val position: Int,
    val reps: Int,
    val weight: Double,
    val done: Boolean = false,
    @ColumnInfo(defaultValue = "0") val minutes: Int = 0,
)

data class ExerciseWithSets(
    @Embedded val exercise: ExerciseEntity,
    @Relation(parentColumn = "id", entityColumn = "exerciseId")
    val sets: List<SetEntity>,
)

data class SheetWithExercises(
    @Embedded val sheet: SheetEntity,
    @Relation(entity = ExerciseEntity::class, parentColumn = "id", entityColumn = "sheetId")
    val exercises: List<ExerciseWithSets>,
)

/** Un ejercicio ya usado, para autocompletar el nombre. */
data class ExerciseNameRow(val name: String, val gear: String, val kind: Int)

/** La nota que tenía un ejercicio en un día anterior. */
data class PastNoteRow(val note: String, val date: Long)

/**
 * Versión 4. Músculos que el usuario marcó en un ejercicio propio (los de la lista ya los trae la app).
 * [key] es [exerciseKey] del ejercicio; los músculos van como "PECHO,TRICEPS" (nombres de [Muscle]).
 */
@Entity(tableName = "custom_muscles")
data class CustomMusclesEntity(
    @PrimaryKey val key: String,
    val primary: String,
    val secondary: String,
)
