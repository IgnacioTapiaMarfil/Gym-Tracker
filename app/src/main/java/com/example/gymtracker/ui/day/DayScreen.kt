package com.example.gymtracker.ui.day

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gymtracker.data.Sheet
import com.example.gymtracker.ui.components.ColorBar
import com.example.gymtracker.ui.components.GymIcons
import com.example.gymtracker.ui.components.IconBtn
import com.example.gymtracker.ui.components.SurfaceButton
import com.example.gymtracker.ui.dayTitle
import com.example.gymtracker.ui.exerciseSummary
import com.example.gymtracker.ui.sheet.SheetExerciseList
import com.example.gymtracker.ui.sheet.TableHeader
import com.example.gymtracker.ui.theme.Gym
import com.example.gymtracker.ui.theme.GymText
import java.time.LocalDate

/** "Hoy: la hoja del día". */
@Composable
fun DayScreen(vm: DayViewModel, onOpenCalendar: (LocalDate) -> Unit) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    val templates by vm.templates.collectAsStateWithLifecycle()
    val expanded by vm.expanded.collectAsStateWithLifecycle()
    val pending by vm.pendingTemplate.collectAsStateWithLifecycle()
    var savingAsTemplate by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    val sheet = ui.sheet
    val exercises = sheet?.exercises.orEmpty()

    LaunchedEffect(ui.date, sheet?.id) {
        if (exercises.isNotEmpty()) vm.expandFirstIfNone(exercises)
    }

    Column(Modifier.fillMaxSize()) {
        // Cabecera: día anterior / fecha / día siguiente
        Column(
            Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 0.dp),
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
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    // Se encoge si el nombre es largo ("Sin entrenamiento").
                    BasicText(
                        when {
                            sheet != null && exercises.isNotEmpty() -> sheet.name
                            ui.loading -> ""
                            else -> "Sin entrenamiento"
                        },
                        style = GymText.Display.copy(color = Gym.Text),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        autoSize = TextAutoSize.StepBased(minFontSize = 28.sp, maxFontSize = 44.sp),
                    )
                    Text(
                        if (exercises.isEmpty()) "Día vacío"
                        else "${sheet!!.doneSets} de ${sheet.allSets.size} series hechas",
                        color = Gym.Muted,
                        maxLines = 1,
                    )
                }
                TemplateMenu(
                    templates = templates,
                    canSaveDay = exercises.isNotEmpty(),
                    onPick = vm::chooseTemplate,
                    onSaveDay = { savingAsTemplate = true },
                )
            }
        }

        TableHeader()
        SheetExerciseList(
            exercises = exercises,
            expanded = expanded,
            showChecks = true,
            vm = vm,
            modifier = Modifier.weight(1f),
            emptyContent = if (ui.loading) null else {
                {
                    Text(
                        "Este día está vacío. Elige una plantilla arriba o añade el primer ejercicio.",
                        color = Gym.Muted,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp),
                    )
                }
            },
        )
    }

    pending?.let { template ->
        AlertDialog(
            onDismissRequest = vm::cancelTemplate,
            containerColor = Gym.Surface,
            title = { Text("¿Cargar ${template.name}?") },
            text = { Text("Este día ya tiene ejercicios. Puedes sustituirlos o añadir los de la plantilla al final.", color = Gym.Muted) },
            confirmButton = { TextButton(onClick = { vm.confirmTemplate(replace = true) }) { Text("Sustituir") } },
            dismissButton = {
                Row {
                    TextButton(onClick = vm::cancelTemplate) { Text("Cancelar") }
                    TextButton(onClick = { vm.confirmTemplate(replace = false) }) { Text("Añadir") }
                }
            },
        )
    }

    if (savingAsTemplate && sheet != null) {
        SaveTemplateDialog(
            initialName = sheet.name,
            onSave = { name ->
                savingAsTemplate = false
                vm.saveAsTemplate(name) {
                    Toast.makeText(context, "Plantilla «$name» guardada", Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { savingAsTemplate = false },
        )
    }
}

/** Botón "Plantilla" con el desplegable de plantillas (sustituye a "Copiar día" del diseño). */
@Composable
private fun TemplateMenu(
    templates: List<Sheet>,
    canSaveDay: Boolean,
    onPick: (Sheet) -> Unit,
    onSaveDay: () -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    Box {
        SurfaceButton("Plantilla", { open = true }, icon = GymIcons.Templates, trailingIcon = GymIcons.ChevronDown)
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, containerColor = Gym.Surface) {
            if (templates.isEmpty()) {
                DropdownMenuItem(text = { Text("Aún no tienes plantillas", color = Gym.Muted) }, onClick = {}, enabled = false)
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
                text = { Text("Guardar este día como plantilla") },
                enabled = canSaveDay,
                onClick = { open = false; onSaveDay() },
            )
        }
    }
}

@Composable
private fun SaveTemplateDialog(initialName: String, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Gym.Surface,
        title = { Text("Guardar como plantilla") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nombre de la plantilla") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = { TextButton(onClick = { onSave(name) }, enabled = name.isNotBlank()) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
