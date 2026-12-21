package com.example.gymtracker.data

import android.content.Context
import androidx.core.content.edit

/**
 * Plantillas de ejemplo que se crean la primera vez que se abre la app.
 * Se pueden editar o borrar; no vuelven a aparecer.
 */
object SampleData {
    private const val PREFS = "gymtracker"
    private const val KEY_SEEDED = "seeded_v1"

    suspend fun seedIfNeeded(context: Context, repo: GymRepository) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_SEEDED, false)) return
        if (repo.templateCount() == 0) {
            repo.insertTemplate(
                "Empuje", SheetColors.RED,
                listOf(
                    Triple("Press banca", "Barra", listOf(10 to 60.0, 8 to 70.0, 6 to 80.0, 6 to 80.0)),
                    Triple("Press militar", "Barra", List(3) { 8 to 40.0 }),
                    Triple("Press inclinado", "Mancuernas", List(3) { 10 to 24.0 }),
                    Triple("Aperturas", "Polea", List(3) { 12 to 15.0 }),
                    Triple("Fondos", "Con lastre", List(3) { 10 to 10.0 }),
                ),
            )
            repo.insertTemplate(
                "Tirón", SheetColors.BLUE,
                listOf(
                    Triple("Dominadas", "Peso corporal", List(4) { 8 to 0.0 }),
                    Triple("Remo con barra", "Barra", List(4) { 10 to 60.0 }),
                    Triple("Jalón al pecho", "Polea", List(3) { 12 to 50.0 }),
                    Triple("Curl con barra", "Barra", List(3) { 12 to 30.0 }),
                ),
            )
            repo.insertTemplate(
                "Pierna", SheetColors.YELLOW,
                listOf(
                    Triple("Sentadilla", "Barra", listOf(10 to 60.0, 8 to 80.0, 8 to 80.0, 6 to 90.0)),
                    Triple("Peso muerto rumano", "Barra", List(3) { 10 to 70.0 }),
                    Triple("Prensa", "Máquina", List(3) { 10 to 140.0 }),
                    Triple("Gemelos", "Máquina", List(4) { 15 to 50.0 }),
                ),
            )
        }
        prefs.edit { putBoolean(KEY_SEEDED, true) }
    }
}
