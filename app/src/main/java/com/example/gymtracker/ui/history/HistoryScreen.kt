package com.example.gymtracker.ui.history

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.gymtracker.data.GymRepository
import com.example.gymtracker.data.MarkKind
import com.example.gymtracker.data.Session
import com.example.gymtracker.data.historyOf
import com.example.gymtracker.data.exerciseLabel
import com.example.gymtracker.ui.components.GymIcons
import com.example.gymtracker.ui.components.IconBtn
import com.example.gymtracker.ui.formatKg
import com.example.gymtracker.ui.formatMark
import com.example.gymtracker.ui.setsLine
import com.example.gymtracker.ui.shortDate
import com.example.gymtracker.ui.theme.Gym
import com.example.gymtracker.ui.theme.GymText
import com.example.gymtracker.ui.timesText
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Puntos que caben bien en la gráfica: las últimas veces. */
private const val CHART_POINTS = 30

data class HistoryUi(
    /** El nombre tal como se escribió la última vez. */
    val name: String,
    /** Del día más reciente al más antiguo. */
    val sessions: List<Session>,
)

class HistoryViewModel(repo: GymRepository, name: String, gear: String) : ViewModel() {
    val ui: StateFlow<HistoryUi?> = repo.observeAllDays()
        .map { days ->
            val sessions = historyOf(days, name, gear)
            HistoryUi(exerciseLabel(sessions.firstOrNull()?.name ?: name, gear), sessions)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

/** Historial de un ejercicio: su mejor marca, una gráfica de cómo ha ido y cada día que se hizo. */
@Composable
fun HistoryScreen(vm: HistoryViewModel, onBack: () -> Unit) {
    val ui by vm.ui.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
            IconBtn(GymIcons.ArrowLeft, "Volver", onBack)
        }
        val u = ui ?: return@Column
        val sessions = u.sessions
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            item {
                Column(Modifier.padding(bottom = 16.dp)) {
                    BasicText(
                        u.name,
                        style = GymText.Display.copy(color = Gym.Text),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        autoSize = TextAutoSize.StepBased(minFontSize = 28.sp, maxFontSize = 44.sp),
                    )
                    Text(
                        if (sessions.isEmpty()) "Historial"
                        else "${timesText(sessions.size)} · desde el ${shortDate(sessions.last().date)}",
                        color = Gym.Muted,
                    )
                }
            }
            if (sessions.isEmpty()) {
                item {
                    Text(
                        "Aún no lo has hecho",
                        color = Gym.Muted,
                    )
                }
            } else {
                item { BestMark(sessions) }
                item { MarkChartCard(sessions) }
                item {
                    Text(
                        "Todas las veces",
                        style = GymText.Label,
                        color = Gym.Muted,
                        modifier = Modifier.padding(top = 20.dp, bottom = 4.dp),
                    )
                }
                items(sessions, key = { it.date.toEpochDay() }) { SessionRow(it) }
            }
        }
    }
}

@Composable
private fun BestMark(sessions: List<Session>) {
    val best = sessions.maxBy { it.mark }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Gym.Surface)
            .padding(14.dp),
    ) {
        Text("Mejor marca", color = Gym.Muted, style = GymText.Label)
        Text(formatMark(best.mark), style = GymText.Number.copy(fontSize = 32.sp, lineHeight = 36.sp))
        Text("${shortDate(best.date)} · ${best.dayName}", color = Gym.Muted, fontSize = 14.sp)
    }
}

/** Gráfica de la marca de cada día (solo las del mismo tipo que la última: kilos, repeticiones o minutos). */
@Composable
private fun MarkChartCard(sessions: List<Session>) {
    val kind = sessions.first().mark.kind
    val points = sessions.filter { it.mark.kind == kind }.take(CHART_POINTS).reversed()
    if (points.size < 2) return
    val title = when (kind) {
        MarkKind.WEIGHT -> "Peso máximo (kg)"
        MarkKind.REPS -> "Repeticiones"
        MarkKind.MINUTES -> "Minutos"
    }
    val format: (Double) -> String = { if (kind == MarkKind.WEIGHT) formatKg(it) else it.toInt().toString() }
    val measurer = rememberTextMeasurer()
    val labelStyle = TextStyle(color = Gym.Muted, fontSize = 12.sp)
    val values = points.map { it.mark.value }
    val description = "$title: de ${format(values.first())} el ${shortDate(points.first().date)} " +
        "a ${format(values.last())} el ${shortDate(points.last().date)}"

    Column(
        Modifier
            .padding(top = 12.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Gym.Surface)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(title, color = Gym.Muted, style = GymText.Label)
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(170.dp)
                .semantics { contentDescription = description },
        ) {
            val left = 40.dp.toPx()
            val right = 8.dp.toPx()
            val top = 8.dp.toPx()
            val bottom = 22.dp.toPx()
            val width = size.width - left - right
            val height = size.height - top - bottom
            val min = values.min()
            val max = values.max()
            val margin = if (max > min) (max - min) * 0.12 else 1.0
            val lo = min - margin
            val hi = max + margin
            fun x(i: Int) = left + width * i / (points.size - 1)
            fun y(v: Double) = top + (height * (1 - (v - lo) / (hi - lo))).toFloat()

            listOf(max, min).distinct().forEach { v ->
                drawLine(Gym.Line, Offset(left, y(v)), Offset(size.width - right, y(v)), 1.dp.toPx())
                val label = measurer.measure(format(v), labelStyle)
                drawText(label, topLeft = Offset(left - label.size.width - 8.dp.toPx(), y(v) - label.size.height / 2f))
            }
            val path = Path().apply {
                values.forEachIndexed { i, v -> if (i == 0) moveTo(x(i), y(v)) else lineTo(x(i), y(v)) }
            }
            drawPath(path, Gym.Accent, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            values.forEachIndexed { i, v -> drawCircle(Gym.Accent, 4.dp.toPx(), Offset(x(i), y(v))) }

            val first = measurer.measure(shortDate(points.first().date), labelStyle)
            drawText(first, topLeft = Offset(left, size.height - first.size.height))
            val last = measurer.measure(shortDate(points.last().date), labelStyle)
            drawText(last, topLeft = Offset(size.width - right - last.size.width, size.height - last.size.height))
        }
    }
}

@Composable
private fun SessionRow(session: Session) {
    Column {
        Column(Modifier.padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${shortDate(session.date)} · ${session.dayName}",
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(formatMark(session.mark), style = GymText.Number.copy(fontSize = 20.sp, lineHeight = 24.sp))
            }
            Text(setsLine(session.isCardio, session.sets), color = Gym.Muted, fontSize = 15.sp)
            if (session.note.isNotBlank()) {
                Text(session.note, fontSize = 14.sp, lineHeight = 19.sp)
            }
        }
        HorizontalDivider(color = Gym.Line)
    }
}
