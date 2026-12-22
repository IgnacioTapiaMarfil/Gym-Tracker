package com.example.gymtracker.ui.progress

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gymtracker.data.exerciseKey
import com.example.gymtracker.data.exerciseLabel
import com.example.gymtracker.data.Change
import com.example.gymtracker.data.ExerciseSummary
import com.example.gymtracker.data.Period
import com.example.gymtracker.data.PeriodSummary
import com.example.gymtracker.ui.components.GymIcons
import com.example.gymtracker.ui.components.IconBtn
import com.example.gymtracker.ui.daysText
import com.example.gymtracker.ui.formatDelta
import com.example.gymtracker.ui.formatInt
import com.example.gymtracker.ui.formatMark
import com.example.gymtracker.ui.monthName
import com.example.gymtracker.ui.monthTitle
import com.example.gymtracker.ui.repsText
import com.example.gymtracker.ui.seriesText
import com.example.gymtracker.ui.sheet.ConfirmDialog
import com.example.gymtracker.ui.theme.Gym
import com.example.gymtracker.ui.theme.GymText
import com.example.gymtracker.ui.timesText
import java.time.LocalDate
import kotlin.math.roundToLong

/** Con qué se compara en cada periodo, para los textos de subidas y bajadas. */
private data class Comparison(val versus: String, val same: String, val notBefore: String?)

private fun comparisonFor(period: Period): Comparison = when (period) {
    is Period.Month -> monthName(period.month.minusMonths(1)).let { Comparison("vs $it", "= $it", "nuevo") }
    is Period.Year -> (period.year - 1).let { Comparison("vs $it", "= $it", "nuevo") }
    Period.All -> Comparison("desde el inicio", "igual que al inicio", null)
}

/** Resumen de lo entrenado en un mes, un año o desde siempre, con exportar e importar en el menú ⋮. */
@Composable
fun ProgressScreen(vm: ProgressViewModel, onOpenHistory: (name: String, gear: String) -> Unit) {
    val ui by vm.ui.collectAsStateWithLifecycle()
    val importState by vm.import.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var yearPicker by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) vm.export(context.contentResolver, uri)
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.readImport(context.contentResolver, uri)
    }
    LaunchedEffect(message) {
        message?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            vm.messageShown()
        }
    }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(start = 16.dp, end = 4.dp, top = 14.dp), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text("Progreso", style = GymText.Display)
            }
            DataMenu(
                onExport = { exportLauncher.launch("gymtracker-${LocalDate.now()}.csv") },
                onImport = { importLauncher.launch(arrayOf("text/*", "application/vnd.ms-excel", "application/octet-stream")) },
            )
        }
        val u = ui ?: return@Column
        PeriodTabs(u.period.mode, vm::setMode, Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp))
        if (u.period != Period.All) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconBtn(
                    GymIcons.ChevronLeft,
                    "Periodo anterior",
                    vm::previousPeriod,
                    tint = if (u.canGoPrevious) Gym.Text else Gym.Line,
                )
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    val year = u.period as? Period.Year
                    Text(
                        periodTitle(u.period),
                        style = GymText.Title,
                        textAlign = TextAlign.Center,
                        modifier = if (year == null) Modifier else Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClickLabel = "Elegir año") { yearPicker = true }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
                IconBtn(
                    GymIcons.ChevronRight,
                    "Periodo siguiente",
                    vm::nextPeriod,
                    tint = if (u.canGoNext) Gym.Text else Gym.Line,
                )
            }
        } else {
            Spacer(Modifier.height(12.dp))
        }

        val comparison = comparisonFor(u.period)
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
        ) {
            item { StatGrid(u.summary, comparison) }
            if (u.summary.exercises.isEmpty()) {
                item {
                    Text(
                        emptyText(u.period),
                        color = Gym.Muted,
                        modifier = Modifier.padding(vertical = 20.dp),
                    )
                }
            } else {
                item {
                    Text(
                        "Ejercicios",
                        style = GymText.Label,
                        color = Gym.Muted,
                        modifier = Modifier.padding(top = 20.dp, bottom = 4.dp),
                    )
                }
                items(u.summary.exercises, key = { exerciseKey(it.name, it.gear) }) { e ->
                    ExerciseSummaryRow(e, comparison) { onOpenHistory(e.name, e.gear) }
                }
            }
        }
    }

    val pickedYear = (ui?.period as? Period.Year)?.year
    if (yearPicker && pickedYear != null) {
        YearPickerDialog(
            selected = pickedYear,
            onPick = { vm.setYear(it); yearPicker = false },
            onDismiss = { yearPicker = false },
        )
    }

    when (val state = importState) {
        is ImportState.Confirm -> ConfirmDialog(
            title = "¿Importar ${daysText(state.days)} y ${if (state.templates == 1) "1 rutina" else "${state.templates} rutinas"}?",
            text = "Se sustituirá todo lo que hay en la app.",
            confirmLabel = "Importar",
            onConfirm = vm::confirmImport,
            onDismiss = vm::dismissImport,
        )
        is ImportState.Error -> AlertDialog(
            onDismissRequest = vm::dismissImport,
            containerColor = Gym.Surface,
            title = { Text("No se puede importar") },
            text = { Text(state.message, color = Gym.Muted) },
            confirmButton = { TextButton(onClick = vm::dismissImport) { Text("Vale") } },
        )
        null -> Unit
    }
}

private fun periodTitle(period: Period): String = when (period) {
    is Period.Month -> monthTitle(period.month)
    is Period.Year -> period.year.toString()
    Period.All -> "Todo"
}

private fun emptyText(period: Period): String = when (period) {
    is Period.Month -> "Sin entrenamientos en ${monthName(period.month)}"
    is Period.Year -> "Sin entrenamientos en ${period.year}"
    Period.All -> "Sin entrenamientos todavía"
}

/** Lista de años, del actual a [MIN_YEAR], abierta en el año que se está viendo. */
@Composable
private fun YearPickerDialog(selected: Int, onPick: (Int) -> Unit, onDismiss: () -> Unit) {
    val years = remember { (LocalDate.now().year downTo MIN_YEAR).toList() }
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (years.indexOf(selected) - 2).coerceAtLeast(0),
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Gym.Surface,
        title = { Text("Año") },
        text = {
            LazyColumn(Modifier.heightIn(max = 320.dp), state = listState) {
                items(years) { year ->
                    val isSelected = year == selected
                    Text(
                        year.toString(),
                        style = GymText.Number.copy(fontSize = 22.sp, lineHeight = 26.sp),
                        color = if (isSelected) Gym.Text else Gym.Muted,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) Gym.Line else Color.Transparent)
                            .clickable { onPick(year) }
                            .padding(vertical = 10.dp),
                    )
                }
            }
        },
        confirmButton = {},
    )
}

@Composable
private fun DataMenu(onExport: () -> Unit, onImport: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconBtn(GymIcons.More, "Exportar o importar datos", { open = true }, tint = Gym.Muted)
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, containerColor = Gym.Line) {
            DropdownMenuItem(text = { Text("Exportar datos") }, onClick = { open = false; onExport() })
            DropdownMenuItem(text = { Text("Importar datos") }, onClick = { open = false; onImport() })
        }
    }
}

/** Mes | Año | Todo */
@Composable
private fun PeriodTabs(selected: PeriodMode, onSelect: (PeriodMode) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Gym.Surface)
            .padding(4.dp),
    ) {
        PeriodMode.entries.forEach { mode ->
            val isSelected = mode == selected
            Box(
                Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isSelected) Gym.Line else Color.Transparent)
                    .selectable(selected = isSelected, role = Role.Tab) { onSelect(mode) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    mode.label,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) Gym.Text else Gym.Muted,
                )
            }
        }
    }
}

@Composable
private fun StatGrid(summary: PeriodSummary, comparison: Comparison) {
    val daysChange = summary.previousTrainedDays?.let { before ->
        val diff = summary.trainedDays - before
        when {
            diff == 0 -> comparison.same
            diff > 0 -> "+$diff ${comparison.versus}"
            else -> "−${-diff} ${comparison.versus}"
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile("${summary.trainedDays}", "Días", daysChange, Modifier.weight(1f))
            StatTile("${summary.doneSets}", "Series", null, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(formatInt(summary.volumeKg.roundToLong()), "Kilos", null, Modifier.weight(1f))
            StatTile("${summary.cardioMinutes} min", "Cardio", null, Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatTile(value: String, label: String, detail: String?, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Gym.Surface)
            .padding(14.dp),
    ) {
        Text(value, style = GymText.Number.copy(fontSize = 30.sp, lineHeight = 34.sp), maxLines = 1)
        Text(label, color = Gym.Muted, fontSize = 14.sp)
        if (detail != null) Text(detail, color = Gym.Faint, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun ExerciseSummaryRow(e: ExerciseSummary, comparison: Comparison, onClick: () -> Unit) {
    val (changeText, changeColor) = when (val c = e.change) {
        is Change.Delta -> when {
            c.amount > 0 -> "${formatDelta(c.amount, c.kind)} ${comparison.versus}" to Gym.Up
            c.amount < 0 -> "${formatDelta(c.amount, c.kind)} ${comparison.versus}" to Gym.Danger
            else -> comparison.same to Gym.Muted
        }
        Change.NotBefore -> (comparison.notBefore ?: "") to Gym.Muted
        Change.None -> "" to Gym.Muted
    }
    val detail = if (e.isCardio) {
        "${timesText(e.times)} · ${e.minutes} min"
    } else {
        "${timesText(e.times)} · ${seriesText(e.sets)} · ${repsText(e.reps)}"
    }
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClickLabel = "Ver el historial de ${exerciseLabel(e.name, e.gear)}", onClick = onClick)
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(exerciseLabel(e.name, e.gear), fontWeight = FontWeight.SemiBold, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(detail, color = Gym.Muted, fontSize = 14.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(formatMark(e.best), style = GymText.Number.copy(fontSize = 22.sp, lineHeight = 26.sp), maxLines = 1)
                if (changeText.isNotEmpty()) Text(changeText, color = changeColor, fontSize = 13.sp, maxLines = 1)
            }
            Icon(GymIcons.ChevronRight, contentDescription = null, tint = Gym.Faint, modifier = Modifier.size(18.dp))
        }
        HorizontalDivider(color = Gym.Line)
    }
}
