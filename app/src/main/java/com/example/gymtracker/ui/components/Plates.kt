package com.example.gymtracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.example.gymtracker.ui.formatKg
import com.example.gymtracker.ui.theme.Gym

/** Un disco: su peso, el color de los discos olímpicos y su altura relativa. */
data class Plate(val kg: Double, val color: Color, val heightFactor: Float)

private val PlateKinds = listOf(
    Plate(25.0, Color(0xFFFF6B61), 1f),
    Plate(20.0, Color(0xFF5AA5FF), 1f),
    Plate(15.0, Color(0xFFFFC629), 0.9f),
    Plate(10.0, Color(0xFF4CC38A), 0.78f),
    Plate(5.0, Gym.Text, 0.6f),
    Plate(2.5, Gym.Muted, 0.5f),
    Plate(1.25, Gym.Faint, 0.4f),
)

const val BAR_KG = 20.0

/** Discos que van en cada lado de una barra de 20 kg para llegar a [totalKg]. */
fun platesPerSide(totalKg: Double, barKg: Double = BAR_KG): List<Plate> {
    var side = (totalKg - barKg) / 2
    val out = mutableListOf<Plate>()
    for (kind in PlateKinds) {
        while (side >= kind.kg - 0.001) {
            out += kind
            side -= kind.kg
        }
    }
    return out
}

/** "Barra + 25 + 5 por lado" */
fun plateDescription(totalKg: Double): String = when {
    totalKg < BAR_KG -> "Menos que la barra"
    totalKg == BAR_KG -> "Solo barra"
    else -> "Barra + " + platesPerSide(totalKg).joinToString(" + ") { formatKg(it.kg) } + " por lado"
}

/** Mini dibujo de los discos de un lado, junto al nombre del ejercicio. */
@Composable
fun PlatesMini(kg: Double, modifier: Modifier = Modifier) {
    val plates = platesPerSide(kg)
    if (plates.isEmpty()) return
    Row(
        modifier
            .height(16.dp)
            .clearAndSetSemantics { },
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        plates.forEach {
            Box(
                Modifier
                    .width(5.dp)
                    .height(16.dp * it.heightFactor)
                    .clip(RoundedCornerShape(1.dp))
                    .background(it.color),
            )
        }
    }
}

/** La barra cargada, grande, de la pantalla "Cambiar peso". */
@Composable
fun Barbell(kg: Double, modifier: Modifier = Modifier) {
    val plates = platesPerSide(kg).take(6)
    val bump = rememberBump(kg)
    Canvas(modifier.clearAndSetSemantics { }.graphicsLayer { scaleY = bump.value; scaleX = 2f - bump.value }) {
        val cy = size.height / 2
        val barH = 10.dp.toPx()
        drawRoundRect(
            color = Gym.Faint,
            topLeft = Offset(0f, cy - barH / 2),
            size = Size(size.width, barH),
            cornerRadius = CornerRadius(2.dp.toPx()),
        )
        val gap = 90.dp.toPx()
        val collarW = 8.dp.toPx()
        val collarH = 26.dp.toPx()
        val plateW = 18.dp.toPx()
        val spacing = 4.dp.toPx()
        val maxH = size.height - 4.dp.toPx()
        val cx = size.width / 2
        val leftCollar = cx - gap / 2 - collarW
        val rightCollar = cx + gap / 2
        drawRect(Gym.Muted, Offset(leftCollar, cy - collarH / 2), Size(collarW, collarH))
        drawRect(Gym.Muted, Offset(rightCollar, cy - collarH / 2), Size(collarW, collarH))
        plates.forEachIndexed { i, p ->
            val h = maxH * p.heightFactor
            val offset = (i + 1) * spacing + i * plateW
            val radius = CornerRadius(4.dp.toPx())
            drawRoundRect(p.color, Offset(leftCollar - offset - plateW, cy - h / 2), Size(plateW, h), radius)
            drawRoundRect(p.color, Offset(rightCollar + collarW + offset, cy - h / 2), Size(plateW, h), radius)
        }
    }
}
