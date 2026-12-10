package dev.mainstein.openlingo.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Brand = Color(0xFF3949D6)
val Accent = Color(0xFFFF8A3D)
val Good = Color(0xFF1FA971)
val Bad = Color(0xFFE5484D)

fun levelColor(level: String): Color = when (level) {
    "A1" -> Color(0xFF1FA971)
    "A2" -> Color(0xFF0EA5A4)
    "B1" -> Color(0xFF3B82F6)
    "B2" -> Color(0xFF7C5CFF)
    "C1" -> Color(0xFFE0457B)
    else -> Color(0xFFF08C2E)
}

private val Light = lightColorScheme(
    primary = Brand, onPrimary = Color.White,
    primaryContainer = Color(0xFFE3E6FF), onPrimaryContainer = Color(0xFF101A6B),
    secondary = Accent, onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3E6FF), onSecondaryContainer = Color(0xFF101A6B),
    tertiary = Good,
    background = Color(0xFFF5F6FB), onBackground = Color(0xFF151827),
    surface = Color.White, onSurface = Color(0xFF151827),
    surfaceVariant = Color(0xFFECEEF6), onSurfaceVariant = Color(0xFF5B6075),
    surfaceContainer = Color(0xFFF0F1F8), surfaceContainerHigh = Color(0xFFE9EBF4),
    outline = Color(0xFFCDD1E0), outlineVariant = Color(0xFFE2E5EF),
    error = Bad
)

private val Dark = darkColorScheme(
    primary = Color(0xFF9AA6FF), onPrimary = Color(0xFF0E1660),
    primaryContainer = Color(0xFF26318F), onPrimaryContainer = Color(0xFFE3E6FF),
    secondary = Color(0xFFFFB287), onSecondary = Color(0xFF4A1C00),
    secondaryContainer = Color(0xFF2A3166), onSecondaryContainer = Color(0xFFE3E6FF),
    tertiary = Color(0xFF5BD6A0),
    background = Color(0xFF0F1118), onBackground = Color(0xFFE6E8F2),
    surface = Color(0xFF181B25), onSurface = Color(0xFFE6E8F2),
    surfaceVariant = Color(0xFF232736), onSurfaceVariant = Color(0xFFA6ABC2),
    surfaceContainer = Color(0xFF1D202C), surfaceContainerHigh = Color(0xFF262A38),
    outline = Color(0xFF3A3F52), outlineVariant = Color(0xFF2C3040),
    error = Color(0xFFFF7A7E)
)

private val Type = Typography().let { t ->
    t.copy(
        headlineLarge = t.headlineLarge.copy(fontWeight = FontWeight.Bold),
        headlineMedium = t.headlineMedium.copy(fontWeight = FontWeight.Bold),
        headlineSmall = t.headlineSmall.copy(fontWeight = FontWeight.Bold),
        titleLarge = t.titleLarge.copy(fontWeight = FontWeight.Bold),
        titleMedium = t.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        labelLarge = t.labelLarge.copy(fontWeight = FontWeight.SemiBold),
        bodyLarge = TextStyle(fontSize = 17.sp, lineHeight = 26.sp)
    )
}

@Composable
fun LingoTheme(mode: Int, content: @Composable () -> Unit) {
    val dark = when (mode) { 1 -> false; 2 -> true; else -> isSystemInDarkTheme() }
    MaterialTheme(colorScheme = if (dark) Dark else Light, typography = Type, content = content)
}
