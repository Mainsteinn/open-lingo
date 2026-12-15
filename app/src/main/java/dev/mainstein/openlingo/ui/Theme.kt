package dev.mainstein.openlingo.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import dev.mainstein.openlingo.R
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

// Palette A "Indigo & Tangerine" in the bento style: soft lavender ground in light mode,
// near-black ground with raised tiles in dark mode.
private val Light = lightColorScheme(
    primary = Brand, onPrimary = Color.White,
    primaryContainer = Color(0xFFE3E6FF), onPrimaryContainer = Color(0xFF101A6B),
    secondary = Accent, onSecondary = Color(0xFF2B1300),
    secondaryContainer = Color(0xFFE3E6FF), onSecondaryContainer = Color(0xFF101A6B),
    tertiary = Good,
    background = Color(0xFFF6F5FF), onBackground = Color(0xFF1B1B2F),
    surface = Color.White, onSurface = Color(0xFF1B1B2F),
    surfaceVariant = Color(0xFFECEBFA), onSurfaceVariant = Color(0xFF5A5B73),
    surfaceContainer = Color(0xFFEFEEFB), surfaceContainerHigh = Color(0xFFE6E5F6),
    inverseSurface = Color(0xFF1B1B2F), inverseOnSurface = Color(0xFFF6F5FF),
    outline = Color(0xFFCBCAE0), outlineVariant = Color(0xFFE2E1F2),
    error = Bad
)

private val Dark = darkColorScheme(
    primary = Color(0xFF8FA2FF), onPrimary = Color(0xFF12131C),
    primaryContainer = Color(0xFF2A3166), onPrimaryContainer = Color(0xFFE3E6FF),
    secondary = Color(0xFFFFB37A), onSecondary = Color(0xFF12131C),
    secondaryContainer = Color(0xFF2A3166), onSecondaryContainer = Color(0xFFE3E6FF),
    tertiary = Color(0xFF5BD6A0),
    background = Color(0xFF12131C), onBackground = Color(0xFFEDEEF4),
    surface = Color(0xFF1E2030), onSurface = Color(0xFFEDEEF4),
    surfaceVariant = Color(0xFF2A2D40), onSurfaceVariant = Color(0xFFA3A6BC),
    surfaceContainer = Color(0xFF1A1C29), surfaceContainerHigh = Color(0xFF262838),
    inverseSurface = Color(0xFFEDEEF4), inverseOnSurface = Color(0xFF12131C),
    outline = Color(0xFF3B3E55), outlineVariant = Color(0xFF2C2F42),
    error = Color(0xFFFF7A7E)
)

/** Space Grotesk (OFL) for headings, system sans for body text. */
val Display = FontFamily(Font(R.font.space_grotesk_bold, FontWeight.Bold))

private val Type = Typography().let { t ->
    val h = { st: TextStyle -> st.copy(fontFamily = Display, fontWeight = FontWeight.Bold) }
    t.copy(
        displaySmall = h(t.displaySmall),
        headlineLarge = h(t.headlineLarge),
        headlineMedium = h(t.headlineMedium),
        headlineSmall = h(t.headlineSmall),
        titleLarge = h(t.titleLarge),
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
