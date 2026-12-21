package com.example.gymtracker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

/** La app siempre es oscura, como en el diseño (sin colores dinámicos del sistema). */
private val GymColors = darkColorScheme(
    primary = Gym.Text,
    onPrimary = Gym.Background,
    secondary = Gym.Accent,
    onSecondary = Gym.Background,
    background = Gym.Background,
    onBackground = Gym.Text,
    surface = Gym.Background,
    onSurface = Gym.Text,
    surfaceVariant = Gym.Surface,
    onSurfaceVariant = Gym.Muted,
    surfaceContainerLowest = Gym.Background,
    surfaceContainerLow = Gym.Surface,
    surfaceContainer = Gym.Surface,
    surfaceContainerHigh = Gym.Surface,
    surfaceContainerHighest = Gym.Line,
    secondaryContainer = Gym.Line,
    onSecondaryContainer = Gym.Text,
    outline = Gym.Faint,
    outlineVariant = Gym.Line,
    error = Gym.Danger,
)

@Composable
fun GymTrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = GymColors, typography = Typography, content = content)
}
