package com.example.gymtracker.update

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.gymtracker.ui.theme.Gym
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

enum class UpdateStep { IDLE, DOWNLOADING, FAILED }

/** Si hay versión nueva y en qué punto está: lo comparten el popup y el aviso de arriba. */
@Stable
class UpdateState(private val scope: CoroutineScope) {
    var update by mutableStateOf<AppUpdate?>(null)
    /** El popup se enseña una vez al abrir la app; al cerrarlo queda el aviso de arriba. */
    var dialogClosed by mutableStateOf(false)
    var step by mutableStateOf(UpdateStep.IDLE)

    fun start(context: Context) {
        val u = update ?: return
        dialogClosed = true
        if (!Updater.canInstall(context)) {
            // La primera vez Android pide permiso; al volver se toca "Actualizar" en el aviso.
            Updater.openInstallPermission(context)
            return
        }
        step = UpdateStep.DOWNLOADING
        scope.launch {
            step = runCatching { Updater.install(context, Updater.download(context, u)) }
                .fold({ UpdateStep.IDLE }, { UpdateStep.FAILED })
        }
    }
}

@Composable
fun rememberUpdateState(): UpdateState {
    val scope = rememberCoroutineScope()
    val state = remember { UpdateState(scope) }
    LaunchedEffect(Unit) { state.update = Updater.check() }
    return state
}

/** Popup en medio de la pantalla al abrir la app. */
@Composable
fun UpdateDialog(state: UpdateState) {
    val u = state.update ?: return
    if (state.dialogClosed) return
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = { state.dialogClosed = true },
        containerColor = Gym.Surface,
        title = { Text("Versión ${u.versionName} disponible") },
        confirmButton = { TextButton(onClick = { state.start(context) }) { Text("Actualizar") } },
        dismissButton = { TextButton(onClick = { state.dialogClosed = true }) { Text("Ahora no") } },
    )
}

/** Aviso fijo arriba del todo, una vez cerrado el popup sin actualizar. No ocupa nada si no hay versión nueva. */
@Composable
fun UpdateBar(state: UpdateState) {
    val u = state.update ?: return
    if (!state.dialogClosed) return
    val context = LocalContext.current
    Row(
        Modifier
            .fillMaxWidth()
            .background(Gym.Surface)
            .statusBarsPadding()
            .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            when (state.step) {
                UpdateStep.IDLE -> "Versión ${u.versionName} disponible"
                UpdateStep.DOWNLOADING -> "Descargando…"
                UpdateStep.FAILED -> "No se pudo descargar"
            },
            color = Gym.Muted,
            modifier = Modifier.weight(1f),
        )
        if (state.step != UpdateStep.DOWNLOADING) {
            TextButton(onClick = { state.start(context) }) {
                Text(if (state.step == UpdateStep.FAILED) "Reintentar" else "Actualizar")
            }
        }
    }
}
