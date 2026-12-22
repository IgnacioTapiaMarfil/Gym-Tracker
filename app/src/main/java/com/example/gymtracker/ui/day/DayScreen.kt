package com.example.gymtracker.ui.day

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gymtracker.data.Exercise
import com.example.gymtracker.data.Sheet
import com.example.gymtracker.data.SheetColors
import com.example.gymtracker.data.exerciseKey
import com.example.gymtracker.data.nameKey
import com.example.gymtracker.ui.templates.ColorPicker
import com.example.gymtracker.ui.components.ColorBar
import com.example.gymtracker.ui.components.GymIcons
import com.example.gymtracker.ui.components.IconBtn
import com.example.gymtracker.ui.components.NoteDialog
import com.example.gymtracker.ui.components.NoteLine
import com.example.gymtracker.ui.components.SurfaceButton
import com.example.gymtracker.ui.dayShort
import com.example.gymtracker.ui.dayTitle
import com.example.gymtracker.ui.exerciseSummary
import com.example.gymtracker.ui.sheet.SheetExerciseList
import com.example.gymtracker.ui.sheet.TableHeader
import com.example.gymtracker.ui.theme.Gym
import com.example.gymtracker.ui.theme.GymText
import java.time.LocalDate

/** La plantilla del día: la que se cargó en él o, si no, la que se llama igual que el día. */
private fun templateOf(day: Sheet?, templates: List<Sheet>): Sheet? {
    if (day == null) return null
    day.templateId?.let { id -> templates.firstOrNull { it.id == id }?.let { return it } }
    val name = nameKey(day.name)
    return templates.firstOrNull { nameKey(it.name) == name }
}

/**
 * Si el día tiene otros ejercicios que la plantilla (uno más, uno menos, otro orden…).
 * Las series no cuentan: cada día salen de la última vez que hiciste el ejercicio.
 */
private fun differsFrom(day: Sheet, template: Sheet): Boolean {
    fun key(e: Exercise) = exerciseKey(e.name, e.gear) to e.kind
    return day.exercises.map(::key) != template.exercises.map(::key)
}

/** "Hoy: la hoja del día". */
@Composable
fun DayScreen(
    vm: DayViewModel,
    onOpenCalendar: (LocalDate) -> Unit,
    onOpenHistory: (name: String, gear: String) -> Unit,
) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    val templates by vm.templates.collectAsStateWithLifecycle()
    val expanded by vm.expanded.collectAsStateWithLifecycle()
    val pending by vm.pendingTemplate.collectAsStateWithLifecycle()
    var editingNote by rememberSaveable { mutableStateOf(false) }

    val sheet = ui.sheet
    val exercises = sheet?.exercises.orEmpty()
    val linkedTemplate = templateOf(sheet, templates)
    val canUpdate = sheet != null && linkedTemplate != null && exercises.isNotEmpty() && differsFrom(sheet, linkedTemplate)
    var savingTemplate by rememberSaveable { mutableStateOf(false) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var confirmUpdate by rememberSaveable { mutableStateOf(false) }
    val routineAsked by vm.routineAsked.collectAsStateWithLifecycle()
    // Día vacío y sin rutina: se pregunta qué rutina hacer (una vez por día).
    val askRoutine = !ui.loading && exercises.isEmpty() && sheet?.templateId == null && ui.date !in routineAsked
    // "Nueva rutina": 1 = ¿guardar para otros días?, 2 = nombre y color.
    var newRoutineStep by rememberSaveable { mutableStateOf(0) }
    // El día enseña su propio nombre (si tiene ejercicios o rutina) y se puede cambiar, junto con su color.
    val canEditDay = sheet != null && (exercises.isNotEmpty() || sheet.templateId != null)
    var editingDay by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(ui.date, sheet?.id) {
        if (exercises.isNotEmpty()) vm.expandFirstIfNone(exercises)
    }

    Column(Modifier.fillMaxSize()) {
        // Cabecera: nombre del día con Rutina y papelera; debajo, día anterior / fecha / día siguiente
        Column(
            Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    // Se encoge si el nombre es largo ("Sin entrenamiento").
                    BasicText(
                        when {
                            canEditDay -> sheet!!.name
                            ui.loading -> ""
                            else -> "Sin entrenamiento"
                        },
                        style = GymText.Display.copy(color = Gym.Text),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        autoSize = TextAutoSize.StepBased(minFontSize = 28.sp, maxFontSize = 44.sp),
                        modifier = if (!canEditDay) Modifier else Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClickLabel = "Cambiar nombre y color del día", role = Role.Button) { editingDay = true },
                    )
                    Text(
                        if (exercises.isEmpty()) ""
                        else "${sheet!!.doneSets}/${sheet.allSets.size} series",
                        color = Gym.Muted,
                        maxLines = 1,
                    )
                }
                TemplateMenu(
                    templates = templates,
                    canSaveDay = exercises.isNotEmpty(),
                    linkedTemplate = linkedTemplate?.takeIf { canUpdate },
                    canEditDay = canEditDay,
                    onPick = vm::chooseTemplate,
                    onEditDay = { editingDay = true },
                    onSaveDay = { savingTemplate = true },
                    onUpdateTemplate = { confirmUpdate = true },
                )
                if (sheet != null && (exercises.isNotEmpty() || sheet.note.isNotBlank())) {
                    IconBtn(GymIcons.Trash, "Borrar el día", { confirmDelete = true }, tint = Gym.Faint, boxSize = 32.dp, iconSize = 17.dp)
                }
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconBtn(GymIcons.ChevronLeft, "Día anterior", vm::previousDay)
                Text(
                    dayTitle(ui.date) + if (ui.date == LocalDate.now()) " · hoy" else "",
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClickLabel = "Abrir el calendario", role = Role.Button) { onOpenCalendar(ui.date) }
                        .padding(11.dp),
                )
                IconBtn(GymIcons.ChevronRight, "Día siguiente", vm::nextDay)
            }
            // Aviso en el propio día cuando no coincide con su plantilla.
            if (canUpdate && linkedTemplate != null) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Gym.Surface)
                        .padding(start = 12.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Distinto a «${linkedTemplate.name}»",
                        color = Gym.Muted,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { confirmUpdate = true }) { Text("Actualizar rutina") }
                }
            }
            if (!ui.loading) {
                NoteLine(sheet?.note.orEmpty(), "Nota del día", onEdit = { editingNote = true })
            }
        }

        TableHeader()
        SheetExerciseList(
            exercises = exercises,
            expanded = expanded,
            showChecks = true,
            vm = vm,
            onOpenHistory = onOpenHistory,
            modifier = Modifier.weight(1f),
        )
    }

    if (editingNote) {
        NoteDialog(
            title = "Nota del día",
            initial = sheet?.note.orEmpty(),
            onSave = { vm.setSheetNote(it); editingNote = false },
            onDismiss = { editingNote = false },
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = Gym.Surface,
            title = { Text("¿Borrar el ${dayShort(ui.date).replaceFirstChar { it.lowercase() }}?") },
            text = { Text("No se puede deshacer.", color = Gym.Muted) },
            confirmButton = {
                TextButton(onClick = { vm.deleteDay(); confirmDelete = false }) { Text("Borrar", color = Gym.Danger) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") } },
        )
    }

    if (confirmUpdate && linkedTemplate != null) {
        AlertDialog(
            onDismissRequest = { confirmUpdate = false },
            containerColor = Gym.Surface,
            title = { Text("¿Actualizar ${linkedTemplate.name}?") },
            text = {
                Text(
                    "La rutina pasará a tener los ejercicios de este día.",
                    color = Gym.Muted,
                )
            },
            confirmButton = {
                TextButton(onClick = { vm.updateTemplateFromDay(linkedTemplate.id); confirmUpdate = false }) { Text("Actualizar") }
            },
            dismissButton = { TextButton(onClick = { confirmUpdate = false }) { Text("Cancelar") } },
        )
    }

    if (editingDay && canEditDay) {
        NameColorDialog(
            title = "Este día",
            initialName = sheet!!.name,
            initialColor = sheet.colorArgb,
            onSave = { name, color -> vm.editDay(name, color); editingDay = false },
            onDismiss = { editingDay = false },
        )
    }

    if (savingTemplate && sheet != null) {
        SaveTemplateDialog(
            initialName = sheet.name,
            initialColor = sheet.colorArgb,
            onSave = { name, color -> vm.saveAsTemplate(name, color); savingTemplate = false },
            onDismiss = { savingTemplate = false },
        )
    }

    if (askRoutine && newRoutineStep == 0) {
        RoutinePickerDialog(
            date = ui.date,
            templates = templates,
            onPick = { vm.markRoutineAsked(); vm.chooseTemplate(it) },
            onNew = { vm.markRoutineAsked(); newRoutineStep = 1 },
            onDismiss = vm::markRoutineAsked,
        )
    }

    if (newRoutineStep == 1) {
        AlertDialog(
            onDismissRequest = { newRoutineStep = 0 },
            containerColor = Gym.Surface,
            title = { Text("¿Guardar esta rutina para otros días?") },
            confirmButton = { TextButton(onClick = { newRoutineStep = 2 }) { Text("Sí, guardar") } },
            dismissButton = { TextButton(onClick = { newRoutineStep = 0 }) { Text("Solo hoy") } },
        )
    }

    if (newRoutineStep == 2) {
        SaveTemplateDialog(
            initialName = "",
            initialColor = SheetColors.GREY,
            onSave = { name, color -> vm.startNewRoutine(name, color); newRoutineStep = 0 },
            onDismiss = { newRoutineStep = 0 },
        )
    }

    pending?.let { template ->
        AlertDialog(
            onDismissRequest = vm::cancelTemplate,
            containerColor = Gym.Surface,
            title = { Text("¿Cargar ${template.name}?") },
            text = { Text("El día ya tiene ejercicios.", color = Gym.Muted) },
            confirmButton = { TextButton(onClick = { vm.confirmTemplate(replace = true) }) { Text("Sustituir") } },
            dismissButton = {
                Row {
                    TextButton(onClick = vm::cancelTemplate) { Text("Cancelar") }
                    TextButton(onClick = { vm.confirmTemplate(replace = false) }) { Text("Añadir") }
                }
            },
        )
    }
}

/** "Guardar día como plantilla": nombre y color antes de crearla. */
@Composable
private fun SaveTemplateDialog(
    initialName: String,
    initialColor: Long,
    onSave: (String, Long) -> Unit,
    onDismiss: () -> Unit,
) {
    NameColorDialog(
        title = "Nueva rutina",
        initialName = initialName.takeUnless { it == "Entrenamiento" }.orEmpty(),
        initialColor = if (initialColor == SheetColors.GREY) SheetColors.RED else initialColor,
        onSave = onSave,
        onDismiss = onDismiss,
    )
}

/** Nombre y color, para una rutina nueva o para un día concreto. */
@Composable
private fun NameColorDialog(
    title: String,
    initialName: String,
    initialColor: Long,
    onSave: (String, Long) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    var color by rememberSaveable { mutableStateOf(initialColor) }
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
                    placeholder = { Text("Día de pierna") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                ColorPicker(selected = color, onPick = { color = it }, swatch = 34.dp)
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, color) }, enabled = name.isNotBlank()) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

/** Botón "Plantilla" con el desplegable de plantillas (sustituye a "Copiar día" del diseño). */
@Composable
private fun TemplateMenu(
    templates: List<Sheet>,
    canSaveDay: Boolean,
    linkedTemplate: Sheet?,
    canEditDay: Boolean,
    onPick: (Sheet) -> Unit,
    onEditDay: () -> Unit,
    onSaveDay: () -> Unit,
    onUpdateTemplate: () -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    Box {
        SurfaceButton("Rutina", { open = true }, icon = GymIcons.Templates, trailingIcon = GymIcons.ChevronDown)
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, containerColor = Gym.Surface) {
            if (templates.isEmpty()) {
                DropdownMenuItem(text = { Text("Sin rutinas", color = Gym.Muted) }, onClick = {}, enabled = false)
            }
            templates.forEach { t ->
                DropdownMenuItem(
                    leadingIcon = { ColorBar(t.colorArgb, width = 8.dp, height = 32.dp) },
                    text = {
                        Column {
                            Text(t.name.ifBlank { "Sin nombre" }, fontWeight = FontWeight.SemiBold)
                            Text(
                                exerciseSummary(t.exercises.map { it.name }),
                                color = Gym.Muted,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    },
                    onClick = { open = false; onPick(t) },
                )
            }
            HorizontalDivider(color = Gym.Line)
            DropdownMenuItem(
                text = { Text("Nombre y color del día") },
                enabled = canEditDay,
                onClick = { open = false; onEditDay() },
            )
            DropdownMenuItem(
                text = { Text("Guardar día como rutina") },
                enabled = canSaveDay,
                onClick = { open = false; onSaveDay() },
            )
            // Solo si el día no coincide con su plantilla.
            if (linkedTemplate != null) {
                DropdownMenuItem(
                    text = { Text("Actualizar rutina «${linkedTemplate.name}»") },
                    onClick = { open = false; onUpdateTemplate() },
                )
            }
        }
    }
}

/** "¿Qué rutina vas a hacer hoy?" (o "el martes 23"; "¿Qué rutina hiciste…?" si ya pasó): las rutinas guardadas y, debajo, "Nueva rutina". */
@Composable
private fun RoutinePickerDialog(
    date: LocalDate,
    templates: List<Sheet>,
    onPick: (Sheet) -> Unit,
    onNew: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Gym.Surface,
        title = {
            val day = if (date == LocalDate.now()) "hoy" else "el " + dayShort(date).replaceFirstChar { it.lowercase() }
            Text(if (date < LocalDate.now()) "¿Qué rutina hiciste $day?" else "¿Qué rutina vas a hacer $day?")
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                templates.forEach { t ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onPick(t) }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ColorBar(t.colorArgb, width = 8.dp, height = 32.dp)
                        Column {
                            Text(t.name.ifBlank { "Sin nombre" }, fontWeight = FontWeight.SemiBold)
                            Text(
                                exerciseSummary(t.exercises.map { it.name }),
                                color = Gym.Muted,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                if (templates.isNotEmpty()) HorizontalDivider(color = Gym.Line, modifier = Modifier.padding(vertical = 4.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onNew)
                        .padding(vertical = 12.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(GymIcons.Plus, contentDescription = null, tint = Gym.Text, modifier = Modifier.size(20.dp))
                    Text("Nueva rutina", fontWeight = FontWeight.SemiBold)
                }
            }
        },
        confirmButton = {},
    )
}
