package com.example.gymtracker.ui.exercise

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/*
 * Animaciones de los ejercicios: un muñeco sencillo que pasa de la postura inicial a la final.
 * Todo es Kotlin puro (sin Compose) para poder probarlo; la pantalla solo dibuja las formas de [Move.frame].
 */

data class Pt(val x: Float, val y: Float) {
    operator fun plus(o: Pt) = Pt(x + o.x, y + o.y)
    operator fun minus(o: Pt) = Pt(x - o.x, y - o.y)
    operator fun times(k: Float) = Pt(x * k, y * k)
}

private fun dir(deg: Float): Pt = (deg * PI.toFloat() / 180f).let { Pt(cos(it), sin(it)) }
private fun angleOf(v: Pt): Float = atan2(v.y, v.x) * 180f / PI.toFloat()
private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t
private fun lerp(a: Pt, b: Pt, t: Float) = Pt(lerp(a.x, b.x, t), lerp(a.y, b.y, t))

/** Interpola dos ángulos por el camino más corto. */
private fun angleLerp(a: Float, b: Float, t: Float): Float {
    val d = (((b - a) % 360f + 540f) % 360f) - 180f
    return a + d * t
}

/** Colores del muñeco y del decorado (ARGB). */
object MoveColors {
    const val FIG = 0xFFC9D4E6
    const val FAR = 0xFF66758F
    const val BENCH = 0xFF3A4865
    const val PLATE = 0xFF56688A
    const val CARD = 0xFF1F2A40
    const val FLOOR = 0xFF33415C
    const val CABLE = 0xFF7F8DA6
}

sealed interface MoveShape {
    /** Trazo con los extremos redondeados. */
    data class Line(val a: Pt, val b: Pt, val width: Float, val color: Long, val dashed: Boolean = false) : MoveShape
    data class Dot(val c: Pt, val r: Float, val color: Long) : MoveShape
    data class Ring(val c: Pt, val r: Float, val width: Float, val color: Long) : MoveShape
    data class Poly(val points: List<Pt>, val color: Long) : MoveShape
    /** El suelo: una línea horizontal de lado a lado del dibujo. */
    data class Floor(val y: Float) : MoveShape
}

/** Zona del dibujo que hay que enseñar para que quepa toda la animación. */
data class MoveBounds(val left: Float, val top: Float, val width: Float, val height: Float)

private const val FOOT = 19f
private const val HEAD_D = 22f
private const val HEAD_R = 11.5f
private val FAR_SHIFT = Pt(6f, -2f)

/** Una postura tal como se escribe: cada campo es una lista de números. */
private typealias RawPose = Map<String, List<Float>>

class Move internal constructor(
    val id: String,
    private val header: Map<String, String>,
    private val scene: List<List<String>>,
    private val start: RawPose,
    private val end: RawPose,
) {
    private val front = header["view"] == "front"
    private val face = header["face"]?.toFloatOrNull() ?: 1f
    private val torsoLen = num("torsolen", 60f)
    private val upper = num("upper", 33f)
    private val fore = num("fore", 31f)
    private val thigh = num("thigh", 48f)
    private val shin = num("shin", 47f)
    private val weight = header["weight"] ?: "none"
    private val armsFk = header["arms"] == "fk"
    private val legsFk = header["legs"] == "fk"
    private val ownFarLeg = front || "foot2" in start || "foot2" in end

    /** Sin movimiento (la plancha): solo una postura. */
    val isStatic: Boolean = header["static"] == "true"

    private fun num(key: String, default: Float) = header[key]?.toFloatOrNull() ?: default

    private class Pose(
        val hip: Pt, val torso: Float, val neck: Float, val shrug: Float, val neckBase: Pt,
        val shN: Pt, val shF: Pt, val hipN: Pt, val hipF: Pt,
        val handN: Pt, val handF: Pt, val footN: Pt, val footF: Pt,
        val toeN: Float, val toeF: Float,
        val eN: Int, val eF: Int, val kN: Int, val kF: Int,
    )

    private fun RawPose.pt(key: String): Pt? = get(key)?.let { Pt(it[0], it[1]) }
    private fun RawPose.f(key: String): Float? = get(key)?.firstOrNull()

    private fun resolve(p: RawPose): Pose {
        val hip = p.pt("hip") ?: error("$id: falta hip")
        val torso = p.f("torso") ?: -90f
        val neck = p.f("neck") ?: 0f
        val shrug = p.f("shrug") ?: 0f
        val n = hip + dir(torso) * torsoLen
        fun mirror(q: Pt) = Pt(2 * hip.x - q.x, q.y)
        val hand = p.pt("hand") ?: error("$id: falta hand")
        val foot = p.pt("foot") ?: error("$id: falta foot")
        val toeN = p.f("toe") ?: if (front) 15f else if (face > 0) 0f else 180f
        fun sign(poseKey: String, headerKey: String, default: Int): Int =
            p.f(poseKey)?.toInt() ?: header[headerKey]?.toIntOrNull() ?: default
        val eN = sign("elbow", "elbow", 1)
        val kN = sign("knee", "knee", -1)
        return Pose(
            hip = hip, torso = torso, neck = neck, shrug = shrug, neckBase = n,
            shN = if (front) Pt(n.x + 16, n.y - shrug) else Pt(n.x, n.y - shrug),
            shF = if (front) Pt(n.x - 16, n.y - shrug) else Pt(n.x, n.y - shrug),
            hipN = if (front) Pt(hip.x + 9, hip.y) else hip,
            hipF = if (front) Pt(hip.x - 9, hip.y) else hip,
            handN = hand,
            handF = p.pt("hand2") ?: if (front) mirror(hand) else hand + Pt(6f, -3f),
            footN = foot,
            footF = p.pt("foot2") ?: if (front) mirror(foot) else foot + Pt(7f, -2f),
            toeN = toeN,
            toeF = p.f("toe2") ?: if (front) 180f - toeN else toeN,
            eN = eN, kN = kN,
            eF = sign("elbow2", "elbow2", if (front) -eN else eN),
            kF = sign("knee2", "knee2", if (front) -kN else kN),
        )
    }

    private val a = resolve(start)
    private val b = resolve(end)

    /** Ángulos de los dos tramos de un brazo o una pierna para que su punta llegue a [target]. */
    private fun ik(root: Pt, target: Pt, l1: Float, l2: Float, sign: Int): Pair<Float, Float> {
        val dx = target.x - root.x
        val dy = target.y - root.y
        val d = hypot(dx, dy).coerceIn(abs(l1 - l2) + 0.01f, l1 + l2 - 0.01f)
        val t0 = atan2(dy, dx)
        val al = acos(((l1 * l1 + d * d - l2 * l2) / (2 * l1 * d)).coerceIn(-1f, 1f))
        val t1 = t0 + sign * al
        val mid = Pt(root.x + l1 * cos(t1), root.y + l1 * sin(t1))
        val t2 = atan2(target.y - mid.y, target.x - mid.x)
        return t1 * 180f / PI.toFloat() to t2 * 180f / PI.toFloat()
    }

    private fun chain(root: Pt, a1: Float, a2: Float, l1: Float, l2: Float): List<Pt> {
        val mid = root + dir(a1) * l1
        return listOf(root, mid, mid + dir(a2) * l2)
    }

    /** Las formas que hay que dibujar en el punto [p] del movimiento (0 = postura inicial, 1 = final). */
    fun frame(p: Float, withTrail: Boolean = true): List<MoveShape> {
        val t = p.coerceIn(0f, 1f)
        val hip = lerp(a.hip, b.hip, t)
        val torso = angleLerp(a.torso, b.torso, t)
        val neck = lerp(a.neck, b.neck, t)
        val shrug = lerp(a.shrug, b.shrug, t)
        val cur = resolve(
            start + mapOf(
                "hip" to listOf(hip.x, hip.y), "torso" to listOf(torso),
                "neck" to listOf(neck), "shrug" to listOf(shrug),
            ),
        )

        fun limb(root: (Pose) -> Pt, target: (Pose) -> Pt, sign: (Pose) -> Int, l1: Float, l2: Float, fk: Boolean): List<Pt> {
            return if (fk) {
                val sa = ik(root(a), target(a), l1, l2, sign(a))
                val sb = ik(root(b), target(b), l1, l2, sign(b))
                chain(root(cur), angleLerp(sa.first, sb.first, t), angleLerp(sa.second, sb.second, t), l1, l2)
            } else {
                val tg = lerp(target(a), target(b), t)
                val an = ik(root(cur), tg, l1, l2, if (t < 0.5f) sign(a) else sign(b))
                chain(root(cur), an.first, an.second, l1, l2)
            }
        }

        val armN = limb({ it.shN }, { it.handN }, { it.eN }, upper, fore, armsFk)
        val armF = limb({ it.shF }, { it.handF }, { it.eF }, upper, fore, armsFk)
        val legN = limb({ it.hipN }, { it.footN }, { it.kN }, thigh, shin, legsFk)
        // Sin foot2, la pierna de atrás es la misma que la de delante, un poco desplazada
        val legF = if (ownFarLeg) limb({ it.hipF }, { it.footF }, { it.kF }, thigh, shin, legsFk)
        else legN.map { it + FAR_SHIFT }
        val toeN = angleLerp(a.toeN, b.toeN, t)
        val toeF = angleLerp(a.toeF, b.toeF, t)
        val n = cur.neckBase
        val head = n + dir(torso + neck) * HEAD_D

        val out = mutableListOf<MoveShape>()
        fun line(p1: Pt, p2: Pt, w: Float, c: Long, dashed: Boolean = false) = out.add(MoveShape.Line(p1, p2, w, c, dashed))
        fun dot(c: Pt, r: Float, color: Long) = out.add(MoveShape.Dot(c, r, color))
        fun ring(c: Pt, r: Float, w: Float, color: Long) = out.add(MoveShape.Ring(c, r, w, color))

        for (item in scene) {
            val v = item.drop(1).map { it.toFloat() }
            when (item[0]) {
                "floor" -> out.add(MoveShape.Floor(v[0]))
                "line" -> line(Pt(v[0], v[1]), Pt(v[2], v[3]), v[4], MoveColors.BENCH)
                "dot" -> dot(Pt(v[0], v[1]), v[2], MoveColors.BENCH)
            }
        }
        header["cable"]?.let { spec ->
            val (x, y) = spec.split(',').map { it.toFloat() }
            val anchor = Pt(x, y)
            val farAnchor = Pt(2 * hip.x - x, y)
            val bar = weight == "fbar"
            line(anchor, if (bar) lerp(armN[2], armF[2], 0.5f) else armN[2], 1.6f, MoveColors.CABLE)
            if (front && !bar) line(farAnchor, armF[2], 1.6f, MoveColors.CABLE)
            ring(anchor, 5f, 2.5f, MoveColors.PLATE)
            if (front && !bar) ring(farAnchor, 5f, 2.5f, MoveColors.PLATE)
        }
        if (withTrail && header["trail"] == "true") {
            line(handAt(0f), handAt(1f), 1.5f, MoveColors.CABLE, dashed = true)
        }
        if (weight == "plate") {
            ring(armN[2], 23f, 7f, MoveColors.PLATE)
            dot(armN[2], 4f, MoveColors.PLATE)
        }

        fun leg(points: List<Pt>, toe: Float, color: Long, w: FloatArray) {
            line(points[0], points[1], w[0], color)
            line(points[1], points[2], w[1], color)
            line(points[2], points[2] + dir(toe) * FOOT, w[2], color)
        }
        fun arm(points: List<Pt>) {
            line(points[0], points[1], 15f, MoveColors.CARD)
            line(points[1], points[2], 13.5f, MoveColors.CARD)
            dot(points[2], 7.5f, MoveColors.CARD)
            line(points[0], points[1], 11f, MoveColors.FIG)
            line(points[1], points[2], 9.5f, MoveColors.FIG)
            dot(points[2], 5.2f, MoveColors.FIG)
        }
        fun handWeight(points: List<Pt>, color: Long) {
            val hand = points[2]
            when (weight) {
                "db" -> {
                    ring(hand, 8f, 4.5f, color)
                    dot(hand, 2.2f, color)
                }
                "hammer" -> {
                    val u = dir(angleOf(hand - points[1]))
                    val v = Pt(-u.y, u.x)
                    val e1 = hand + v * -11f
                    val e2 = hand + v * 11f
                    line(e1, e2, 3.5f, color)
                    line(e1 + u * -5f, e1 + u * 5f, 6f, color)
                    line(e2 + u * -5f, e2 + u * 5f, 6f, color)
                }
                // Asa de máquina: un agarre corto, cruzado al antebrazo
                "handle" -> {
                    val u = dir(angleOf(hand - points[1]))
                    val v = Pt(-u.y, u.x)
                    line(hand + v * -8f, hand + v * 8f, 5f, color)
                }
                // Kettlebell: el asa en la mano y la bola colgando
                "kb" -> {
                    val u = dir(angleOf(hand - points[1]))
                    ring(hand, 5f, 3f, color)
                    dot(hand + u * 13f, 9f, color)
                }
            }
        }

        val nearLegW = floatArrayOf(15f, 11f, 6.5f)
        leg(legF, toeF, if (front) MoveColors.FIG else MoveColors.FAR, if (front) nearLegW else floatArrayOf(14f, 10f, 6f))
        if (!front) {
            line(armF[0], armF[1], 10f, MoveColors.FAR)
            line(armF[1], armF[2], 8.5f, MoveColors.FAR)
            dot(armF[2], 4.6f, MoveColors.FAR)
            handWeight(armF, MoveColors.FAR)
        }
        if (front) {
            leg(legN, toeN, MoveColors.FIG, nearLegW)
            out.add(
                MoveShape.Poly(
                    listOf(Pt(n.x - 19, n.y - 3), Pt(n.x + 19, n.y - 3), Pt(hip.x + 13, hip.y + 5), Pt(hip.x - 13, hip.y + 5)),
                    MoveColors.FIG,
                ),
            )
            line(n, head, 8f, MoveColors.FIG)
        } else {
            line(n, head, 9f, MoveColors.FIG)
            line(n, hip, 22f, MoveColors.FIG)
        }
        dot(head, HEAD_R, MoveColors.FIG)
        if (!front) {
            header["sled"]?.toFloatOrNull()?.let { push ->
                val c = legN[2] + dir(toeN) * 9f + dir(push) * 7f
                line(c + dir(toeN) * -26f, c + dir(toeN) * 26f, 7f, MoveColors.PLATE)
            }
            leg(legN, toeN, MoveColors.FIG, nearLegW)
        }
        header["pad"]?.toFloatOrNull()?.let { side -> dot(legN[2] + dir(toeN) * (8f * side), 6.5f, MoveColors.PLATE) }
        if (weight == "fbar") {
            val u = dir(angleOf(armN[2] - armF[2]))
            line(armF[2] + u * -14f, armN[2] + u * 14f, 4f, MoveColors.PLATE)
        }
        if (front) {
            handWeight(armF, MoveColors.PLATE)
            arm(armF)
        }
        handWeight(armN, MoveColors.PLATE)
        arm(armN)
        return out
    }

    /** Dónde está la mano cercana en [p] (para la línea discontinua del recorrido). */
    private fun handAt(p: Float): Pt =
        frame(p, withTrail = false).filterIsInstance<MoveShape.Dot>().last { it.r == 5.2f }.c

    /** Zona que ocupa la animación entera, con un margen. */
    val bounds: MoveBounds by lazy {
        var x0 = Float.MAX_VALUE
        var y0 = Float.MAX_VALUE
        var x1 = -Float.MAX_VALUE
        var y1 = -Float.MAX_VALUE
        var floor: Float? = null
        fun grow(c: Pt, r: Float) {
            x0 = min(x0, c.x - r); y0 = min(y0, c.y - r)
            x1 = max(x1, c.x + r); y1 = max(y1, c.y + r)
        }
        for (i in 0..20) {
            for (s in frame(i / 20f)) when (s) {
                is MoveShape.Line -> { grow(s.a, s.width / 2); grow(s.b, s.width / 2) }
                is MoveShape.Dot -> grow(s.c, s.r)
                is MoveShape.Ring -> grow(s.c, s.r + s.width / 2)
                is MoveShape.Poly -> s.points.forEach { grow(it, 0f) }
                is MoveShape.Floor -> floor = s.y
            }
        }
        floor?.let { y1 = max(y1, it + 1) }
        val pad = 8f
        MoveBounds(x0 - pad, y0 - pad, x1 - x0 + 2 * pad, y1 - y0 + 2 * pad)
    }

    companion object {
        // Quieto en la postura inicial, va despacio a la final, pausa y vuelve.
        const val HOLD_START = 700
        const val GO = 1400
        const val HOLD_END = 250
        const val BACK = 950
        const val CYCLE = HOLD_START + GO + HOLD_END + BACK

        private fun ease(t: Float) = if (t < 0.5f) 2 * t * t else 1 - (-2 * t + 2).pow(2) / 2

        /** En qué punto del movimiento se está a los [ms] milisegundos del ciclo. */
        fun progress(ms: Long): Float {
            var t = (ms % CYCLE).toFloat()
            if (t < HOLD_START) return 0f
            t -= HOLD_START
            if (t < GO) return ease(t / GO)
            t -= GO
            if (t < HOLD_END) return 1f
            return 1 - ease((t - HOLD_END) / BACK)
        }
    }
}

/** Todas las animaciones, por id. */
object Moves {
    val all: Map<String, Move> by lazy { parse(MOVE_DATA) }

    fun get(id: String?): Move? = id?.let { all[it] }

    private class Raw(val id: String, val base: String?) {
        val header = mutableMapOf<String, String>()
        var scene: List<List<String>>? = null
        val start = mutableMapOf<String, List<Float>>()
        val end = mutableMapOf<String, List<Float>>()
    }

    private class Resolved(val header: Map<String, String>, val scene: List<List<String>>, val start: RawPose, val endOnly: RawPose)

    internal fun parse(text: String): Map<String, Move> {
        val raw = linkedMapOf<String, Raw>()
        var cur: Raw? = null
        for (rawLine in text.lines()) {
            val line = rawLine.trim()
            if (line.isEmpty() || line.startsWith("#")) continue
            if (line.startsWith("@")) {
                val tokens = line.split(Regex("\\s+"))
                val r = Raw(tokens[0].drop(1), tokens.drop(1).firstOrNull { it.startsWith("<") }?.drop(1))
                for (tok in tokens.drop(1)) when {
                    tok.startsWith("<") -> Unit
                    '=' in tok -> r.header[tok.substringBefore('=')] = tok.substringAfter('=')
                    tok.startsWith("no") -> r.header[tok.drop(2)] = "false"
                    else -> r.header[tok] = "true"
                }
                raw[r.id] = r
                cur = r
                continue
            }
            val r = cur ?: error("Línea fuera de un bloque: $line")
            val kind = line.substringBefore(' ')
            val items = line.substringAfter(' ').split('|').map { it.trim().split(Regex("\\s+")) }
            when (kind) {
                "scene" -> r.scene = items
                "start", "end" -> {
                    val target = if (kind == "start") r.start else r.end
                    for (it in items) target[it[0]] = it.drop(1).map(String::toFloat)
                }
                else -> error("${r.id}: línea desconocida «$kind»")
            }
        }
        val done = mutableMapOf<String, Resolved>()
        fun resolve(id: String): Resolved = done.getOrPut(id) {
            val r = raw[id] ?: error("No existe la animación «$id»")
            val base = r.base?.let(::resolve)
            Resolved(
                header = (base?.header ?: emptyMap()) + r.header,
                scene = r.scene ?: base?.scene ?: emptyList(),
                start = (base?.start ?: emptyMap()) + r.start,
                endOnly = (base?.endOnly ?: emptyMap()) + r.end,
            )
        }
        return raw.keys.associateWith { id ->
            val m = resolve(id)
            Move(id, m.header, m.scene, m.start, m.start + m.endOnly)
        }
    }
}
