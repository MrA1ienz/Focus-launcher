// StyleParts.kt - shared look pieces that follow the active style's tokens (ui/theme/Style.kt).
// Classic goes through the exact same calls as before, so it stays pixel-identical.

package dev.local.focuslauncher.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * A panel. Filled styles (Classic, Polished): [fill] + border of [line] in the style's border width.
 * Open styles (Minimal, Mono): no fill; a 1dp [line] border only when [outlined] is true
 * (selected tile, secondary button, text field); [lineColor] is unused there except for outlines.
 */
@Composable
fun Modifier.stylePanel(
    colors: LauncherColors,
    shape: Shape,
    fill: Color,
    line: Color = colors.hairline,
    outlined: Boolean = false,
): Modifier {
    val st = LocalStyle.current
    if (st.panelFilled) {
        return this.background(fill, shape).border(colors.borderWidth, line, shape)
    }
    // Open style: no panel fill (a real fill like the scrim or the main button still shows)
    val base = if (fill != colors.panel) this.background(fill, shape) else this
    return if (outlined || fill != colors.panel) base.border(1.dp, line, shape) else base
}

/** A bottom hairline under a list row / group; nothing in styles that use borders. */
@Composable
fun Modifier.styleRowLine(colors: LauncherColors): Modifier {
    if (LocalStyle.current.dividerStyle != DividerStyle.LINE) return this
    val color = colors.hairline
    return drawBehind {
        val y = size.height
        drawLine(color, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
    }
}

/** Buttons are at least this tall (Classic: no minimum, exactly as before). */
@Composable
fun Modifier.styleButtonHeight(): Modifier {
    val st = LocalStyle.current
    return when {
        !st.refined -> this
        st.pillButtons -> defaultMinSize(minHeight = 56.dp)
        else -> defaultMinSize(minHeight = 48.dp)
    }
}

/** Button corner: the style's button radius, or a full pill when the style uses pill buttons. */
@Composable
fun buttonCorner(colors: LauncherColors): Dp =
    if (LocalStyle.current.pillButtons) 100.dp else colors.buttonCorner
