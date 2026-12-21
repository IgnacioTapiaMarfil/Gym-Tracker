package com.example.gymtracker.ui.sheet

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gymtracker.data.Exercise
import com.example.gymtracker.data.Gear
import com.example.gymtracker.data.WorkSet
import com.example.gymtracker.ui.components.CheckSquare
import com.example.gymtracker.ui.components.GymIcons
import com.example.gymtracker.ui.components.PlatesMini
import com.example.gymtracker.ui.formatKg
import com.example.gymtracker.ui.rangeText
import com.example.gymtracker.ui.theme.Gym
import com.example.gymtracker.ui.theme.GymText

// Anchos de las columnas de la tabla, iguales en cabecera, ejercicios y series.
private val ColCheck = 44.dp
private val ColSeries = 42.dp
private val ColReps = 56.dp
private val ColKg = 68.dp
// Última columna: el botón ⋮ de cada ejercicio y de cada serie.
private val ColMenu = 40.dp
private val RowStart = 16.dp
private val RowEnd = 4.dp

/** Cabecera: Ejercicio | Series | Reps | Peso (kg). */
@Composable
fun TableHeader(modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .background(Gym.Surface)
            .padding(start = RowStart, end = RowEnd, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val style = GymText.Label
        Spacer(Modifier.width(ColCheck))
        Text("Ejercicio", Modifier.weight(1f), color = Gym.Muted, style = style)
        Text("Series", Modifier.width(ColSeries), color = Gym.Muted, style = style, textAlign = TextAlign.End, maxLines = 1)
        Text("Reps", Modifier.width(ColReps), color = Gym.Muted, style = style, textAlign = TextAlign.End, maxLines = 1)
        Text("Peso (kg)", Modifier.width(ColKg), color = Gym.Muted, style = style, textAlign = TextAlign.End, maxLines = 1, softWrap = false)
        Spacer(Modifier.width(ColMenu))
    }
}

/** Botón ⋮ de la última columna con su desplegable. [content] recibe cómo cerrarlo. */
@Composable
private fun RowMenu(label: String, content: @Composable ColumnScope.(close: () -> Unit) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box(Modifier.width(ColMenu), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(ColMenu, 44.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClickLabel = label, role = Role.Button) { open = true }
                .semantics { contentDescription = label },
            contentAlignment = Alignment.Center,
        ) {
            Icon(GymIcons.More, contentDescription = null, tint = Gym.Muted, modifier = Modifier.size(22.dp))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, containerColor = Gym.Line) {
            content { open = false }
        }
    }
}

/** Número grande de la tabla; se encoge si no cabe ("120–140"). */
@Composable
private fun NumberText(text: String, modifier: Modifier = Modifier) {
    BasicText(
        text = text,
        modifier = modifier,
        style = GymText.Number.copy(color = Gym.Text, textAlign = TextAlign.End),
        maxLines = 1,
        autoSize = TextAutoSize.StepBased(minFontSize = 15.sp, maxFontSize = 24.sp),
    )
}

/** Valor de una serie que se toca para cambiarlo (subrayado, como en el diseño). */
@Composable
private fun EditableNumber(text: String, label: String, width: androidx.compose.ui.unit.Dp, onClick: () -> Unit) {
    Column(
        Modifier
            .width(width)
            .height(44.dp)
            .padding(start = 12.dp)
            .clickable(onClickLabel = label, role = Role.Button, onClick = onClick),
        verticalArrangement = Arrangement.Center,
    ) {
        NumberText(text, Modifier.fillMaxWidth())
        Box(
            Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
                .height(2.dp)
                .background(Gym.Line),
        )
    }
}

@Composable
fun ExerciseItem(
    exercise: Exercise,
    index: Int,
    expanded: Boolean,
    showChecks: Boolean,
    onToggleExpanded: () -> Unit,
    onToggleDone: () -> Unit,
    onToggleSet: (WorkSet) -> Unit,
    onEditSet: (Int, EditField) -> Unit,
    onDuplicateSet: (WorkSet) -> Unit,
    onDeleteSet: (WorkSet) -> Unit,
    onAddSet: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val sets = exercise.sets
    Column(
        Modifier
            .fillMaxWidth()
            .background(if (expanded) Gym.Surface else Color.Transparent)
            .animateContentSize(),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clickable(onClickLabel = if (expanded) "Plegar" else "Desplegar", onClick = onToggleExpanded)
                .padding(start = RowStart, end = RowEnd),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.width(ColCheck), contentAlignment = Alignment.CenterStart) {
                if (showChecks) {
                    CheckSquare(exercise.allDone, onToggleDone, "Marcar ${exercise.name} como hecho")
                } else {
                    Text("${index + 1}", style = GymText.Number, color = Gym.Muted)
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                // Se encoge un poco si el nombre es largo ("Peso muerto rumano").
                BasicText(
                    exercise.name,
                    style = LocalTextStyle.current.merge(
                        TextStyle(color = Gym.Text, fontWeight = FontWeight.SemiBold, fontSize = 17.sp),
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    autoSize = TextAutoSize.StepBased(minFontSize = 14.sp, maxFontSize = 17.sp),
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(exercise.gear, color = Gym.Muted, fontSize = 14.sp, lineHeight = 18.sp, maxLines = 1)
                    if (exercise.usesBarbell && !expanded && sets.isNotEmpty()) {
                        PlatesMini(sets.maxOf { it.weight })
                    }
                }
            }
            // El hueco a la izquierda de cada número evita que los rangos se peguen ("6–10" "60–82,5").
            NumberText("${sets.size}", Modifier.width(ColSeries).padding(start = 6.dp))
            NumberText(rangeText(sets.map { it.reps }) { it.toString() }, Modifier.width(ColReps).padding(start = 8.dp))
            NumberText(rangeText(sets.map { it.weight }, ::formatKg), Modifier.width(ColKg).padding(start = 8.dp))
            RowMenu("Opciones de ${exercise.name}") { close ->
                DropdownMenuItem(text = { Text("Editar ejercicio") }, onClick = { close(); onEdit() })
                DropdownMenuItem(
                    text = { Text("Eliminar ejercicio", color = Gym.Danger) },
                    onClick = { close(); onDelete() },
                )
            }
        }

        if (expanded) {
            Column(Modifier.padding(start = RowStart, end = RowEnd, bottom = 4.dp)) {
                sets.forEachIndexed { i, set ->
                    Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(ColCheck), contentAlignment = Alignment.CenterStart) {
                            if (showChecks) CheckSquare(set.done, { onToggleSet(set) }, "Marcar serie ${i + 1}")
                        }
                        Row(
                            Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text("Serie ${i + 1}", color = Gym.Muted, maxLines = 1)
                            if (exercise.usesBarbell) PlatesMini(set.weight)
                        }
                        Spacer(Modifier.width(ColSeries))
                        EditableNumber("${set.reps}", "Cambiar repeticiones de la serie ${i + 1}", ColReps) {
                            onEditSet(i, EditField.REPS)
                        }
                        EditableNumber(formatKg(set.weight), "Cambiar peso de la serie ${i + 1}", ColKg) {
                            onEditSet(i, EditField.WEIGHT)
                        }
                        RowMenu("Opciones de la serie ${i + 1}") { close ->
                            DropdownMenuItem(text = { Text("Duplicar serie") }, onClick = { close(); onDuplicateSet(set) })
                            DropdownMenuItem(
                                text = { Text("Eliminar serie", color = Gym.Danger) },
                                onClick = { close(); onDeleteSet(set) },
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        Modifier
                            .padding(start = ColCheck - 8.dp)
                            .height(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(role = Role.Button, onClick = onAddSet)
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(GymIcons.Plus, contentDescription = null, tint = Gym.Text, modifier = Modifier.size(18.dp))
                        Text("Añadir serie", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        HorizontalDivider(color = Gym.Line)
    }
}

@Composable
fun AddExerciseRow(onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 17.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Icon(GymIcons.Plus, contentDescription = null, tint = Gym.Text, modifier = Modifier.size(24.dp))
        Text("Añadir ejercicio", fontWeight = FontWeight.SemiBold)
    }
}

/** Diálogo para crear o editar un ejercicio: nombre y material. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseDialog(
    title: String,
    confirmLabel: String,
    initialName: String,
    initialGear: String,
    onConfirm: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    var gear by rememberSaveable { mutableStateOf(initialGear) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Gym.Surface,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre") },
                    placeholder = { Text("Por ejemplo, Press banca") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focus),
                )
                Text("Material", color = Gym.Muted, style = GymText.Label)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Gear.all.forEach { g ->
                        FilterChip(
                            selected = g == gear,
                            onClick = { gear = g },
                            label = { Text(g) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Gym.Text,
                                selectedLabelColor = Gym.Background,
                                labelColor = Gym.Text,
                            ),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name, gear) }, enabled = name.isNotBlank()) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Gym.Surface,
        title = { Text(title) },
        text = { Text(text, color = Gym.Muted) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirmLabel, color = Gym.Danger) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

private sealed interface ExerciseDialogState {
    data object Add : ExerciseDialogState
    data class Edit(val exercise: Exercise) : ExerciseDialogState
}

/**
 * La lista completa de una hoja: ejercicios desplegables, "Añadir ejercicio"
 * y todos sus diálogos (crear/editar/borrar ejercicio y "Cambiar peso").
 */
@Composable
fun SheetExerciseList(
    exercises: List<Exercise>,
    expanded: Set<Long>,
    showChecks: Boolean,
    vm: SheetEditorViewModel,
    modifier: Modifier = Modifier,
    emptyContent: (@Composable () -> Unit)? = null,
) {
    val editing by vm.editing.collectAsStateWithLifecycle()
    var dialog by remember { mutableStateOf<ExerciseDialogState?>(null) }
    var toDelete by remember { mutableStateOf<Exercise?>(null) }

    LazyColumn(modifier) {
        if (exercises.isEmpty() && emptyContent != null) {
            item(key = "empty") { emptyContent() }
        }
        itemsIndexed(exercises, key = { _, e -> e.id }) { index, ex ->
            ExerciseItem(
                exercise = ex,
                index = index,
                expanded = ex.id in expanded,
                showChecks = showChecks,
                onToggleExpanded = { vm.toggleExpanded(ex.id) },
                onToggleDone = { vm.toggleExercise(ex) },
                onToggleSet = { vm.toggleSet(it) },
                onEditSet = { i, field -> vm.startEdit(ex, i, field) },
                onDuplicateSet = { vm.duplicateSet(ex.id, it.id) },
                onDeleteSet = { vm.deleteSet(it.id) },
                onAddSet = { vm.addSet(ex.id) },
                onEdit = { dialog = ExerciseDialogState.Edit(ex) },
                onDelete = { toDelete = ex },
            )
        }
        item(key = "add") { AddExerciseRow { dialog = ExerciseDialogState.Add } }
    }

    when (val d = dialog) {
        ExerciseDialogState.Add -> ExerciseDialog(
            title = "Nuevo ejercicio",
            confirmLabel = "Añadir",
            initialName = "",
            initialGear = Gear.BARBELL,
            onConfirm = { name, gear -> vm.addExercise(name, gear); dialog = null },
            onDismiss = { dialog = null },
        )
        is ExerciseDialogState.Edit -> ExerciseDialog(
            title = "Editar ejercicio",
            confirmLabel = "Guardar",
            initialName = d.exercise.name,
            initialGear = d.exercise.gear,
            onConfirm = { name, gear -> vm.editExercise(d.exercise.id, name, gear); dialog = null },
            onDismiss = { dialog = null },
        )
        null -> Unit
    }

    toDelete?.let { ex ->
        ConfirmDialog(
            title = "¿Eliminar ${ex.name}?",
            text = "Se borrarán también sus series.",
            confirmLabel = "Eliminar",
            onConfirm = { vm.deleteExercise(ex.id); toDelete = null },
            onDismiss = { toDelete = null },
        )
    }

    editing?.let { target ->
        // Usamos siempre la versión más reciente del ejercicio, por si ha cambiado.
        val exercise = exercises.firstOrNull { it.id == target.exerciseId }
        val set = exercise?.sets?.getOrNull(target.setIndex)
        if (exercise == null || set == null) {
            LaunchedEffect(target) { vm.dismissEdit() }
        } else {
            SetEditorDialog(
                exercise = exercise,
                setIndex = target.setIndex,
                set = set,
                initialField = target.field,
                lastTime = target.lastTime,
                isTemplate = !showChecks,
                onSave = { reps, weight, field, all -> vm.saveSet(exercise.id, set, reps, weight, field, all) },
                onDelete = { vm.deleteSet(set.id) },
                onDismiss = vm::dismissEdit,
            )
        }
    }
}
