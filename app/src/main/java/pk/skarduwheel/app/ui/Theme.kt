package pk.skarduwheel.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Warm sand and burnt orange, picked up from the mountains and the original mockup.
val Sand = Color(0xFFF4DFA0)
val SandLight = Color(0xFFFBF1D6)
val Ink = Color(0xFF1F2A30)
val Muted = Color(0xFF66737A)
val Line = Color(0xFFDDD5C4)
val Orange = Color(0xFFC75B12)
val OrangeSoft = Color(0xFFFFE3C7)
private val Paper = Color(0xFFFAF7F2)

private val colors = lightColorScheme(
    primary = Orange,
    onPrimary = Color.White,
    primaryContainer = OrangeSoft,
    onPrimaryContainer = Color(0xFF5A2600),
    secondary = Color(0xFF2F4858),
    onSecondary = Color.White,
    background = Paper,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = SandLight,
    onSurfaceVariant = Muted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Paper,
    surfaceContainer = SandLight,
    surfaceContainerHigh = SandLight,
    surfaceContainerHighest = Sand,
    outline = Line,
    outlineVariant = Line,
    error = Color(0xFFB3261E),
)

@Composable
fun SkarduTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, content = content)
}
