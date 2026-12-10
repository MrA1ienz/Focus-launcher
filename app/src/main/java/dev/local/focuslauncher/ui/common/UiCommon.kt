// UiCommon.kt - shared small composables: greyscale app icon, panel container, dock app button.

package dev.local.focuslauncher.ui.common

import android.graphics.drawable.Drawable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import dev.local.focuslauncher.ui.theme.AppType
import dev.local.focuslauncher.ui.theme.LauncherColors
import dev.local.focuslauncher.ui.theme.LocalReduceMotion
import dev.local.focuslauncher.ui.theme.Motion
import dev.local.focuslauncher.ui.theme.motionSpec

private val greyMatrix = ColorMatrix().apply { setToSaturation(0f) }

/** App icon rendered greyscale (docs/UI.md: desaturated real icons). */
@Composable
fun GreyscaleIcon(drawable: Drawable, size: Dp, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val px = remember(size) {
        (size.value * context.resources.displayMetrics.density).toInt().coerceAtLeast(48)
    }
    val bitmap = remember(drawable) {
        drawable.toBitmap(width = px, height = px).asImageBitmap()
    }
    Image(
        bitmap = bitmap,
        contentDescription = null,
        modifier = modifier.size(size),
        colorFilter = ColorFilter.colorMatrix(greyMatrix),
        contentScale = ContentScale.Fit,
    )
}

/** Thin-outline UI icon, 24dp, tinted. */
@Composable
fun ThinIcon(icon: ImageVector, tint: Color, size: Dp = 24.dp, modifier: Modifier = Modifier) {
    Icon(icon, contentDescription = null, tint = tint, modifier = modifier.size(size))
}

/** Monochrome panel: panel fill + 1dp hairline border (AMOLED separation rule). */
fun Modifier.panel(colors: LauncherColors, corner: Dp): Modifier = this
    .border(1.dp, colors.hairline, RoundedCornerShape(corner))

/** Placeholder box (widget area / screen time before Phase 6). */
@Composable
fun PlaceholderBox(label: String, colors: LauncherColors, modifier: Modifier = Modifier) {
    Box(modifier) {
        Text(label, style = AppType.sectionLabel, color = colors.textFaint)
    }
}
/**
 * THE press effect for the whole app (docs/UI.md section 6): a tap target shrinks to 97% while the
 * finger is down and springs back on release. No ripple anywhere. Put it FIRST in the modifier chain
 * so the background and border scale together with the content. With "Remove animations" on, the
 * element only dims for a moment instead (no motion).
 */
fun Modifier.pressable(enabled: Boolean = true, onClick: () -> Unit): Modifier = composed {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val reduce = LocalReduceMotion.current
    val down = pressed && enabled
    val scale by animateFloatAsState(if (down && !reduce) Motion.PressScale else 1f, motionSpec(), label = "pressScale")
    val dim = if (down && reduce) 0.7f else 1f
    graphicsLayer { scaleX = scale; scaleY = scale; alpha = dim }
        .clickable(interactionSource = source, indication = null, enabled = enabled, onClick = onClick)
}
/** A tap with no visual feedback at all (dim backdrops that dismiss a pop-up). */
fun Modifier.plainClickable(onClick: () -> Unit): Modifier = composed {
    clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
}
