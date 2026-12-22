package com.example.gymtracker.ui.sheet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.gymtracker.data.Exercise
import com.example.gymtracker.data.WorkSet
import com.example.gymtracker.ui.components.Barbell
import com.example.gymtracker.ui.components.CheckSquare
import com.example.gymtracker.ui.components.GearDrawing
import com.example.gymtracker.ui.components.gearDescription
import com.example.gymtracker.ui.components.hasGearDrawing
import com.example.gymtracker.ui.components.GymIcons
import com.example.gymtracker.ui.components.IconBtn
import com.example.gymtracker.ui.components.PrimaryButton
import com.example.gymtracker.ui.components.plateDescription
import com.example.gymtracker.ui.formatKg
import com.example.gymtracker.ui.parseNumber
import com.example.gymtracker.ui.theme.Gym
import com.example.gymtracker.ui.theme.GymText

private const val MAX_KG = 500.0
private const val MAX_REPS = 999

/**
 * Pantalla completa "Cambiar peso" del diseño. También edita las repeticiones
 * (pestañas Repeticiones / Peso) para no tener dos pantallas casi iguales.
 */
@Composable
fun SetEditorDialog(
    exercise: Exercise,
    setIndex: Int,
    set: WorkSet,
    initialField: EditField,
    lastTime: WorkSet?,
    isTemplate: Boolean,
    onSave: (reps: Int, weight: Double, field: EditField, applyToAll: Boolean) -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    var field by rememberSaveable { mutableStateOf(initialField) }
    var weightText by rememberSaveable { mutableStateOf(formatKg(set.weight)) }
    var repsText by rememberSaveable { mutableStateOf(set.reps.toString()) }
    // "fresh": el siguiente número tecleado sustituye al valor en vez de añadirse detrás.
    var fresh by rememberSaveable { mutableStateOf(true) }
    var applyToAll by rememberSaveable { mutableStateOf(false) }

    val isWeight = field == EditField.WEIGHT
    val text = if (isWeight) weightText else repsText
    fun setText(value: String) {
        if (isWeight) weightText = value else repsText = value
    }

    fun type(c: Char) {
        val base = if (fresh) "" else text
        if (c == ',' && (!isWeight || base.contains(','))) return
        if (base.contains(',') && base.substringAfter(',').length >= 2) return
        val next = when {
            base.isEmpty() && c == ',' -> "0,"
            base == "0" && c != ',' -> c.toString()
            else -> base + c
        }
        val limit = if (isWeight) MAX_KG else MAX_REPS.toDouble()
        if (parseNumber(next) > limit || next.length > 6) return
        setText(next)
        fresh = false
    }

    fun backspace() {
        setText(text.dropLast(1).ifEmpty { "0" })
        fresh = false
    }

    fun step(delta: Double) {
        val limit = if (isWeight) MAX_KG else MAX_REPS.toDouble()
        val v = (parseNumber(text) + delta).coerceIn(0.0, limit)
        setText(if (isWeight) formatKg(v) else v.toInt().toString())
        fresh = true
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Surface(Modifier.fillMaxSize(), color = Gym.Background, contentColor = Gym.Text) {
            Column(
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.systemBars)
                    .padding(start = 16.dp, end = 8.dp, top = 12.dp),
            ) {
                // Cabecera
                Row(verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f).padding(top = 4.dp)) {
                        Text("${exercise.name}, serie ${setIndex + 1}", style = GymText.Headline.copy(fontSize = 30.sp, lineHeight = 34.sp))
                        val hint = when {
                            lastTime != null -> "Última vez: ${lastTime.reps} × ${formatKg(lastTime.weight)} kg"
                            isTemplate -> ""
                            else -> "Primera vez"
                        }
                        if (hint.isNotEmpty()) Text(hint, color = Gym.Muted)
                    }
                    IconBtn(GymIcons.Trash, "Eliminar serie", onDelete, tint = Gym.Muted)
                    IconBtn(GymIcons.Close, "Cerrar sin guardar", onDismiss)
                }

                Column(Modifier.weight(1f).padding(end = 8.dp)) {
                    // Pestañas: repeticiones a la izquierda y peso a la derecha, como en la tabla.
                    Row(
                        Modifier
                            .padding(top = 12.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Gym.Surface)
                            .padding(4.dp),
                    ) {
                        listOf(EditField.REPS to "Repeticiones", EditField.WEIGHT to "Peso").forEach { (f, label) ->
                            val selected = field == f
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (selected) Gym.Line else Color.Transparent)
                                    .selectable(selected = selected, role = Role.Tab) { field = f; fresh = true },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = if (selected) Gym.Text else Gym.Muted)
                            }
                        }
                    }

                    // Dibujo de la barra
                    Column(
                        Modifier.weight(1f).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        if (isWeight && exercise.usesBarbell) {
                            val kg = parseNumber(weightText)
                            Barbell(kg, Modifier.fillMaxWidth().height(150.dp))
                            Spacer(Modifier.height(10.dp))
                            Text(plateDescription(kg), color = Gym.Muted, textAlign = TextAlign.Center)
                        } else if (isWeight && !exercise.isCardio && hasGearDrawing(exercise.gear)) {
                            val kg = parseNumber(weightText)
                            GearDrawing(exercise.gear, kg, Modifier.fillMaxWidth().height(170.dp))
                            Spacer(Modifier.height(10.dp))
                            Text(gearDescription(exercise.gear, kg), color = Gym.Muted, textAlign = TextAlign.Center)
                        } else if (isWeight) {
                            Text(exercise.gear, color = Gym.Muted)
                        } else {
                            Text("Peso: ${formatKg(parseNumber(weightText))} kg", color = Gym.Muted)
                        }
                    }

                    // Valor con − y +
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StepButton(if (isWeight) "−2,5" else "−1", if (isWeight) "Quitar 2,5 kilos" else "Quitar una repetición") {
                            step(if (isWeight) -2.5 else -1.0)
                        }
                        Row(
                            Modifier
                                .weight(1f)
                                .semantics { liveRegion = LiveRegionMode.Polite },
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            BasicText(
                                text,
                                Modifier.weight(1f, fill = false),
                                style = GymText.Display.copy(color = Gym.Text, fontSize = 84.sp, lineHeight = 88.sp),
                                maxLines = 1,
                                autoSize = TextAutoSize.StepBased(minFontSize = 36.sp, maxFontSize = 84.sp),
                            )
                            Text(
                                if (isWeight) " kg" else " reps",
                                color = Gym.Muted,
                                style = GymText.Title.copy(fontWeight = FontWeight.SemiBold),
                                modifier = Modifier.padding(bottom = 12.dp),
                            )
                        }
                        StepButton(if (isWeight) "+2,5" else "+1", if (isWeight) "Añadir 2,5 kilos" else "Añadir una repetición") {
                            step(if (isWeight) 2.5 else 1.0)
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Teclado numérico
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("123", "456", "789").forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                row.forEach { c -> Key(c.toString(), Modifier.weight(1f)) { type(c) } }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Key(",", Modifier.weight(1f), label = "Coma", enabled = isWeight) { type(',') }
                            Key("0", Modifier.weight(1f)) { type('0') }
                            KeyIcon(Modifier.weight(1f)) { backspace() }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    PrimaryButton(
                        text = "Guardar",
                        onClick = {
                            val reps = repsText.toIntOrNull() ?: set.reps
                            val weight = parseNumber(weightText)
                            onSave(reps, weight, field, applyToAll)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        height = 54.dp,
                    )
                    if (exercise.sets.size > 1) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .toggleable(value = applyToAll, role = Role.Checkbox) { applyToAll = it },
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CheckSquare(applyToAll, { applyToAll = !applyToAll }, "Aplicar a todas", Modifier.width(36.dp))
                            Text("Aplicar a todas", fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun StepButton(text: String, label: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(76.dp, 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .border(2.dp, Gym.Line, RoundedCornerShape(8.dp))
            .clickable(onClickLabel = label, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Text(text, fontWeight = FontWeight.Bold, fontSize = 17.sp)
    }
}

@Composable
private fun Key(text: String, modifier: Modifier, label: String? = null, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier
            .height(56.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Gym.Surface)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .then(if (label != null) Modifier.semantics { contentDescription = label } else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = GymText.Number.copy(fontSize = 28.sp), color = if (enabled) Gym.Text else Gym.Line)
    }
}

@Composable
private fun KeyIcon(modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier
            .height(56.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Gym.Surface)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "Borrar" },
        contentAlignment = Alignment.Center,
    ) {
        Icon(GymIcons.Backspace, contentDescription = null, tint = Gym.Text, modifier = Modifier.size(24.dp))
    }
}
