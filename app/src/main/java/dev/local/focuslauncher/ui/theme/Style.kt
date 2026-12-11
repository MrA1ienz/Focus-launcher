// Style.kt - the style registry: named looks and the tokens each one controls.
// Adding a style = one enum entry + one tokens entry here; screens read tokens,
// never a style name. "Classic" is today's look and the default (was called "Old").

package dev.local.focuslauncher.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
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
    MINIMAL("Minimal"),
    MONO("Mono"),
    SUPREME("Supreme"),
}

/**
 * The values one style controls. Everything a look may change lives here so a
 * new style never needs edits scattered across screens.
 */
data class StyleTokens(
    val font: FontFamily,
    // Text styles
    val clock: TextStyle,
    val timer: TextStyle,
    val title: TextStyle,
    /** App names in a text list (search results, dock names). */
    val listText: TextStyle,
    // Spacing scale (docs/UI.md: 8dp grid; side padding 24dp)
    val spaceXs: Dp, val spaceSm: Dp, val spaceMd: Dp,
    val spaceLg: Dp, val spaceXl: Dp, val spaceXxl: Dp,
    // Corners
    val dockCorner: Dp, val cardCorner: Dp, val buttonCorner: Dp, val popupCorner: Dp,
    // Hairline border weight
    val borderWidth: Dp,
    // true = panels are filled with the panel colour; false = open, lines only
    val panelFilled: Boolean,
    // AMOLED hairline colour used by this style (null = the theme's own hairline)
    val lineColor: Color?,
    // How lists present: TILES = icon grid, TEXT = plain lines
    val listMode: ListMode,
    // How the dock presents
    val iconMode: IconMode,
    // Buttons: filled block vs plain text
    val buttonStyle: ButtonStyle,
    // How panels separate
    val dividerStyle: DividerStyle,
    // true = the single main button is a full-width pill
    val pillButtons: Boolean,
    // true = the timer shows a ring; false = a thin progress line
    val timerRing: Boolean,
    // true = control labels are written like `[ save ]`
    val bracketed: Boolean,
    // Motion
    val motionEnabled: Boolean,
    val durationMs: Int,
    val easing: CubicBezierEasing,
    // true = the refined variant of the current look (Polished): same colours, tidy details
    val refined: Boolean,
)

enum class ListMode { TILES, TEXT }
enum class IconMode { GREYSCALE, TEXT }
enum class ButtonStyle { FILLED, PLAIN }
enum class DividerStyle { BORDER, LINE, NONE }

private val Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

private fun inter(weight: FontWeight, size: Int, extra: TextStyle = TextStyle()) =
    TextStyle(fontFamily = Inter, fontWeight = weight, fontSize = size.sp).merge(extra)

/** Style -> tokens. One entry per style; nothing else changes when a style is added. */
object Styles {
    private val tokens = mapOf(
        // Classic = exactly today's look (docs/UI.md), pixel for pixel.
        Style.CLASSIC to StyleTokens(
            font = Inter,
            clock = inter(FontWeight.Light, 96, TextStyle(letterSpacing = (-2).sp)),
            timer = inter(FontWeight.Light, 64, TextStyle(letterSpacing = (-1.5).sp)),
            title = AppType.screenTitle, listText = AppType.body,
            spaceXs = 4.dp, spaceSm = 8.dp, spaceMd = 12.dp, spaceLg = 16.dp, spaceXl = 24.dp, spaceXxl = 32.dp,
            dockCorner = 24.dp, cardCorner = 16.dp, buttonCorner = 14.dp, popupCorner = 24.dp,
            borderWidth = 1.dp, panelFilled = true, lineColor = null,
            listMode = ListMode.TILES, iconMode = IconMode.GREYSCALE,
            buttonStyle = ButtonStyle.FILLED, dividerStyle = DividerStyle.BORDER,
            pillButtons = false, timerRing = true, bracketed = false,
            motionEnabled = true, durationMs = 200, easing = Easing,
            refined = false,
        ),
        // Polished = the Classic look done carefully: same colours, font and layout.
        // One radius for cards and buttons (16dp), the 24dp side margin inside cards, 48dp targets.
        Style.POLISHED to StyleTokens(
            font = Inter,
            clock = inter(FontWeight.Light, 96, TextStyle(letterSpacing = (-2).sp)),
            timer = inter(FontWeight.Light, 64, TextStyle(letterSpacing = (-1.5).sp)),
            title = AppType.screenTitle, listText = AppType.body,
            spaceXs = 4.dp, spaceSm = 8.dp, spaceMd = 12.dp, spaceLg = 16.dp, spaceXl = 24.dp, spaceXxl = 32.dp,
            dockCorner = 24.dp, cardCorner = 16.dp, buttonCorner = 16.dp, popupCorner = 24.dp,
            borderWidth = 1.dp, panelFilled = true, lineColor = null,
            listMode = ListMode.TILES, iconMode = IconMode.GREYSCALE,
            buttonStyle = ButtonStyle.FILLED, dividerStyle = DividerStyle.BORDER,
            pillButtons = false, timerRing = true, bracketed = false,
            motionEnabled = true, durationMs = 200, easing = Easing,
            refined = true,
        ),
        // Minimal = reference/design/minimal: typographic only. No cards, no fills, no borders;
        // 1dp dividers at 12% white, 28sp Light titles, 22sp app names, one pill main button.
        Style.MINIMAL to StyleTokens(
            font = Inter,
            clock = inter(FontWeight.Light, 96, TextStyle(letterSpacing = (-2).sp, lineHeight = 100.sp)),
            timer = inter(FontWeight.Light, 96, TextStyle(letterSpacing = (-2).sp, lineHeight = 100.sp)),
            title = inter(FontWeight.Light, 28, TextStyle(lineHeight = 34.sp, letterSpacing = (-0.25).sp)),
            listText = inter(FontWeight.W400, 22, TextStyle(lineHeight = 28.sp)),
            spaceXs = 4.dp, spaceSm = 8.dp, spaceMd = 12.dp, spaceLg = 16.dp, spaceXl = 24.dp, spaceXxl = 32.dp,
            dockCorner = 0.dp, cardCorner = 0.dp, buttonCorner = 0.dp, popupCorner = 0.dp,
            borderWidth = 0.dp, panelFilled = false, lineColor = Color(0xFF1F1F1F),
            listMode = ListMode.TEXT, iconMode = IconMode.TEXT,
            buttonStyle = ButtonStyle.FILLED, dividerStyle = DividerStyle.LINE,
            pillButtons = true, timerRing = false, bracketed = false,
            motionEnabled = true, durationMs = 200, easing = Easing,
            refined = true,
        ),
        // Mono = reference/design/mono: terminal look. Square corners, 1dp lines at 20% white,
        // monospace text, `[ bracketed ]` controls, `>` marker on the focused item.
        // JetBrains Mono is not bundled and no new files/libraries were allowed, so the
        // platform monospace font stands in for it.
        Style.MONO to StyleTokens(
            font = FontFamily.Monospace,
            clock = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Light, fontSize = 88.sp, lineHeight = 94.sp, letterSpacing = (-2).sp),
            timer = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Light, fontSize = 88.sp, lineHeight = 94.sp, letterSpacing = (-2).sp),
            title = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.W400, fontSize = 22.sp, lineHeight = 28.sp),
            listText = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.W400, fontSize = 16.sp, lineHeight = 24.sp),
            spaceXs = 4.dp, spaceSm = 8.dp, spaceMd = 12.dp, spaceLg = 16.dp, spaceXl = 24.dp, spaceXxl = 32.dp,
            dockCorner = 0.dp, cardCorner = 0.dp, buttonCorner = 0.dp, popupCorner = 0.dp,
            borderWidth = 1.dp, panelFilled = false, lineColor = Color(0xFF333333),
            listMode = ListMode.TEXT, iconMode = IconMode.TEXT,
            buttonStyle = ButtonStyle.FILLED, dividerStyle = DividerStyle.LINE,
            pillButtons = false, timerRing = false, bracketed = true,
            motionEnabled = true, durationMs = 200, easing = Easing,
            refined = true,
        ),
        // Supreme = weight contrast: hairline-thin (Thin 100) giant numerals against Medium 500
        // titles and names. Open layout like Minimal, square filled buttons, one grey rule.
        // See docs/UI.md "Style: Supreme".
        Style.SUPREME to StyleTokens(
            font = Inter,
            clock = inter(FontWeight.Thin, 96, TextStyle(letterSpacing = (-2).sp, lineHeight = 100.sp)),
            timer = inter(FontWeight.Thin, 96, TextStyle(letterSpacing = (-2).sp, lineHeight = 100.sp)),
            title = inter(FontWeight.Medium, 28, TextStyle(lineHeight = 34.sp, letterSpacing = (-0.25).sp)),
            listText = inter(FontWeight.Medium, 20, TextStyle(lineHeight = 26.sp)),
            spaceXs = 4.dp, spaceSm = 8.dp, spaceMd = 12.dp, spaceLg = 16.dp, spaceXl = 24.dp, spaceXxl = 32.dp,
            dockCorner = 0.dp, cardCorner = 0.dp, buttonCorner = 0.dp, popupCorner = 0.dp,
            borderWidth = 0.dp, panelFilled = false, lineColor = Color(0xFF2E2E2E),
            listMode = ListMode.TEXT, iconMode = IconMode.TEXT,
            buttonStyle = ButtonStyle.FILLED, dividerStyle = DividerStyle.LINE,
            pillButtons = false, timerRing = false, bracketed = false,
            motionEnabled = true, durationMs = 200, easing = Easing,
            refined = true,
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

/** Button text: `[ save ]` in Mono, the plain label otherwise. */
@Composable
fun buttonLabel(text: String): String = if (LocalStyle.current.bracketed) "[ " + text.lowercase() + " ]" else text

/** This text style in the active style's font (Inter in Classic/Polished/Minimal, monospace in Mono). */
@Composable
fun TextStyle.styledFont(): TextStyle = copy(fontFamily = LocalStyle.current.font)
