// Style.kt - the style registry: named looks and the tokens each one controls.
// Adding a style = one enum entry + one tokens entry here; screens read tokens,
// never a style name. "Classic" is today's look and the default (was called "Old").

package dev.local.focuslauncher.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Saved order matches the stored style index. CLASSIC is index 0 = the default. */
enum class Style(val label: String) {
    CLASSIC("Classic"),
    POLISHED("Polished"),
}

/**
 * The values one style controls. Everything a look may change lives here so a
 * new style never needs edits scattered across screens.
 */
data class StyleTokens(
    val font: FontFamily,
    // Clock / timer text styles (per docs/UI.md section 3)
    val clock: TextStyle,
    val timer: TextStyle,
    // Spacing scale (docs/UI.md: 8dp grid; side padding 24dp)
    val spaceXs: Dp, val spaceSm: Dp, val spaceMd: Dp,
    val spaceLg: Dp, val spaceXl: Dp, val spaceXxl: Dp,
    // Corners
    val dockCorner: Dp, val cardCorner: Dp, val buttonCorner: Dp, val popupCorner: Dp,
    // Hairline border weight
    val borderWidth: Dp,
    // true = panels are filled with the panel colour; false = open, hairline-only panels
    val panelFilled: Boolean,
    // How lists present: TILES = icon grid, CARDS = bordered cards, TEXT = plain lines
    val listMode: ListMode,
    // How app icons present
    val iconMode: IconMode,
    // Buttons: filled pill vs plain text
    val buttonStyle: ButtonStyle,
    // How panels separate: BORDER = hairline border, LINE = divider line only, NONE
    val dividerStyle: DividerStyle,
    // Motion
    val motionEnabled: Boolean,
    val durationMs: Int,
    val easing: CubicBezierEasing,
    // true = the refined variant of the current look (Polished): same colours, tidy details
    val refined: Boolean,
)

enum class ListMode { TILES, CARDS, TEXT }
enum class IconMode { GREYSCALE_TILES, PLAIN_TEXT }
enum class ButtonStyle { FILLED, PLAIN }
enum class DividerStyle { BORDER, LINE, NONE }

/** Style -> tokens. One entry per style; nothing else changes when a style is added. */
object Styles {
    private fun tokens(
        font: FontFamily,
        clockWeight: FontWeight, clockSize: Int, clockTracking: Int,
        timerWeight: FontWeight, timerSize: Int,
        dock: Dp, card: Dp, button: Dp, popup: Dp,
        border: Dp, filled: Boolean, listMode: ListMode,
        iconMode: IconMode, buttonStyle: ButtonStyle, divider: DividerStyle,
        motion: Boolean, refined: Boolean = false,
    ) = StyleTokens(
        font = font,
        clock = TextStyle(fontFamily = font, fontWeight = clockWeight, fontSize = clockSize.sp, letterSpacing = clockTracking.sp),
        timer = TextStyle(fontFamily = font, fontWeight = timerWeight, fontSize = timerSize.sp, letterSpacing = (-1.5).sp),
        spaceXs = 4.dp, spaceSm = 8.dp, spaceMd = 12.dp, spaceLg = 16.dp, spaceXl = 24.dp, spaceXxl = 32.dp,
        dockCorner = dock, cardCorner = card, buttonCorner = button, popupCorner = popup,
        borderWidth = border,
        panelFilled = filled,
        listMode = listMode,
        iconMode = iconMode,
        buttonStyle = buttonStyle,
        dividerStyle = divider,
        motionEnabled = motion,
        refined = refined,
        durationMs = if (motion) 200 else 0,
        easing = CubicBezierEasing(0.2f, 0f, 0f, 1f),
    )

    private val tokens = mapOf(
        // Classic = exactly today's look (docs/UI.md), pixel for pixel.
        Style.CLASSIC to tokens(
            font = Inter,
            clockWeight = FontWeight.Light, clockSize = 96, clockTracking = -2,
            timerWeight = FontWeight.Light, timerSize = 64,
            dock = 24.dp, card = 16.dp, button = 14.dp, popup = 24.dp,
            border = 1.dp, filled = true,
            listMode = ListMode.TILES, iconMode = IconMode.GREYSCALE_TILES,
            buttonStyle = ButtonStyle.FILLED, divider = DividerStyle.BORDER,
            motion = true,
        ),
        // Polished = the Classic look done carefully: same colours, font and layout.
        // One radius for cards and buttons (16dp), the 24dp side margin inside cards, 48dp targets.
        Style.POLISHED to tokens(
            font = Inter,
            clockWeight = FontWeight.Light, clockSize = 96, clockTracking = -2,
            timerWeight = FontWeight.Light, timerSize = 64,
            dock = 24.dp, card = 16.dp, button = 16.dp, popup = 24.dp,
            border = 1.dp, filled = true,
            listMode = ListMode.TILES, iconMode = IconMode.GREYSCALE_TILES,
            buttonStyle = ButtonStyle.FILLED, divider = DividerStyle.BORDER,
            motion = true, refined = true,
        ),
    )

    fun of(style: Style): StyleTokens = tokens.getValue(style)
}

/** The style for a saved index (unknown / missing = Classic, so no one is stranded). */
fun styleOf(index: Int): Style = Style.entries.getOrElse(index) { Style.CLASSIC }

/**
 * Value switch for small look differences: [classic] is returned in Classic (so that style
 * stays pixel-identical), [other] in every other style. Pass the exact old literal as [classic].
 */
@Composable
fun <T> pick(classic: T, other: T): T = if (!LocalStyle.current.refined) classic else other
