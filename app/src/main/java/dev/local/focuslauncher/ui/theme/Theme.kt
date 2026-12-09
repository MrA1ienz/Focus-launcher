// Theme.kt - AMOLED / Dark / Light monochrome themes, exactly per docs/UI.md.
// Own colour roles are exposed through CompositionLocal because Material's
// ColorScheme does not have panel/hairline roles.

package dev.local.focuslauncher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.local.focuslauncher.R

// Inter font, bundled in res/font (works offline)
val Inter = FontFamily(
    Font(R.font.inter_thin, FontWeight.Thin),
    Font(R.font.inter_light, FontWeight.Light),
    Font(R.font.inter_regular, FontWeight.W400),
    Font(R.font.inter_medium, FontWeight.Medium),
)

// Type styles per docs/UI.md section 3
object AppType {
    val clock = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Light, fontSize = 96.sp, letterSpacing = (-2).sp)
    val date = TextStyle(fontFamily = Inter, fontWeight = FontWeight.W400, fontSize = 15.sp)
    val timer = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Light, fontSize = 64.sp, letterSpacing = (-1.5).sp)
    val thinTotal = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Thin, fontSize = 18.sp)
    val screenTitle = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 22.sp)
    val body = TextStyle(fontFamily = Inter, fontWeight = FontWeight.W400, fontSize = 16.sp, lineHeight = 24.sp)
    val tileLabel = TextStyle(fontFamily = Inter, fontWeight = FontWeight.W400, fontSize = 13.sp)
    val sectionLabel = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Medium, fontSize = 12.sp, letterSpacing = 0.5.sp)
    val blockMessage = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Light, fontSize = 28.sp)
}

/** One set of monochrome colours per docs/UI.md section 2. */
data class LauncherColors(
    val background: Color,
    val panel: Color,
    val raised: Color,
    val hairline: Color,
    val textMain: Color,
    val textSecondary: Color,
    val textFaint: Color,
    val buttonFill: Color,
    val buttonText: Color,
) {
    // Corner radii per docs/UI.md section 4 (8dp grid)
    val dockCorner = 24.dp
    val cardCorner = 16.dp
    val buttonCorner = 14.dp
}

val AmoledColors = LauncherColors(
    background = Color(0xFF000000), panel = Color(0xFF121212), raised = Color(0xFF1C1C1C),
    hairline = Color(0xFF262626), textMain = Color(0xFFF5F5F5), textSecondary = Color(0xFF9E9E9E),
    textFaint = Color(0xFF5C5C5C), buttonFill = Color(0xFFF5F5F5), buttonText = Color(0xFF000000),
)

val DarkColors = LauncherColors(
    background = Color(0xFF121212), panel = Color(0xFF1E1E1E), raised = Color(0xFF2A2A2A),
    hairline = Color(0xFF333333), textMain = Color(0xFFEDEDED), textSecondary = Color(0xFFA0A0A0),
    textFaint = Color(0xFF5C5C5C), buttonFill = Color(0xFFEDEDED), buttonText = Color(0xFF121212),
)

val LightColors = LauncherColors(
    background = Color(0xFFFFFFFF), panel = Color(0xFFF2F2F2), raised = Color(0xFFE6E6E6),
    hairline = Color(0xFFDADADA), textMain = Color(0xFF111111), textSecondary = Color(0xFF666666),
    textFaint = Color(0xFFB0B0B0), buttonFill = Color(0xFF111111), buttonText = Color(0xFFFFFFFF),
)

/** 0 = AMOLED (default), 1 = Dark, 2 = Light */
fun themeColors(index: Int): LauncherColors =
    when (index) { 1 -> DarkColors; 2 -> LightColors; else -> AmoledColors }

val LocalLauncherColors = staticCompositionLocalOf { AmoledColors }

private val m3Dark = darkColorScheme(
    background = AmoledColors.background, surface = AmoledColors.background,
    onBackground = AmoledColors.textMain, onSurface = AmoledColors.textMain,
    primary = AmoledColors.buttonFill, onPrimary = AmoledColors.buttonText,
    surfaceVariant = AmoledColors.panel, onSurfaceVariant = AmoledColors.textSecondary,
    outline = AmoledColors.hairline,
)

private val m3Light = lightColorScheme(
    background = LightColors.background, surface = LightColors.background,
    onBackground = LightColors.textMain, onSurface = LightColors.textMain,
    primary = LightColors.buttonFill, onPrimary = LightColors.buttonText,
    surfaceVariant = LightColors.panel, onSurfaceVariant = LightColors.textSecondary,
    outline = LightColors.hairline,
)

@Composable
fun FocusLauncherTheme(themeIndex: Int, content: @Composable () -> Unit) {
    val colors = themeColors(themeIndex)
    CompositionLocalProvider(LocalLauncherColors provides colors) {
        MaterialTheme(
            colorScheme = if (themeIndex == 2) m3Light else m3Dark,
            typography = Typography(), // fonts applied per-text via AppType
            content = content,
        )
    }
}

/** Convenience: current monochrome palette. */
@Composable
fun launcherColors(): LauncherColors = LocalLauncherColors.current
