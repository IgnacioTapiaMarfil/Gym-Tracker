package com.example.gymtracker.ui.exercise

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.gymtracker.data.ExerciseInfo
import com.example.gymtracker.data.MuscleSelection
import com.example.gymtracker.data.Session
import com.example.gymtracker.data.muscleLabels
import com.example.gymtracker.ui.components.GymIcons
import com.example.gymtracker.ui.theme.Condensed
import com.example.gymtracker.ui.theme.Gym
import com.example.gymtracker.ui.theme.GymText

internal val SheetColor = Color(0xFF172133)
internal val CardColor = Color(0xFF1F2A40)
private val RedDot = Color(0xFFFF5247)
private val CompactHeight = 292.dp

/**
 * Ficha de un ejercicio: una ventana que sale desde abajo con los cuerpos y la animación, que con
 * la flecha se amplía a pantalla completa. Tocar fuera la cierra. [onEditMuscles] solo en ejercicios
 * propios (los de la lista ya traen sus músculos).
 */
@Composable
fun ExerciseInfoSheet(
    info: ExerciseInfo,
    onEditMuscles: (() -> Unit)?,
    onDismiss: () -> Unit,
    /** Los días en que se hizo, del más antiguo al más reciente. */
    sessions: List<Session> = emptyList(),
    onOpenHistory: (() -> Unit)? = null,
) {
    val visible = remember { MutableTransitionState(false).apply { targetState = true } }
    var full by rememberSaveable { mutableStateOf(false) }
    val move = remember(info.move) { Moves.get(info.move) }
    fun close() { visible.targetState = false }
    LaunchedEffect(visible.currentState, visible.isIdle) {
        if (visible.isIdle && !visible.currentState && !visible.targetState) onDismiss()
    }

    Dialog(
        onDismissRequest = ::close,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        BackHandler { if (full) full = false else close() }
        BoxWithConstraints(Modifier.fillMaxSize()) {
            AnimatedVisibility(visible, enter = fadeIn(), exit = fadeOut()) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color(0x99040A12))
                        .clickable(remember { MutableInteractionSource() }, indication = null, onClickLabel = "Cerrar") { close() },
                )
            }
            val height by animateDpAsState(if (full) maxHeight else CompactHeight, tween(380), label = "alto")
            val corner by animateDpAsState(if (full) 0.dp else 22.dp, tween(380), label = "esquinas")
            AnimatedVisibility(
                visible,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = slideInVertically(tween(320)) { it },
                exit = slideOutVertically(tween(260)) { it },
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(height)
                        .clip(RoundedCornerShape(topStart = corner, topEnd = corner))
                        .background(SheetColor)
                        // Que los toques dentro no lleguen al fondo (que cierra la ficha).
                        .clickable(remember { MutableInteractionSource() }, indication = null) {},
                ) {
                    val progress = move?.let { rememberMoveProgress(it) } ?: 0f
                    Crossfade(full, label = "vista") { isFull ->
                        if (isFull) {
                            FullView(info, move, progress, onEditMuscles, sessions, onOpenHistory, onCollapse = { full = false })
                        } else {
                            CompactView(info, move, progress, onEditMuscles, onExpand = { full = true })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoundButton(icon: ImageVector, label: String, filled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (filled) CardColor else Color.Transparent)
            .clickable(onClickLabel = label, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = label, tint = Gym.Text, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun TitleBlock(info: ExerciseInfo, big: Boolean, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            info.name,
            style = if (big) GymText.Title else GymText.ItemTitle,
            maxLines = if (big) 2 else 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(info.gear, color = Gym.Muted, fontSize = 14.sp, lineHeight = 18.sp)
    }
}

@Composable
private fun Card(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(CardColor),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun Bodies(muscles: MuscleSelection, bodyWidth: Dp, captions: Boolean, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = if (captions) Arrangement.SpaceAround else Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)) {
        listOf(false to "Delante", true to "Detrás").forEach { (back, caption) ->
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                MuscleBody(muscles, back, Modifier.width(bodyWidth))
                if (captions) Text(caption, color = Gym.Faint, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun Dot(secondary: Boolean) {
    Box(
        Modifier
            .size(10.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(if (secondary) RedDot.copy(alpha = 0.5f) else RedDot),
    )
}

@Composable
private fun EditMusclesButton(info: ExerciseInfo, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(onClick = onClick, modifier = modifier) {
        Text(if (info.muscles.isEmpty) "Marcar músculos" else "Editar músculos", color = Gym.Text)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompactView(info: ExerciseInfo, move: Move?, progress: Float, onEditMuscles: (() -> Unit)?, onExpand: () -> Unit) {
    Column(Modifier.fillMaxSize().navigationBarsPadding()) {
        Box(
            Modifier
                .padding(top = 9.dp, bottom = 6.dp)
                .size(36.dp, 4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0xFF3A4862))
                .align(Alignment.CenterHorizontally),
        )
        Row(Modifier.padding(start = 18.dp, end = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            TitleBlock(info, big = false, modifier = Modifier.weight(1f))
            RoundButton(GymIcons.ChevronUp, "Ampliar", filled = true, onClick = onExpand)
        }
        Row(
            Modifier
                .padding(start = 14.dp, end = 14.dp, top = 12.dp)
                .height(150.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Card(if (move != null) Modifier.width(146.dp).fillMaxSize() else Modifier.weight(1f).fillMaxSize()) {
                Bodies(info.muscles, 64.dp, captions = false, modifier = Modifier.padding(6.dp))
            }
            if (move != null) {
                Card(Modifier.weight(1f).fillMaxSize()) {
                    MoveDrawing(move, progress, Modifier.fillMaxSize().padding(6.dp))
                }
            }
        }
        if (info.muscles.isEmpty) {
            if (onEditMuscles != null) {
                EditMusclesButton(info, onEditMuscles, Modifier.padding(start = 14.dp, top = 8.dp))
            }
        } else {
            FlowRow(
                Modifier.padding(start = 18.dp, end = 18.dp, top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                listOf(false to info.muscles.primary, true to info.muscles.secondary).forEach { (secondary, set) ->
                    if (set.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Dot(secondary)
                            Text(muscleLabels(set).joinToString(", "), color = Gym.Muted, fontSize = 14.sp, lineHeight = 18.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text.uppercase(),
        fontFamily = Condensed,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        letterSpacing = 1.2.sp,
        color = Gym.Muted,
        modifier = Modifier.padding(start = 4.dp, top = 6.dp),
    )
}

@Composable
private fun FullView(
    info: ExerciseInfo,
    move: Move?,
    progress: Float,
    onEditMuscles: (() -> Unit)?,
    sessions: List<Session>,
    onOpenHistory: (() -> Unit)?,
    onCollapse: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding(),
    ) {
        Row(Modifier.padding(start = 6.dp, end = 18.dp, top = 12.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            RoundButton(GymIcons.ChevronDown, "Reducir", filled = false, onClick = onCollapse)
            Spacer(Modifier.width(6.dp))
            TitleBlock(info, big = true, modifier = Modifier.weight(1f))
        }
        Column(Modifier.padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionLabel("Músculos")
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(10.dp)) {
                    Bodies(info.muscles, 122.dp, captions = true, modifier = Modifier.fillMaxWidth())
                    Column(Modifier.padding(start = 6.dp, end = 6.dp, top = 10.dp, bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val p = info.muscles.primary
                        val s = info.muscles.secondary
                        if (p.isNotEmpty()) LegendRow(false, if (muscleLabels(p).size > 1) "Principales" else "Principal", p)
                        if (s.isNotEmpty()) LegendRow(true, if (muscleLabels(s).size > 1) "Secundarios" else "Secundario", s)
                        if (onEditMuscles != null) EditMusclesButton(info, onEditMuscles)
                    }
                }
            }
            if (move != null) {
                SectionLabel("Movimiento")
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        MoveDrawing(
                            move, progress,
                            Modifier
                                .fillMaxWidth()
                                .widthIn(max = 420.dp)
                                .aspectRatio(move.bounds.width / move.bounds.height),
                        )
                        if (!move.isStatic) {
                            Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Phase("Inicio", progress < 0.08f)
                                Phase("Final", progress > 0.92f)
                            }
                        }
                    }
                }
            }
            if (sessions.isNotEmpty()) ExerciseStatsGrid(sessions, onOpenHistory, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun LegendRow(secondary: Boolean, title: String, muscles: Set<com.example.gymtracker.data.Muscle>) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Dot(secondary)
        Text(title, color = Gym.Muted, fontSize = 14.sp, modifier = Modifier.width(92.dp))
        Text(muscleLabels(muscles).joinToString(", "), fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp)
    }
}

@Composable
private fun Phase(text: String, on: Boolean) {
    Text(
        text,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = if (on) Gym.Text else Gym.Faint,
        modifier = Modifier
            .border(1.dp, if (on) Gym.Text else Gym.Line, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 5.dp),
    )
}
