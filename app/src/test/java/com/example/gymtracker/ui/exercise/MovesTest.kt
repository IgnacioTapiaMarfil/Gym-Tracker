package com.example.gymtracker.ui.exercise

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MovesTest {
    private fun finite(p: Pt) = p.x.isFinite() && p.y.isFinite()

    @Test
    fun everyMoveDrawsFiniteShapesAllAlongTheMovement() {
        for ((id, move) in Moves.all) {
            for (i in 0..10) {
                for (s in move.frame(i / 10f)) {
                    val ok = when (s) {
                        is MoveShape.Line -> finite(s.a) && finite(s.b)
                        is MoveShape.Dot -> finite(s.c)
                        is MoveShape.Ring -> finite(s.c)
                        is MoveShape.Poly -> s.points.all(::finite)
                        is MoveShape.Floor -> s.y.isFinite()
                    }
                    assertTrue("$id en ${i / 10f}", ok)
                }
            }
            assertTrue(id, move.bounds.width > 50 && move.bounds.height > 50)
        }
    }

    @Test
    fun limbsKeepTheirLength() {
        // Brazo cercano del press banca: hombro-codo 33 en cualquier punto.
        val move = Moves.get("press_banca")!!
        for (i in 0..4) {
            val arm = move.frame(i / 4f).filterIsInstance<MoveShape.Line>().filter { it.width == 11f }.last()
            val len = kotlin.math.hypot(arm.b.x - arm.a.x, arm.b.y - arm.a.y)
            assertEquals(33f, len, 0.01f)
        }
    }

    @Test
    fun cycleHoldsGoesAndComesBack() {
        assertEquals(0f, Move.progress(0), 0f)
        assertEquals(1f, Move.progress((Move.HOLD_START + Move.GO + 10).toLong()), 0f)
        assertEquals(0f, Move.progress(Move.CYCLE.toLong()), 0f)
        val mid = Move.progress((Move.HOLD_START + Move.GO / 2).toLong())
        assertTrue(mid in 0.4f..0.6f)
    }

    @Test
    fun variantsInheritFromTheirBase() {
        val text = """
            @a weight=plate
            scene floor 176
            start hip 150 76 | hand 150 140 | foot 150 170
            end hand 150 10
            @b <a weight=db
        """.trimIndent()
        val moves = Moves.parse(text)
        val b = moves.getValue("b")
        assertTrue(b.frame(0f).none { it is MoveShape.Ring && it.r == 23f })
        assertTrue(b.frame(0f).any { it is MoveShape.Ring && it.r == 8f })
    }
}
