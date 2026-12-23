package com.example.gymtracker.ui.sheet

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gymtracker.data.Exercise
import com.example.gymtracker.data.ExerciseKind
import com.example.gymtracker.data.ExerciseSuggestion
import com.example.gymtracker.data.Gear
import com.example.gymtracker.data.PastNote
import com.example.gymtracker.data.WorkSet
import com.example.gymtracker.data.matchSuggestions
import com.example.gymtracker.data.MuscleSelection
import com.example.gymtracker.data.exerciseInfo
import com.example.gymtracker.data.exerciseKey
import com.example.gymtracker.data.sessionsFor
import com.example.gymtracker.ui.exercise.CatalogPicker
import com.example.gymtracker.ui.exercise.ExerciseInfoSheet
import com.example.gymtracker.ui.exercise.MuscleEditorDialog
import com.example.gymtracker.ui.components.AddNoteButton
import com.example.gymtracker.ui.components.CheckSquare
import com.example.gymtracker.ui.components.GymIcons
import com.example.gymtracker.ui.components.NoteDialog
import com.example.gymtracker.ui.components.PlatesMini
import com.example.gymtracker.ui.formatKg
import com.example.gymtracker.ui.rangeText
import com.example.gymtracker.ui.shortDate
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

private const val MAX_MINUTES = 999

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
private fun EditableNumber(text: String, label: String, width: Dp, onClick: () -> Unit) {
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

/**
 * Una fila de la tabla: el ejercicio y, desplegado, sus series (o sus minutos si es de cardio) y su nota.
 * [dragHandle] va en la fila del ejercicio: manteniéndola pulsada se arrastra para cambiar el orden.
 */
@Composable
fun ExerciseItem(
    exercise: Exercise,
    index: Int,
    expanded: Boolean,
    showChecks: Boolean,
    pastNote: PastNote?,
    dragging: Boolean,
    dragHandle: Modifier,
    onToggleExpanded: () -> Unit,
    onToggleDone: () -> Unit,
    onToggleSet: (WorkSet) -> Unit,
    onEditSet: (Int, EditField) -> Unit,
    onEditMinutes: () -> Unit,
    onDuplicateSet: (WorkSet) -> Unit,
    onDeleteSet: (WorkSet) -> Unit,
    onAddSet: () -> Unit,
    onEditNote: () -> Unit,
    onEdit: () -> Unit,
    /** "Ver ficha": la ficha en fuerza, el historial en cardio. */
    onInfo: () -> Unit,
    onDelete: () -> Unit,
) {
    val sets = exercise.sets
    Column(
        Modifier
            .fillMaxWidth()
            .background(
                when {
                    dragging -> Gym.Line
                    expanded -> Gym.Surface
                    else -> Color.Transparent
                },
            )
            .animateContentSize(),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(60.dp)
                .then(dragHandle)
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
                    Text(
                        if (exercise.isCardio) "Cardio" else exercise.gear,
                        color = Gym.Muted,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        maxLines = 1,
                    )
                    if (exercise.usesBarbell && !expanded && sets.isNotEmpty()) {
                        PlatesMini(sets.maxOf { it.weight })
                    }
                }
            }
            if (exercise.isCardio) {
                // El cardio no tiene series ni peso: los minutos ocupan las tres columnas.
                NumberText("${exercise.minutes} min", Modifier.width(ColSeries + ColReps + ColKg).padding(start = 6.dp))
            } else {
                // El hueco a la izquierda de cada número evita que los rangos se peguen ("6–10" "60–82,5").
                NumberText("${sets.size}", Modifier.width(ColSeries).padding(start = 6.dp))
                NumberText(rangeText(sets.map { it.reps }) { it.toString() }, Modifier.width(ColReps).padding(start = 8.dp))
                NumberText(rangeText(sets.map { it.weight }, ::formatKg), Modifier.width(ColKg).padding(start = 8.dp))
            }
            RowMenu("Opciones de ${exercise.name}") { close ->
                DropdownMenuItem(text = { Text("Editar ejercicio") }, onClick = { close(); onEdit() })
                DropdownMenuItem(text = { Text("Ver ficha") }, onClick = { close(); onInfo() })
                DropdownMenuItem(
                    text = { Text("Eliminar ejercicio", color = Gym.Danger) },
                    onClick = { close(); onDelete() },
                )
            }
        }

        if (expanded) {
            Column(Modifier.padding(start = RowStart, end = RowEnd, bottom = 4.dp)) {
                if (exercise.isCardio) {
                    Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
                        Spacer(Modifier.width(ColCheck))
                        Text("Tiempo", color = Gym.Muted, modifier = Modifier.weight(1f))
                        EditableNumber("${exercise.minutes} min", "Cambiar los minutos", ColReps + ColKg, onEditMinutes)
                        Spacer(Modifier.width(ColMenu))
                    }
                } else {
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
                }

                // "Añadir serie" y, si aún no hay nota, "Añadir nota" en la misma fila.
                Row(
                    Modifier.padding(start = ColCheck - 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (!exercise.isCardio) {
                        Row(
                            Modifier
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
                    if (exercise.note.isBlank()) {
                        AddNoteButton("Añadir nota", onEditNote, Modifier.padding(start = 8.dp))
                    }
                }

                ExerciseNotes(exercise.note, pastNote, onEditNote)
            }
        }
        HorizontalDivider(color = Gym.Line)
    }
}

/** La nota del ejercicio (se toca para cambiarla) y la de la última vez, si es distinta. */
@Composable
private fun ExerciseNotes(note: String, pastNote: PastNote?, onEdit: () -> Unit) {
    val showPast = pastNote != null && pastNote.text != note.trim()
    if (note.isBlank() && !showPast) return
    Column(
        Modifier.padding(start = ColCheck, end = 12.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (note.isNotBlank()) {
            Text(
                note,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClickLabel = "Editar nota", role = Role.Button, onClick = onEdit)
                    .padding(vertical = 4.dp),
            )
        }
        if (showPast) {
            Text("${shortDate(pastNote!!.date)}: ${pastNote.text}", color = Gym.Muted, fontSize = 14.sp, lineHeight = 19.sp)
        }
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

@Composable
private fun chipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = Gym.Text,
    selectedLabelColor = Gym.Background,
    labelColor = Gym.Text,
)

/**
 * Diálogo para crear o editar un ejercicio: nombre (con sugerencias de los ya usados y de la lista,
 * y «Ver lista» para elegir de ella),
 * fuerza o cardio y, si es de fuerza, el material.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseDialog(
    title: String,
    confirmLabel: String,
    initialName: String,
    initialGear: String,
    initialKind: Int,
    suggestions: List<ExerciseSuggestion>,
    onConfirm: (name: String, gear: String, kind: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(initialName, TextRange(initialName.length)))
    }
    var gear by rememberSaveable { mutableStateOf(initialGear.ifBlank { Gear.BARBELL }) }
    var kind by rememberSaveable { mutableIntStateOf(initialKind) }
    // El nombre elegido (de una sugerencia, de la lista o el que ya tenía): la lista no sale
    // hasta que se vuelve a escribir.
    var chosen by rememberSaveable { mutableStateOf(initialName.takeIf { it.isNotBlank() }) }
    val matches = remember(name.text, suggestions, gear, kind, chosen) {
        if (name.text == chosen) emptyList()
        else matchSuggestions(name.text, suggestions, gear = if (kind == ExerciseKind.CARDIO) "" else gear)
    }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    var picking by rememberSaveable { mutableStateOf(false) }

    fun choose(text: String) {
        name = TextFieldValue(text, TextRange(text.length))
        chosen = text
    }

    if (picking) {
        CatalogPicker(
            onPick = { e ->
                choose(e.name)
                gear = e.gear
                kind = ExerciseKind.STRENGTH
                picking = false
            },
            onDismiss = { picking = false },
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Gym.Surface,
        title = { Text(title) },
        text = {
            // El diálogo es otra ventana: su teclado y su foco se cogen aquí dentro.
            val keyboard = LocalSoftwareKeyboardController.current
            val focusManager = LocalFocusManager.current
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Nombre") },
                        placeholder = { Text("Press banca") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focus),
                    )
                    if (matches.isNotEmpty()) {
                        Column(
                            Modifier
                                .padding(top = 6.dp)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Gym.Background),
                        ) {
                            matches.forEach { s ->
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(44.dp)
                                        .clickable(onClickLabel = "Usar ${s.name}") {
                                            choose(s.name)
                                            keyboard?.hide()
                                            focusManager.clearFocus()
                                            kind = s.kind
                                            if (s.kind == ExerciseKind.STRENGTH && s.gear.isNotBlank()) gear = s.gear
                                        }
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    // "Press de hombro | Mancuernas": el mismo nombre con otro material es otro ejercicio.
                                    Text(
                                        buildAnnotatedString {
                                            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(s.name) }
                                            withStyle(SpanStyle(color = Gym.Muted)) {
                                                append(" | " + if (s.kind == ExerciseKind.CARDIO) "Cardio" else s.gear)
                                            }
                                        },
                                        Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                    TextButton(onClick = { picking = true }, modifier = Modifier.padding(top = 2.dp)) {
                        Icon(GymIcons.ListLines, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Ver lista")
                    }
                }
                Text("Tipo", color = Gym.Muted, style = GymText.Label)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(ExerciseKind.STRENGTH to "Fuerza", ExerciseKind.CARDIO to "Cardio").forEach { (k, label) ->
                        FilterChip(
                            selected = kind == k,
                            onClick = { kind = k },
                            label = { Text(label) },
                            colors = chipColors(),
                        )
                    }
                }
                if (kind == ExerciseKind.STRENGTH) {
                    Text("Material", color = Gym.Muted, style = GymText.Label)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Gear.all.forEach { g ->
                            FilterChip(
                                selected = g == gear,
                                onClick = { gear = g },
                                label = { Text(g) },
                                colors = chipColors(),
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name.text, if (kind == ExerciseKind.CARDIO) "" else gear, kind) },
                enabled = name.text.isNotBlank(),
            ) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

/** Minutos de un ejercicio de cardio: se escriben o se ajustan de 5 en 5. */
@Composable
fun MinutesDialog(exerciseName: String, initial: Int, onSave: (Int) -> Unit, onDismiss: () -> Unit) {
    var text by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue("$initial", TextRange(0, "$initial".length)))
    }
    val minutes = text.text.toIntOrNull()
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }

    fun step(delta: Int) {
        val value = ((minutes ?: 0) + delta).coerceIn(0, MAX_MINUTES).toString()
        text = TextFieldValue(value, TextRange(value.length))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Gym.Surface,
        title = { Text("Tiempo de $exerciseName") },
        text = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { step(-5) }, contentPadding = PaddingValues(horizontal = 12.dp)) {
                    Text("−5", fontWeight = FontWeight.Bold, color = Gym.Text)
                }
                OutlinedTextField(
                    value = text,
                    onValueChange = { v -> if (v.text.length <= 3 && v.text.all(Char::isDigit)) text = v },
                    suffix = { Text("min") },
                    singleLine = true,
                    textStyle = GymText.Number.copy(textAlign = TextAlign.Center),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focus)
                        .semantics { contentDescription = "Minutos" },
                )
                OutlinedButton(onClick = { step(5) }, contentPadding = PaddingValues(horizontal = 12.dp)) {
                    Text("+5", fontWeight = FontWeight.Bold, color = Gym.Text)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { minutes?.let(onSave) }, enabled = minutes != null) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
fun ConfirmDialog(
    title: String,
    text: String? = null,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Gym.Surface,
        title = { Text(title) },
        text = text?.let { { Text(it, color = Gym.Muted) } },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirmLabel, color = Gym.Danger) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

private sealed interface ExerciseDialogState {
    data object Add : ExerciseDialogState
    data class Edit(val exercise: Exercise) : ExerciseDialogState
}

/**
 * La lista completa de una hoja: ejercicios desplegables que se pueden arrastrar para ordenarlos,
 * "Añadir ejercicio" y todos sus diálogos (crear/editar/borrar ejercicio, notas, minutos y "Cambiar peso").
 */
@Composable
fun SheetExerciseList(
    exercises: List<Exercise>,
    expanded: Set<Long>,
    showChecks: Boolean,
    vm: SheetEditorViewModel,
    onOpenHistory: (name: String, gear: String) -> Unit,
    modifier: Modifier = Modifier,
    emptyContent: (@Composable () -> Unit)? = null,
) {
    val editing by vm.editing.collectAsStateWithLifecycle()
    val pastNotes by vm.pastNotes.collectAsStateWithLifecycle()
    val suggestions by vm.suggestions.collectAsStateWithLifecycle()
    var dialog by remember { mutableStateOf<ExerciseDialogState?>(null) }
    var toDelete by remember { mutableStateOf<Exercise?>(null) }
    var noteFor by remember { mutableStateOf<Exercise?>(null) }
    var minutesFor by remember { mutableStateOf<Exercise?>(null) }
    val customMuscles by vm.customMuscles.collectAsStateWithLifecycle()
    val sessions by vm.sessions.collectAsStateWithLifecycle()
    var infoFor by remember { mutableStateOf<Exercise?>(null) }
    var musclesFor by remember { mutableStateOf<Exercise?>(null) }

    // Mientras se arrastra (y hasta que la base de datos guarda el cambio) se enseña este orden.
    val localOrder = remember { mutableStateOf<List<Long>?>(null) }
    val currentExercises by rememberUpdatedState(exercises)
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val reorder = remember(listState) {
        ReorderState(
            listState = listState,
            scope = scope,
            onStart = { localOrder.value = currentExercises.map { it.id } },
            onMove = { from, to ->
                localOrder.value = localOrder.value?.toMutableList()?.apply {
                    val i = indexOf(from)
                    val j = indexOf(to)
                    if (i >= 0 && j >= 0) add(j, removeAt(i))
                }
            },
            onDrop = {
                val order = localOrder.value
                if (order == null || order == currentExercises.map { it.id }) localOrder.value = null
                else vm.reorder(order)
            },
        )
    }
    LaunchedEffect(exercises) {
        val order = localOrder.value ?: return@LaunchedEffect
        val ids = exercises.map { it.id }
        if (reorder.draggingKey == null && (ids == order || ids.toSet() != order.toSet())) localOrder.value = null
    }
    val shown = localOrder.value?.let { order ->
        val byId = exercises.associateBy { it.id }
        order.mapNotNull { byId[it] } + exercises.filter { it.id !in order }
    } ?: exercises

    LazyColumn(modifier, state = listState) {
        if (shown.isEmpty() && emptyContent != null) {
            item(key = "empty") { emptyContent() }
        }
        itemsIndexed(shown, key = { _, e -> e.id }) { index, ex ->
            val dragging = reorder.draggingKey == ex.id
            Box(
                if (dragging) {
                    Modifier
                        .zIndex(1f)
                        .graphicsLayer { translationY = reorder.offset }
                } else {
                    Modifier.animateItem(fadeInSpec = null, fadeOutSpec = null)
                },
            ) {
                ExerciseItem(
                    exercise = ex,
                    index = index,
                    expanded = ex.id in expanded,
                    showChecks = showChecks,
                    pastNote = pastNotes[ex.id],
                    dragging = dragging,
                    dragHandle = Modifier.pointerInput(ex.id) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                reorder.start(ex.id)
                            },
                            onDragEnd = { reorder.end() },
                            onDragCancel = { reorder.end() },
                            onDrag = { change, amount ->
                                change.consume()
                                reorder.drag(amount.y)
                            },
                        )
                    },
                    onToggleExpanded = { vm.toggleExpanded(ex.id) },
                    onToggleDone = { vm.toggleExercise(ex) },
                    onToggleSet = { vm.toggleSet(it) },
                    onEditSet = { i, field -> vm.startEdit(ex, i, field) },
                    onEditMinutes = { minutesFor = ex },
                    onDuplicateSet = { vm.duplicateSet(ex.id, it.id) },
                    onDeleteSet = { vm.deleteSet(it.id) },
                    onAddSet = { vm.addSet(ex.id) },
                    onEditNote = { noteFor = ex },
                    onEdit = { dialog = ExerciseDialogState.Edit(ex) },
                    onInfo = { if (ex.isCardio) onOpenHistory(ex.name, ex.gear) else infoFor = ex },
                    onDelete = { toDelete = ex },
                )
            }
        }
        item(key = "add") { AddExerciseRow { dialog = ExerciseDialogState.Add } }
    }

    when (val d = dialog) {
        ExerciseDialogState.Add -> ExerciseDialog(
            title = "Nuevo ejercicio",
            confirmLabel = "Añadir",
            initialName = "",
            initialGear = Gear.BARBELL,
            initialKind = ExerciseKind.STRENGTH,
            suggestions = suggestions,
            onConfirm = { name, gear, kind -> vm.addExercise(name, gear, kind); dialog = null },
            onDismiss = { dialog = null },
        )
        is ExerciseDialogState.Edit -> ExerciseDialog(
            title = "Editar ejercicio",
            confirmLabel = "Guardar",
            initialName = d.exercise.name,
            initialGear = d.exercise.gear,
            initialKind = d.exercise.kind,
            suggestions = suggestions,
            onConfirm = { name, gear, kind -> vm.editExercise(d.exercise.id, name, gear, kind); dialog = null },
            onDismiss = { dialog = null },
        )
        null -> Unit
    }

    infoFor?.let { ex ->
        val info = exerciseInfo(ex.name, ex.gear, customMuscles)
        ExerciseInfoSheet(
            info = info,
            onEditMuscles = if (info.catalog == null) ({ musclesFor = ex }) else null,
            onDismiss = { infoFor = null },
            sessions = sessionsFor(ex.name, ex.gear, sessions),
            onOpenHistory = { infoFor = null; onOpenHistory(ex.name, ex.gear) },
        )
    }

    musclesFor?.let { ex ->
        MuscleEditorDialog(
            exerciseName = ex.name,
            initial = customMuscles[exerciseKey(ex.name, ex.gear)] ?: MuscleSelection(),
            onSave = { vm.setCustomMuscles(ex.name, ex.gear, it); musclesFor = null },
            onDismiss = { musclesFor = null },
        )
    }

    toDelete?.let { ex ->
        ConfirmDialog(
            title = "¿Eliminar ${ex.name}?",
            confirmLabel = "Eliminar",
            onConfirm = { vm.deleteExercise(ex.id); toDelete = null },
            onDismiss = { toDelete = null },
        )
    }

    noteFor?.let { ex ->
        NoteDialog(
            title = "Nota de ${ex.name}",
            initial = ex.note,
            onSave = { vm.setExerciseNote(ex.id, it); noteFor = null },
            onDismiss = { noteFor = null },
        )
    }

    minutesFor?.let { ex ->
        MinutesDialog(
            exerciseName = ex.name,
            initial = ex.minutes,
            onSave = { vm.setMinutes(ex, it); minutesFor = null },
            onDismiss = { minutesFor = null },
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
