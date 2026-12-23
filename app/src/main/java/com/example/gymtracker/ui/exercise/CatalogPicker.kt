package com.example.gymtracker.ui.exercise

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.gymtracker.data.CatalogExercise
import com.example.gymtracker.data.ExerciseCatalog
import com.example.gymtracker.data.ExerciseInfo
import com.example.gymtracker.data.MuscleGroup
import com.example.gymtracker.data.searchKey
import com.example.gymtracker.ui.components.GymIcons
import com.example.gymtracker.ui.theme.Condensed
import com.example.gymtracker.ui.theme.Gym

/** Los ejercicios de la lista que encajan con lo escrito (por nombre, nombre alternativo, material o músculo). */
internal fun filterCatalog(query: String, all: List<CatalogExercise> = ExerciseCatalog.all): List<CatalogExercise> {
    val words = searchKey(query).split(' ').filter { it.isNotEmpty() }
    if (words.isEmpty()) return all
    return all.filter { e ->
        val text = searchKey(
            (listOf(e.name, e.gear, e.group.label) + e.aliases + (e.muscles.primary + e.muscles.secondary).map { it.label })
                .joinToString(" "),
        )
        words.all { it in text }
    }
}

/** "Ver lista": todos los ejercicios de la lista por grupo muscular, con buscador. */
@Composable
fun CatalogPicker(onPick: (CatalogExercise) -> Unit, onDismiss: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var infoFor by remember { mutableStateOf<CatalogExercise?>(null) }
    val shown = remember(query) { filterCatalog(query).groupBy { it.group }.toSortedMap(compareBy(MuscleGroup::ordinal)) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .background(Gym.Background)
                .windowInsetsPadding(WindowInsets.statusBars)
                .imePadding(),
        ) {
            Row(Modifier.padding(start = 4.dp, end = 16.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClickLabel = "Volver", role = Role.Button, onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(GymIcons.ArrowLeft, contentDescription = "Volver", tint = Gym.Text)
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Buscar") },
                    leadingIcon = { Icon(GymIcons.Search, contentDescription = null, tint = Gym.Muted, modifier = Modifier.size(20.dp)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.weight(1f),
                )
            }
            LazyColumn(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.navigationBars)) {
                if (shown.isEmpty()) {
                    item { Text("Nada coincide", color = Gym.Muted, modifier = Modifier.padding(20.dp)) }
                }
                shown.forEach { (group, list) ->
                    item(key = "g-${group.name}") {
                        Text(
                            group.label.uppercase(),
                            fontFamily = Condensed,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            letterSpacing = 1.2.sp,
                            color = Gym.Muted,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Gym.Background)
                                .padding(start = 18.dp, top = 16.dp, bottom = 6.dp),
                        )
                    }
                    items(list, key = { "${it.name}|${it.gear}" }) { e ->
                        CatalogRow(e, onPick = { onPick(e) }, onInfo = { infoFor = e })
                    }
                }
            }
        }
    }

    infoFor?.let { e ->
        ExerciseInfoSheet(ExerciseInfo(e.name, e.gear, e.muscles, e), onEditMuscles = null, onDismiss = { infoFor = null })
    }
}

@Composable
private fun CatalogRow(e: CatalogExercise, onPick: () -> Unit, onInfo: () -> Unit) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clickable(onClickLabel = "Elegir ${e.name}", onClick = onPick)
                .padding(start = 18.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(e.name) }
                    withStyle(SpanStyle(color = Gym.Muted)) { append(" | " + e.gear) }
                },
                Modifier.weight(1f),
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            InfoButton("Ficha de ${e.name}", onInfo)
        }
        HorizontalDivider(color = Gym.Line, modifier = Modifier.padding(start = 18.dp))
    }
}

/** El botón ⓘ que abre la ficha de un ejercicio. */
@Composable
fun InfoButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(40.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClickLabel = label, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(GymIcons.Info, contentDescription = label, tint = Gym.Muted, modifier = Modifier.size(20.dp))
    }
}
