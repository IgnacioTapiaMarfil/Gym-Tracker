package com.example.gymtracker.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gymtracker.ui.theme.Gym

private val Rounded8 = RoundedCornerShape(8.dp)

/** Casilla cuadrada del diseño para marcar series hechas. Zona táctil de 44 dp. */
@Composable
fun CheckSquare(checked: Boolean, onToggle: () -> Unit, label: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(44.dp)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = { onToggle() })
            .semantics { contentDescription = label },
        contentAlignment = Alignment.CenterStart,
    ) {
        val shape = RoundedCornerShape(6.dp)
        Box(
            Modifier
                .size(26.dp)
                .clip(shape)
                .background(if (checked) Gym.Text else Color.Transparent)
                .border(2.dp, if (checked) Gym.Text else Gym.Faint, shape),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) Icon(GymIcons.Check, contentDescription = null, tint = Gym.Background, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun IconBtn(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Gym.Text,
    boxSize: Dp = 44.dp,
    iconSize: Dp = 24.dp,
) {
    Box(
        modifier
            .size(boxSize)
            .clip(Rounded8)
            .clickable(onClickLabel = label, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(iconSize))
    }
}

/** Botón blanco principal ("Abrir día", "Guardar"). */
@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, height: Dp = 52.dp, enabled: Boolean = true) {
    Box(
        modifier
            .height(height)
            .clip(Rounded8)
            .background(if (enabled) Gym.Text else Gym.Line)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = if (enabled) Gym.Background else Gym.Muted, fontSize = 17.sp, fontWeight = FontWeight.Bold)
    }
}

/** Botón pequeño sobre fondo de tarjeta ("Usar", "Plantilla"). */
@Composable
fun SurfaceButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null, trailingIcon: ImageVector? = null) {
    Row(
        modifier
            .height(44.dp)
            .clip(Rounded8)
            .background(Gym.Surface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (icon != null) Icon(icon, contentDescription = null, tint = Gym.Text, modifier = Modifier.size(20.dp))
        Text(text, fontWeight = FontWeight.SemiBold)
        if (trailingIcon != null) Icon(trailingIcon, contentDescription = null, tint = Gym.Muted, modifier = Modifier.size(18.dp))
    }
}

/** Barrita vertical de color que identifica un día tipo. */
@Composable
fun ColorBar(color: Long, modifier: Modifier = Modifier, width: Dp = 10.dp, height: Dp = 44.dp) {
    Box(
        modifier
            .size(width, height)
            .clip(RoundedCornerShape(3.dp))
            .background(Color(color)),
    )
}

/** Pestañas de la barra inferior, en el orden en que se muestran. El calendario es la de inicio. */
enum class Tab(val label: String, val icon: ImageVector) {
    CALENDAR("Calendario", GymIcons.Calendar),
    TODAY("Hoy", GymIcons.Today),
    TEMPLATES("Rutinas", GymIcons.Templates),
    EXERCISES("Ejercicios", GymIcons.Dumbbell),
    PROGRESS("Progreso", GymIcons.Progress),
}

@Composable
fun GymBottomBar(current: Tab, onSelect: (Tab) -> Unit) {
    Column(Modifier.background(Gym.Background)) {
        HorizontalDivider(color = Gym.Line)
        Row(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 12.dp),
        ) {
            Tab.entries.forEach { tab ->
                val selected = tab == current
                val color = if (selected) Gym.Text else Gym.Muted
                Column(
                    Modifier
                        .weight(1f)
                        .clip(Rounded8)
                        .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(tab) })
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(tab.icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
                    Text(
                        tab.label,
                        color = color,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}
