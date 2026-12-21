package com.example.gymtracker.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gymtracker.data.Sheet
import com.example.gymtracker.ui.components.GymIcons
import com.example.gymtracker.ui.components.IconBtn
import com.example.gymtracker.ui.components.PrimaryButton
import com.example.gymtracker.ui.Spanish
import com.example.gymtracker.ui.dayShort
import com.example.gymtracker.ui.dayTitle
import com.example.gymtracker.ui.monthTitle
import com.example.gymtracker.ui.theme.Gym
import com.example.gymtracker.ui.theme.GymText
import java.time.LocalDate

private val WeekDays = listOf("L", "M", "X", "J", "V", "S", "D")

@Composable
fun CalendarScreen(vm: CalendarViewModel, onOpenDay: (LocalDate) -> Unit) {
    val ui by vm.ui.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(monthTitle(ui.month), style = GymText.Headline, modifier = Modifier.weight(1f))
                Row(Modifier.offset(x = 8.dp)) {
                    IconBtn(GymIcons.ChevronLeft, "Mes anterior", vm::previousMonth)
                    IconBtn(GymIcons.ChevronRight, "Mes siguiente", vm::nextMonth)
                }
            }
            Row(Modifier.fillMaxWidth()) {
                WeekDays.forEach {
                    Text(it, Modifier.weight(1f), color = Gym.Muted, fontSize = 14.sp, textAlign = TextAlign.Center)
                }
            }
            MonthGrid(ui, onSelect = vm::select)
            Legend(ui.days.values)
        }
        SelectedDayPanel(ui, onOpenDay)
    }
}

@Composable
private fun MonthGrid(ui: CalendarUi, onSelect: (LocalDate) -> Unit) {
    val leading = ui.month.atDay(1).dayOfWeek.value - 1 // lunes = 0 huecos
    val cells: List<LocalDate?> = List(leading) { null } + (1..ui.month.lengthOfMonth()).map { ui.month.atDay(it) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        cells.chunked(7).forEach { week ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                week.forEach { date ->
                    if (date == null) Spacer(Modifier.weight(1f)) else DayCell(date, ui, Modifier.weight(1f)) { onSelect(date) }
                }
                repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun DayCell(date: LocalDate, ui: CalendarUi, modifier: Modifier, onClick: () -> Unit) {
    val sheet = ui.days[date]
    val selected = date == ui.selected
    val background = when {
        selected -> Gym.Line
        date == ui.today -> Gym.Surface
        else -> Color.Transparent
    }
    // Barra llena = día con alguna serie hecha; solo el borde = previsto (apuntado pero sin hacer).
    val barColor = sheet?.let { Color(it.colorArgb) } ?: Color.Transparent
    val filled = sheet != null && sheet.doneSets > 0
    val label = buildString {
        append(dayTitle(date))
        if (date == ui.today) append(", hoy")
        if (sheet != null) append(", ").append(sheet.name).append(if (filled) ", hecho" else ", previsto")
    }
    Column(
        modifier
            .height(62.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(background)
            .selectable(selected = selected, onClick = onClick)
            .semantics { contentDescription = label },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically),
    ) {
        Text("${date.dayOfMonth}", style = GymText.Number.copy(fontSize = 21.sp, lineHeight = 24.sp))
        Box(
            Modifier
                .size(24.dp, 8.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (filled) barColor else Color.Transparent)
                .border(2.dp, barColor, RoundedCornerShape(2.dp)),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Legend(sheets: Collection<Sheet>) {
    val types = sheets.distinctBy { it.name }.sortedBy { it.name }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        types.forEach { s ->
            LegendItem(s.name) {
                Box(Modifier.size(14.dp, 10.dp).clip(RoundedCornerShape(2.dp)).background(Color(s.colorArgb)))
            }
        }
        LegendItem("Previsto") {
            Box(Modifier.size(14.dp, 10.dp).border(2.dp, Gym.Muted, RoundedCornerShape(2.dp)))
        }
    }
}

@Composable
private fun LegendItem(text: String, swatch: @Composable () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        swatch()
        Text(text, color = Gym.Muted, fontSize = 14.sp)
    }
}

@Composable
private fun SelectedDayPanel(ui: CalendarUi, onOpenDay: (LocalDate) -> Unit) {
    val sheet = ui.days[ui.selected]
    val date = ui.selected
    val whenText = dayShort(date) + when {
        date == ui.today -> ", hoy"
        sheet == null -> ""
        sheet.doneSets == sheet.allSets.size -> ", completado"
        sheet.doneSets > 0 -> ", a medias"
        else -> ", previsto"
    }
    Column(
        Modifier
            .fillMaxWidth()
            .background(Gym.Surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column {
            Text(sheet?.name ?: "Sin entrenamiento", style = GymText.Title)
            Text(whenText, color = Gym.Muted)
        }
        sheet?.note?.takeIf { it.isNotBlank() }?.let { note ->
            Text(note, color = Gym.Muted, fontSize = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Text(
            sheet?.exercises
                ?.takeIf { it.isNotEmpty() }
                ?.mapIndexed { i, e -> if (i == 0) e.name else e.name.replaceFirstChar { it.lowercase(Spanish) } }
                ?.joinToString(", ")
                ?: "No hay ejercicios.",
            modifier = Modifier.heightIn(min = 44.dp),
            maxLines = 3,
        )
        PrimaryButton("Abrir día", { onOpenDay(date) }, Modifier.fillMaxWidth(), height = 48.dp)
    }
}
