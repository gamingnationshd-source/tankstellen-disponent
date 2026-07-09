package de.jozo.tankdisponent.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFF59E0B),
    onPrimary = Color(0xFF1A1205),
    secondary = Color(0xFFE8B84B),
    onSecondary = Color(0xFF1A1205),
    background = Color(0xFF0E1013),
    onBackground = Color(0xFFE7E2D8),
    surface = Color(0xFF171A1F),
    onSurface = Color(0xFFE7E2D8),
    surfaceVariant = Color(0xFF22262D),
    onSurfaceVariant = Color(0xFFB9B2A4),
    error = Color(0xFFEF4444),
    onError = Color(0xFFFFFFFF),
    outline = Color(0xFF3A404A)
)

@Composable
fun TankTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkScheme,
        content = content
    )
}
