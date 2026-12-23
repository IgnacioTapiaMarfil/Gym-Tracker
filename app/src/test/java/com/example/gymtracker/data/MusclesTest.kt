package com.example.gymtracker.data

import org.junit.Assert.assertEquals
import org.junit.Test

class MusclesTest {
    @Test
    fun upperAndLowerChestTogetherAreJustChest() {
        assertEquals(listOf("Pecho"), muscleLabels(setOf(Muscle.PECHO_SUP, Muscle.PECHO)))
        assertEquals(listOf("Pecho superior"), muscleLabels(setOf(Muscle.PECHO_SUP)))
        assertEquals(listOf("Hombro frontal", "Tríceps"), muscleLabels(setOf(Muscle.TRICEPS, Muscle.HOMBRO_ANT)))
    }

    @Test
    fun encodeDecodeAndLabels() {
        val m = setOf(Muscle.TRICEPS, Muscle.PECHO)
        assertEquals("PECHO,TRICEPS", MuscleSelection.encode(m))
        assertEquals(m, MuscleSelection.decode("PECHO,TRICEPS,NADA"))
        assertEquals(m, MuscleSelection.parseLabels("pecho, Triceps, algo"))
        assertEquals(emptySet<Muscle>(), MuscleSelection.decode(""))
    }

    @Test
    fun primaryWinsOverSecondary() {
        val s = MuscleSelection(setOf(Muscle.PECHO), setOf(Muscle.PECHO, Muscle.TRICEPS))
        assertEquals(MuscleLevel.PRIMARY, s.levelOf(Muscle.PECHO))
        assertEquals(MuscleLevel.SECONDARY, s.levelOf(Muscle.TRICEPS))
        assertEquals(null, s.levelOf(Muscle.GEMELOS))
    }
}
