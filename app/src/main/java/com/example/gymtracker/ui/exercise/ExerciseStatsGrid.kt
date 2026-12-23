package com.example.gymtracker.ui.exercise

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gymtracker.data.MarkKind
import com.example.gymtracker.data.Session
import com.example.gymtracker.ui.agoText
import com.example.gymtracker.ui.formatMark
import com.example.gymtracker.ui.theme.Gym
import com.example.gymtracker.ui.theme.GymText

/** Puntos de la gráfica pequeña: las últimas veces. */
private const val MINI_POINTS = 12

/**
 * Las marcas de un ejercicio en cuatro cuadros: mejor marca | gráfica, veces | última vez.
 * [sessions] va del día más antiguo al más reciente y no está vacía.
 */
@Composable
fun ExerciseStatsGrid(sessions: List<Session>, onOpenHistory: (() -> Unit)?, modifier: Modifier = Modifier) {
    val best = sessions.maxBy { it.mark }
    val last = sessions.last()
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Tile(Modifier.weight(1f)) {
                Value(formatMark(best.mark))
                Label("Mejor marca")
            }
            Tile(Modifier.weight(1f), onClick = onOpenHistory) {
                MiniChart(sessions, Modifier.fillMaxWidth().weight(1f))
                Label(chartLabel(last.mark.kind))
            }
        }
        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Tile(Modifier.weight(1f)) {
                Value("${sessions.size}")
                Label(if (sessions.size == 1) "Vez" else "Veces")
            }
            Tile(Modifier.weight(1f)) {
                Value(agoText(last.date))
                Label("Última vez · ${formatMark(last.mark)}")
            }
        }
    }
}

private fun chartLabel(kind: MarkKind) = when (kind) {
    MarkKind.WEIGHT -> "Peso (kg)"
    MarkKind.REPS -> "Repeticiones"
    MarkKind.MINUTES -> "Minutos"
}

@Composable
private fun Tile(modifier: Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxHeight()
            .heightIn(min = 84.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(CardColor)
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(12.dp),
        content = content,
    )
}

@Composable
private fun Value(text: String) {
    Text(text, style = GymText.Number.copy(fontSize = 24.sp, lineHeight = 28.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
}

@Composable
private fun Label(text: String) {
    Text(text, color = Gym.Muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

/** Línea de la marca de las últimas veces, del mismo tipo que la última (kilos, repeticiones o minutos). */
@Composable
private fun MiniChart(sessions: List<Session>, modifier: Modifier) {
    val kind = sessions.last().mark.kind
    val values = sessions.filter { it.mark.kind == kind }.takeLast(MINI_POINTS).map { it.mark.value }
    Canvas(modifier.padding(bottom = 4.dp).semantics { contentDescription = "Gráfica de las últimas veces" }) {
        val pad = 4.dp.toPx()
        val lo = values.min()
        val hi = values.max()
        fun x(i: Int) = if (values.size == 1) size.width / 2 else pad + (size.width - 2 * pad) * i / (values.size - 1)
        fun y(v: Double) = if (hi == lo) size.height / 2 else pad + ((size.height - 2 * pad) * (1 - (v - lo) / (hi - lo))).toFloat()
        if (values.size > 1) {
            val path = Path().apply { values.forEachIndexed { i, v -> if (i == 0) moveTo(x(i), y(v)) else lineTo(x(i), y(v)) } }
            drawPath(path, Gym.Accent, style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        drawCircle(Gym.Accent, 3.5.dp.toPx(), Offset(x(values.lastIndex), y(values.last())))
    }
}
