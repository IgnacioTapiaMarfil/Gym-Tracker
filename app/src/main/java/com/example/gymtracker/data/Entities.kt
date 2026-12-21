package com.example.gymtracker.data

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
    val gear: String,
)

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
