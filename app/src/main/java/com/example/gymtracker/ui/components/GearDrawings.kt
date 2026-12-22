package com.example.gymtracker.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.example.gymtracker.ui.formatKg
import com.example.gymtracker.ui.theme.Gym
import kotlin.math.abs
import kotlin.math.ceil

/*
 * Dibujos de la pantalla "Cambiar peso" para el material que no es barra.
 * Todos cambian con un muelle (se pasan un poco y vuelven) y dan un pequeño salto
 * cada vez que se pone o se quita peso.
 */

private val Bouncy = spring<Float>(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow)

/** Escala que da un saltito cada vez que cambia [key]: más grande si sube, más pequeña si baja. */
@Composable
fun rememberBump(key: Double): Animatable<Float, *> {
    val bump = remember { Animatable(1f) }
    val previous = remember { doubleArrayOf(key) }
    LaunchedEffect(key) {
        val up = key >= previous[0]
        if (key != previous[0]) {
            previous[0] = key
            bump.snapTo(if (up) 1.06f else 0.94f)
            bump.animateTo(1f, Bouncy)
        }
    }
    return bump
}

private val Iron = Color(0xFF4A5875)
private val IronLight = Color(0xFF6B7A99)

/** Una mancuerna que engorda con el peso (0 – 50 kg) y se balancea al cambiarlo. */
@Composable
fun Dumbbell(kg: Double, modifier: Modifier = Modifier) {
    val t by animateFloatAsState((kg / 50.0).toFloat().coerceIn(0f, 1f), Bouncy, label = "dumbbell")
    val bump = rememberBump(kg)
    Canvas(modifier.clearAndSetSemantics { }) {
        val c = center
        scale(bump.value, c) {
            rotate((bump.value - 1f) * 120f, c) {
                val handleW = 70.dp.toPx()
                val handleH = 10.dp.toPx()
                drawRoundRect(Gym.Faint, Offset(c.x - handleW / 2, c.y - handleH / 2), Size(handleW, handleH), CornerRadius(3.dp.toPx()))
                val headW = (14 + 30 * t).dp.toPx()
                val headH = (34 + 76 * t).coerceAtMost(size.height.toDp().value - 8).dp.toPx()
                val r = CornerRadius((6 + 6 * t).dp.toPx())
                for (side in listOf(-1, 1)) {
                    val x = if (side < 0) c.x - handleW / 2 - headW else c.x + handleW / 2
                    drawRoundRect(Iron, Offset(x, c.y - headH / 2), Size(headW, headH), r)
                    // Brillo
                    drawRoundRect(
                        IronLight,
                        Offset(x + headW * 0.18f, c.y - headH / 2 + 4.dp.toPx()),
                        Size(headW * 0.18f, headH - 8.dp.toPx()),
                        CornerRadius(3.dp.toPx()),
                    )
                }
            }
        }
    }
}

/** Kilos de cada lingote de la máquina: de 5 en 5 hasta 100 kg, luego de 10 en 10. */
private fun brickKg(kg: Double) = if (kg > 100) 10.0 else 5.0

/** Texto bajo la máquina: "6 lingotes de 5 kg". */
fun stackDescription(kg: Double): String {
    if (kg <= 0) return "Sin lingotes"
    val each = brickKg(kg)
    val n = ceil(kg / each - 0.001).toInt()
    val exact = abs(n * each - kg) < 0.01
    return (if (exact) "" else "≈ ") + "$n ${if (n == 1) "lingote" else "lingotes"} de ${formatKg(each)} kg"
}

/**
 * Máquina o polea simplificada: el bastidor con la polea arriba y el hueco de la pila de pesas.
 * Los lingotes que se usan bajan a su sitio y se iluminan; el pasador marca el último.
 */
@Composable
fun WeightStack(kg: Double, modifier: Modifier = Modifier, cable: Boolean = true) {
    val slots = 20
    val target = ceil(kg / brickKg(kg) - 0.001).toFloat().coerceIn(0f, slots.toFloat())
    val count by animateFloatAsState(target, Bouncy, label = "stack")
    val bump = rememberBump(kg)
    Canvas(modifier.clearAndSetSemantics { }) {
        val frameW = 120.dp.toPx()
        val left = center.x - frameW / 2
        val top = 4.dp.toPx()
        val bottom = size.height - 4.dp.toPx()
        val rail = 6.dp.toPx()
        // Bastidor
        drawRoundRect(Gym.Line, Offset(left, top), Size(rail, bottom - top), CornerRadius(2.dp.toPx()))
        drawRoundRect(Gym.Line, Offset(left + frameW - rail, top), Size(rail, bottom - top), CornerRadius(2.dp.toPx()))
        drawRoundRect(Gym.Line, Offset(left, top), Size(frameW, rail), CornerRadius(2.dp.toPx()))
        drawRoundRect(Gym.Line, Offset(left - 8.dp.toPx(), bottom - rail), Size(frameW + 16.dp.toPx(), rail), CornerRadius(2.dp.toPx()))

        // Hueco de la pila
        val stackLeft = left + rail + 14.dp.toPx()
        val stackW = frameW - 2 * rail - 28.dp.toPx()
        val stackBottom = bottom - rail - 2.dp.toPx()
        val gap = 1.5.dp.toPx()
        val brickH = ((stackBottom - top - 36.dp.toPx()) / slots - gap)
        // Varillas guía
        val guide = 2.dp.toPx()
        drawRect(Gym.Faint.copy(alpha = 0.5f), Offset(stackLeft + stackW * 0.25f, top + rail), Size(guide, stackBottom - top - rail))
        drawRect(Gym.Faint.copy(alpha = 0.5f), Offset(stackLeft + stackW * 0.75f, top + rail), Size(guide, stackBottom - top - rail))

        // Lingotes, de abajo arriba. Los usados se encienden y caen a su sitio.
        var topOfUsed = stackBottom
        for (i in 0 until slots) {
            val y = stackBottom - (i + 1) * (brickH + gap)
            val on = (count - i).coerceIn(0f, 1f)
            val drop = (1f - on) * if (i < target) -18.dp.toPx() else 0f
            val color = lerp(Gym.Surface, Gym.Accent, on)
            drawRoundRect(color, Offset(stackLeft, y + drop), Size(stackW, brickH), CornerRadius(2.dp.toPx()))
            if (on > 0.5f) topOfUsed = y
        }
        // Pasador en el último lingote usado
        if (count > 0.5f) {
            val pinY = topOfUsed + brickH / 2
            drawLine(Gym.Danger, Offset(stackLeft + stackW - 4.dp.toPx(), pinY), Offset(stackLeft + stackW + 12.dp.toPx(), pinY), 3.dp.toPx(), StrokeCap.Round)
            drawCircle(Gym.Danger, 4.dp.toPx(), Offset(stackLeft + stackW + 14.dp.toPx(), pinY))
        }
        // Polea y cable
        if (cable) {
            val pulley = Offset(center.x, top + rail + 12.dp.toPx())
            scale(bump.value, pulley) {
                drawCircle(Gym.Muted, 9.dp.toPx(), pulley)
                drawCircle(Gym.Background, 3.dp.toPx(), pulley)
            }
            drawLine(Gym.Muted, Offset(center.x, pulley.y + 9.dp.toPx()), Offset(center.x, stackBottom - slots * (brickH + gap)), 1.5.dp.toPx())
        }
    }
}

/**
 * Una persona que crece y se ensancha con el peso (0 – 120 kg).
 * Con [vest] lleva un disco colgado del cinturón, más grande cuanto más lastre.
 */
@Composable
fun BodyFigure(kg: Double, modifier: Modifier = Modifier, vest: Boolean = false) {
    val t by animateFloatAsState(
        ((if (vest) kg / 40.0 else kg / 120.0)).toFloat().coerceIn(0f, 1f),
        Bouncy,
        label = "body",
    )
    val bump = rememberBump(kg)
    Canvas(modifier.clearAndSetSemantics { }) {
        val ground = size.height - 4.dp.toPx()
        // Con lastre la persona no cambia de tamaño: cambia el disco.
        val s = if (vest) 0.85f else 0.65f + 0.35f * t
        val w = if (vest) 1f else 0.8f + 0.9f * t
        val h = size.height * 0.95f * s
        val cx = center.x
        scale(1f, bump.value, Offset(cx, ground)) {
            drawFigure(cx, ground, h, w)
            if (vest && kg > 0) {
                val r = (8 + 22 * t).dp.toPx()
                val beltY = ground - h * 0.48f
                drawLine(Gym.Faint, Offset(cx, beltY), Offset(cx, beltY + h * 0.08f), 2.dp.toPx())
                drawCircle(Iron, r, Offset(cx, beltY + h * 0.08f + r))
                drawCircle(Gym.Background, r * 0.25f, Offset(cx, beltY + h * 0.08f + r))
            }
        }
    }
}

private fun DrawScope.drawFigure(cx: Float, ground: Float, h: Float, w: Float) {
    val color = Gym.Muted
    val limb = h * 0.07f * w
    val headR = h * 0.09f
    val shoulderY = ground - h * 0.78f
    val hipY = ground - h * 0.45f
    val torsoW = h * 0.22f * w
    // Piernas
    for (side in listOf(-1, 1)) {
        drawLine(color, Offset(cx + side * torsoW * 0.25f, hipY), Offset(cx + side * torsoW * 0.35f, ground - limb / 2), limb, StrokeCap.Round)
    }
    // Tronco
    drawRoundRect(color, Offset(cx - torsoW / 2, shoulderY), Size(torsoW, hipY - shoulderY + limb / 2), CornerRadius(torsoW * 0.35f))
    // Brazos
    for (side in listOf(-1, 1)) {
        drawLine(
            color,
            Offset(cx + side * (torsoW / 2 - limb * 0.2f), shoulderY + limb * 0.6f),
            Offset(cx + side * (torsoW / 2 + h * 0.08f), hipY - h * 0.02f),
            limb * 0.85f,
            StrokeCap.Round,
        )
    }
    // Cabeza
    drawCircle(color, headR, Offset(cx, shoulderY - headR * 1.2f))
}

private fun lerp(a: Color, b: Color, f: Float) = Color(
    red = a.red + (b.red - a.red) * f,
    green = a.green + (b.green - a.green) * f,
    blue = a.blue + (b.blue - a.blue) * f,
    alpha = a.alpha + (b.alpha - a.alpha) * f,
)

fun hasGearDrawing(gear: String) = gear in setOf("Mancuernas", "Polea", "Máquina", "Peso corporal", "Con lastre")

/** Dibujo según el material (ver [hasGearDrawing]). */
@Composable
fun GearDrawing(gear: String, kg: Double, modifier: Modifier = Modifier) {
    when (gear) {
        "Mancuernas" -> Dumbbell(kg, modifier)
        "Polea" -> WeightStack(kg, modifier, cable = true)
        "Máquina" -> WeightStack(kg, modifier, cable = false)
        "Peso corporal" -> BodyFigure(kg, modifier)
        "Con lastre" -> BodyFigure(kg, modifier, vest = true)
        else -> Unit
    }
}

fun gearDescription(gear: String, kg: Double): String = when (gear) {
    "Mancuernas" -> "${formatKg(kg)} kg cada una"
    "Polea", "Máquina" -> stackDescription(kg)
    "Peso corporal" -> if (kg <= 0) "Solo tu peso" else "+${formatKg(kg)} kg"
    "Con lastre" -> if (kg <= 0) "Sin lastre" else "+${formatKg(kg)} kg"
    else -> gear
}

