package com.example.gymtracker.ui.exercise

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.gymtracker.data.MuscleLevel
import com.example.gymtracker.data.MuscleSelection
import kotlin.math.min

private object BodyColors {
    val Idle = Color(0xFF4A5C7E)
    val Red = Color(0xFFFF5247)
    val Skin = Color(0xFF243049)
    val Line = Color(0xFF7D8CA8)
}

private fun pathOf(d: String): Path = PathParser().parsePathString(d).toPath()

/** Los trazos ya convertidos, una sola vez para toda la app. */
private object BodyPaths {
    val contour = CONTOUR.map(::pathOf)
    val head = pathOf(HEAD)
    val hand = pathOf(HAND)
    val footFront = pathOf(FOOT_FRONT)
    val footBack = pathOf(FOOT_BACK)
    val front = FRONT.map { it to it.path?.let(::pathOf) }
    val back = BACK.map { it to it.path?.let(::pathOf) }
}

/** Dibuja en una caja de [w] × [h] unidades, centrada y escalada para caber en el lienzo. */
private inline fun DrawScope.inBox(w: Float, h: Float, block: DrawScope.() -> Unit) {
    val k = min(size.width / w, size.height / h)
    translate((size.width - w * k) / 2, (size.height - h * k) / 2) {
        scale(k, k, pivot = Offset.Zero) { block() }
    }
}

/**
 * El cuerpo por delante ([back] = false) o por detrás, con los músculos de [muscles] en rojo:
 * los principales enteros y los secundarios más claros.
 */
@Composable
fun MuscleBody(muscles: MuscleSelection, back: Boolean, modifier: Modifier = Modifier) {
    Canvas(
        modifier
            .aspectRatio(BODY_W / BODY_H)
            .semantics { contentDescription = if (back) "Cuerpo por detrás" else "Cuerpo por delante" },
    ) {
        inBox(BODY_W, BODY_H) {
            fun both(draw: DrawScope.() -> Unit) {
                draw()
                scale(-1f, 1f, pivot = Offset(BODY_W / 2, 0f)) { draw() }
            }
            val outlineStroke = Stroke(width = 0.7f, join = StrokeJoin.Round)
            BodyPaths.contour.forEach { p ->
                both { drawPath(p, BodyColors.Idle, style = Stroke(width = 1.3f, cap = StrokeCap.Round)) }
            }
            for ((part, path) in if (back) BodyPaths.back else BodyPaths.front) {
                val level = part.muscle?.let(muscles::levelOf)
                val color = when (level) {
                    MuscleLevel.PRIMARY -> BodyColors.Red
                    MuscleLevel.SECONDARY -> BodyColors.Red.copy(alpha = 0.55f)
                    null -> BodyColors.Idle
                }
                both {
                    if (path != null) drawPath(path, color, style = Fill)
                    else part.rect?.let { r ->
                        drawRoundRect(color, Offset(r[0], r[1]), Size(r[2], r[3]), CornerRadius(2f, 2f))
                    }
                }
            }
            val foot = if (back) BodyPaths.footBack else BodyPaths.footFront
            both {
                drawPath(BodyPaths.hand, BodyColors.Skin)
                drawPath(BodyPaths.hand, BodyColors.Line, style = outlineStroke)
                drawPath(foot, BodyColors.Skin)
                drawPath(foot, BodyColors.Line, style = outlineStroke)
                if (!back) {
                    drawOval(
                        BodyColors.Line,
                        topLeft = Offset(48.8f - 3f, 179.6f - 3.6f),
                        size = Size(6f, 7.2f),
                        style = Stroke(width = 0.6f),
                    )
                }
            }
            drawPath(BodyPaths.head, BodyColors.Skin)
            drawPath(BodyPaths.head, BodyColors.Line, style = outlineStroke)
        }
    }
}

/** El punto del movimiento que se está enseñando, en bucle. */
@Composable
fun rememberMoveProgress(move: Move): Float {
    var p by remember(move) { mutableFloatStateOf(0f) }
    if (!move.isStatic) {
        LaunchedEffect(move) {
            val start = withFrameMillis { it }
            while (true) {
                withFrameMillis { now -> p = Move.progress(now - start) }
            }
        }
    }
    return p
}

/** Un fotograma de la animación de un ejercicio en el punto [progress]. */
@Composable
fun MoveDrawing(move: Move, progress: Float, modifier: Modifier = Modifier) {
    val b = move.bounds
    Canvas(modifier.semantics { contentDescription = "Animación del ejercicio" }) {
        inBox(b.width, b.height) {
            translate(-b.left, -b.top) {
                for (s in move.frame(progress)) drawShape(s, b)
            }
        }
    }
}

private val dash = PathEffect.dashPathEffect(floatArrayOf(2f, 5f))

private fun DrawScope.drawShape(s: MoveShape, b: MoveBounds) {
    when (s) {
        is MoveShape.Line -> drawLine(
            Color(s.color), Offset(s.a.x, s.a.y), Offset(s.b.x, s.b.y), s.width,
            cap = StrokeCap.Round, pathEffect = if (s.dashed) dash else null,
        )
        is MoveShape.Dot -> drawCircle(Color(s.color), s.r, Offset(s.c.x, s.c.y))
        is MoveShape.Ring -> drawCircle(Color(s.color), s.r, Offset(s.c.x, s.c.y), style = Stroke(s.width))
        is MoveShape.Poly -> {
            val path = Path().apply {
                moveTo(s.points[0].x, s.points[0].y)
                s.points.drop(1).forEach { lineTo(it.x, it.y) }
                close()
            }
            drawPath(path, Color(s.color))
            drawPath(path, Color(s.color), style = Stroke(4f, join = StrokeJoin.Round))
        }
        is MoveShape.Floor -> drawLine(
            Color(MoveColors.FLOOR), Offset(b.left, s.y), Offset(b.left + b.width, s.y), 2f, cap = StrokeCap.Round,
        )
    }
}
