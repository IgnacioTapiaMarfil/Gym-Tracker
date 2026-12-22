package com.example.gymtracker.update

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import kotlinx.coroutines.launch

private enum class Step { IDLE, DOWNLOADING, FAILED }

/** Franja sobre las pestañas cuando hay una versión nueva en GitHub. No ocupa nada si no la hay. */
@Composable
fun UpdateBar() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var update by remember { mutableStateOf<AppUpdate?>(null) }
    var step by remember { mutableStateOf(Step.IDLE) }
    LaunchedEffect(Unit) { update = Updater.check() }

    val u = update ?: return
    Row(
        Modifier
            .fillMaxWidth()
            .background(Gym.Surface)
            .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            when (step) {
                Step.IDLE -> "Versión ${u.versionName} disponible"
                Step.DOWNLOADING -> "Descargando…"
                Step.FAILED -> "No se pudo descargar"
            },
            color = Gym.Muted,
            modifier = Modifier.weight(1f),
        )
        if (step != Step.DOWNLOADING) {
            TextButton(onClick = {
                if (!Updater.canInstall(context)) {
                    // La primera vez Android pide permiso; al volver se toca otra vez.
                    Updater.openInstallPermission(context)
                    return@TextButton
                }
                step = Step.DOWNLOADING
                scope.launch {
                    step = runCatching { Updater.install(context, Updater.download(context, u)) }
                        .fold({ Step.IDLE }, { Step.FAILED })
                }
            }) { Text(if (step == Step.FAILED) "Reintentar" else "Actualizar") }
        }
    }
}
