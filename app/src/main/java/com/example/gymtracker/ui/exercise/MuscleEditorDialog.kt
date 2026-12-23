package com.example.gymtracker.ui.exercise

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.gymtracker.data.Muscle
import com.example.gymtracker.data.MuscleSelection
import com.example.gymtracker.ui.theme.Gym
import com.example.gymtracker.ui.theme.GymText

/** Marcar los músculos principales y secundarios de un ejercicio propio, viendo el cuerpo a la vez. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MuscleEditorDialog(
    exerciseName: String,
    initial: MuscleSelection,
    onSave: (MuscleSelection) -> Unit,
    onDismiss: () -> Unit,
) {
    var selection by remember { mutableStateOf(initial) }
    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = Gym.Text,
        selectedLabelColor = Gym.Background,
        labelColor = Gym.Text,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Gym.Surface,
        title = { Text("Músculos de $exerciseName") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth().height(150.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    MuscleBody(selection, back = false)
                    MuscleBody(selection, back = true)
                }
                listOf(true to "Principales", false to "Secundarios").forEach { (primary, title) ->
                    Text(title, color = Gym.Muted, style = GymText.Label)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Muscle.entries.forEach { m ->
                            val on = m in (if (primary) selection.primary else selection.secondary)
                            FilterChip(
                                selected = on,
                                onClick = {
                                    // Un músculo es principal o secundario, no las dos cosas.
                                    selection = if (primary) {
                                        MuscleSelection(if (on) selection.primary - m else selection.primary + m, selection.secondary - m)
                                    } else {
                                        MuscleSelection(selection.primary - m, if (on) selection.secondary - m else selection.secondary + m)
                                    }
                                },
                                label = { Text(m.label) },
                                colors = chipColors,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(selection) }) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
