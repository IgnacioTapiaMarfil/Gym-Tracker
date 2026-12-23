package com.example.gymtracker.ui.exercises

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.gymtracker.data.DirectoryEntry
import com.example.gymtracker.data.DirectorySection
import com.example.gymtracker.data.GymRepository
import com.example.gymtracker.data.MuscleSelection
import com.example.gymtracker.data.buildDirectory
import com.example.gymtracker.data.exerciseInfo
import com.example.gymtracker.data.exerciseKey
import com.example.gymtracker.data.filterDirectory
import com.example.gymtracker.data.sessionsByExercise
import com.example.gymtracker.ui.components.GymIcons
import com.example.gymtracker.ui.exercise.ExerciseInfoSheet
import com.example.gymtracker.ui.exercise.MuscleEditorDialog
import com.example.gymtracker.ui.formatMark
import com.example.gymtracker.ui.theme.Condensed
import com.example.gymtracker.ui.theme.Gym
import com.example.gymtracker.ui.theme.GymText
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExercisesViewModel(private val repo: GymRepository) : ViewModel() {
    /** null mientras carga. */
    val sections: StateFlow<List<DirectorySection>?> = repo.observeAllDays()
        .map { buildDirectory(sessionsByExercise(it)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val customMuscles: StateFlow<Map<String, MuscleSelection>> = repo.observeCustomMuscles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    fun setCustomMuscles(name: String, gear: String, muscles: MuscleSelection) {
        viewModelScope.launch { repo.setCustomMuscles(name, gear, muscles) }
    }
}

/** Todos los ejercicios por grupo, en desplegables, con buscador. Tocar uno abre su ficha. */
@Composable
fun ExercisesScreen(vm: ExercisesViewModel, onOpenHistory: (name: String, gear: String) -> Unit) {
    val all by vm.sections.collectAsStateWithLifecycle()
    val customMuscles by vm.customMuscles.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var open by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var infoFor by remember { mutableStateOf<DirectoryEntry?>(null) }
    var musclesFor by remember { mutableStateOf<DirectoryEntry?>(null) }
    val searching = query.isNotBlank()
    val shown = remember(all, query) { all?.let { filterDirectory(it, query) } }

    Column(Modifier.fillMaxSize().imePadding()) {
        Text("Ejercicios", style = GymText.Display, modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Buscar") },
            leadingIcon = { Icon(GymIcons.Search, contentDescription = null, tint = Gym.Muted, modifier = Modifier.size(20.dp)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
        )
        val sections = shown ?: return@Column
        LazyColumn(Modifier.fillMaxSize()) {
            if (sections.isEmpty()) {
                item { Text("Nada coincide", color = Gym.Muted, modifier = Modifier.padding(20.dp)) }
            }
            sections.forEach { section ->
                val expanded = searching || section.title in open
                item(key = "g-${section.title}") {
                    GroupHeader(section, expanded, enabled = !searching) {
                        open = if (section.title in open) open - section.title else open + section.title
                    }
                }
                if (expanded) {
                    items(section.entries, key = { "${section.title}|${it.name}|${it.gear}" }) { e ->
                        ExerciseRow(e) {
                            if (e.isCardio) onOpenHistory(e.name, e.gear) else infoFor = e
                        }
                    }
                }
            }
        }
    }

    infoFor?.let { e ->
        val info = exerciseInfo(e.name, e.gear, customMuscles)
        ExerciseInfoSheet(
            info = info,
            onEditMuscles = if (info.catalog == null) ({ musclesFor = e }) else null,
            onDismiss = { infoFor = null },
            sessions = e.sessions,
            onOpenHistory = { infoFor = null; onOpenHistory(e.name, e.gear) },
        )
    }
    musclesFor?.let { e ->
        MuscleEditorDialog(
            exerciseName = e.name,
            initial = customMuscles[exerciseKey(e.name, e.gear)] ?: MuscleSelection(),
            onSave = { vm.setCustomMuscles(e.name, e.gear, it); musclesFor = null },
            onDismiss = { musclesFor = null },
        )
    }
}

@Composable
private fun GroupHeader(section: DirectorySection, expanded: Boolean, enabled: Boolean, onToggle: () -> Unit) {
    val turn by animateFloatAsState(if (expanded) 180f else 0f, label = "flecha")
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(Gym.Background)
                .clickable(enabled = enabled, onClickLabel = if (expanded) "Plegar" else "Desplegar", onClick = onToggle)
                .padding(start = 16.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                section.title.uppercase(),
                fontFamily = Condensed,
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp,
                letterSpacing = 1.2.sp,
            )
            Spacer(Modifier.width(8.dp))
            Text("${section.entries.size}", color = Gym.Muted, fontSize = 14.sp, modifier = Modifier.weight(1f))
            Icon(GymIcons.ChevronDown, contentDescription = null, tint = Gym.Muted, modifier = Modifier.size(20.dp).rotate(turn))
        }
        HorizontalDivider(color = Gym.Line)
    }
}

@Composable
private fun ExerciseRow(e: DirectoryEntry, onOpen: () -> Unit) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clickable(onClickLabel = "Ficha de ${e.name}", onClick = onOpen)
                .padding(start = 28.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(e.name) }
                    if (!e.isCardio) withStyle(SpanStyle(color = Gym.Faint)) { append(" | " + e.gear) }
                },
                Modifier.weight(1f),
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            e.best?.let { Text(formatMark(it), style = GymText.Number.copy(fontSize = 17.sp, lineHeight = 20.sp), modifier = Modifier.padding(start = 8.dp)) }
        }
        HorizontalDivider(color = Gym.Line.copy(alpha = 0.5f), modifier = Modifier.padding(start = 28.dp))
    }
}
