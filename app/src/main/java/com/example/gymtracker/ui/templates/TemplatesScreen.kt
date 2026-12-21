package com.example.gymtracker.ui.templates

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gymtracker.data.Sheet
import com.example.gymtracker.data.SheetColors
import com.example.gymtracker.ui.components.ColorBar
import com.example.gymtracker.ui.components.GymIcons
import com.example.gymtracker.ui.components.IconBtn
import com.example.gymtracker.ui.components.NoteDialog
import com.example.gymtracker.ui.components.NoteLine
import com.example.gymtracker.ui.components.PrimaryButton
import com.example.gymtracker.ui.components.SurfaceButton
import com.example.gymtracker.ui.exerciseSummary
import com.example.gymtracker.ui.exercisesText
import com.example.gymtracker.ui.seriesText
import com.example.gymtracker.ui.sheet.ConfirmDialog
import com.example.gymtracker.ui.sheet.SheetExerciseList
import com.example.gymtracker.ui.sheet.TableHeader
import com.example.gymtracker.ui.theme.Gym
import com.example.gymtracker.ui.theme.GymText

@Composable
fun TemplatesScreen(vm: TemplatesViewModel, onOpen: (Long) -> Unit, onUse: (Long) -> Unit) {
    val templates by vm.templates.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 16.dp)) {
            Text("Plantillas", style = GymText.Display)
            Text("Días enteros listos para usar", color = Gym.Muted)
        }
        LazyColumn(Modifier.weight(1f).padding(horizontal = 16.dp)) {
            val list = templates
            if (list != null && list.isEmpty()) {
                item {
                    Text(
                        "Todavía no tienes plantillas. Crea una con el botón de abajo o guarda un día desde la pantalla Hoy.",
                        color = Gym.Muted,
                        modifier = Modifier.padding(vertical = 16.dp),
                    )
                }
            }
            items(list.orEmpty(), key = { it.id }) { t ->
                TemplateRow(t, onOpen = { onOpen(t.id) }, onUse = { onUse(t.id) })
            }
        }
        PrimaryButton(
            "Nueva plantilla",
            { vm.create(onOpen) },
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            height = 50.dp,
        )
    }
}

@Composable
private fun TemplateRow(template: Sheet, onOpen: () -> Unit, onUse: () -> Unit) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClickLabel = "Editar ${template.name}", onClick = onOpen)
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            ColorBar(template.colorArgb)
            Column(Modifier.weight(1f)) {
                Text(template.name.ifBlank { "Sin nombre" }, style = GymText.ItemTitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    exerciseSummary(template.exercises.map { it.name }),
                    color = Gym.Muted,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            SurfaceButton("Usar", onUse, Modifier.semantics { contentDescription = "Usar ${template.name} hoy" })
        }
        HorizontalDivider(color = Gym.Line)
    }
}

/**
 * Editor de una plantilla: nombre, color y la misma tabla de ejercicios que un día.
 * Con [focusName] (recién guardada desde un día) el nombre sale seleccionado y con el teclado abierto.
 */
@Composable
fun TemplateEditorScreen(
    vm: TemplateEditorViewModel,
    focusName: Boolean,
    onBack: () -> Unit,
    onOpenHistory: (String) -> Unit,
) {
    val sheet by vm.sheet.collectAsStateWithLifecycle()
    val expanded by vm.expanded.collectAsStateWithLifecycle()
    val s = sheet ?: return
    var name by rememberSaveable(s.id, stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(s.name, if (focusName) TextRange(0, s.name.length) else TextRange(s.name.length)))
    }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    var editingNote by rememberSaveable { mutableStateOf(false) }
    val nameFocus = remember { FocusRequester() }
    var focusDone by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (focusName && !focusDone) {
            focusDone = true
            nameFocus.requestFocus()
        }
    }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconBtn(GymIcons.ArrowLeft, "Volver", onBack)
            Spacer(Modifier.weight(1f))
            IconBtn(GymIcons.Trash, "Eliminar plantilla", { confirmDelete = true }, tint = Gym.Muted)
        }
        Column(
            Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            BasicTextField(
                value = name,
                onValueChange = {
                    if (it.text != name.text) vm.rename(it.text)
                    name = it
                },
                textStyle = GymText.Display.copy(color = Gym.Text),
                cursorBrush = SolidColor(Gym.Text),
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(nameFocus)
                    .semantics { contentDescription = "Nombre de la plantilla" },
                decorationBox = { inner ->
                    Box {
                        if (name.text.isEmpty()) Text("Nombre de la plantilla", style = GymText.Display, color = Gym.Faint)
                        inner()
                    }
                },
            )
            Text(
                "${exercisesText(s.exercises.size)} · ${seriesText(s.allSets.size)}",
                color = Gym.Muted,
            )
            NoteLine(s.note, "Nota de la plantilla", onEdit = { editingNote = true })
            ColorPicker(selected = s.colorArgb, onPick = vm::recolor)
        }
        TableHeader()
        SheetExerciseList(
            exercises = s.exercises,
            expanded = expanded,
            showChecks = false,
            vm = vm,
            onOpenHistory = onOpenHistory,
            modifier = Modifier.weight(1f),
        )
    }

    if (editingNote) {
        NoteDialog(
            title = "Nota de la plantilla",
            initial = s.note,
            onSave = { vm.setSheetNote(it); editingNote = false },
            onDismiss = { editingNote = false },
        )
    }

    if (confirmDelete) {
        ConfirmDialog(
            title = "¿Eliminar ${s.name.ifBlank { "esta plantilla" }}?",
            text = "Los días en los que ya la usaste no cambian.",
            confirmLabel = "Eliminar",
            onConfirm = { confirmDelete = false; vm.delete(onBack) },
            onDismiss = { confirmDelete = false },
        )
    }
}

/** Selector de color: dos filas de seis. */
@Composable
private fun ColorPicker(selected: Long, onPick: (Long) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SheetColors.all.withIndex().chunked(6).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { (i, color) ->
                    val isSelected = color == selected
                    Box(
                        Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(3.dp, if (isSelected) Gym.Text else Color.Transparent, RoundedCornerShape(10.dp))
                            .selectable(selected = isSelected, role = Role.RadioButton) { onPick(color) }
                            .semantics { contentDescription = "Color ${SheetColors.names[i]}" }
                            .padding(6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(color)),
                    )
                }
            }
        }
    }
}
