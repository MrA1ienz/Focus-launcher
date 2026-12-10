// AnimatedPopup.kt - wraps a pop-up: dim + panel fade in, and the panel also rises a tiny bit (sinks on dismiss).
// Uses the shared motion tokens only. While it is leaving it swallows touches, so a double tap
// cannot fire a button twice. With "Remove animations" on it appears and disappears instantly.

package dev.local.focuslauncher.ui.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import dev.local.focuslauncher.ui.theme.LocalReduceMotion
import dev.local.focuslauncher.ui.theme.Motion

/** [content] receives `rise`: put it on the pop-up PANEL (not the dim) so only the panel moves. */
@Composable
fun AnimatedPopup(visible: Boolean, content: @Composable (rise: Modifier) -> Unit) {
    val reduce = LocalReduceMotion.current
    val risePx = with(LocalDensity.current) { Motion.Rise.roundToPx() }
    val fade = tween<Float>(Motion.DurationMs, easing = Motion.Easing)
    val slide = tween<IntOffset>(Motion.DurationMs, easing = Motion.Easing)
    AnimatedVisibility(
        visible = visible,
        enter = if (reduce) EnterTransition.None else fadeIn(fade),
        exit = if (reduce) ExitTransition.None else fadeOut(fade),
    ) {
        Box(Modifier.fillMaxSize()) {
            content(
                if (reduce) Modifier else Modifier.animateEnterExit(
                    enter = slideInVertically(slide) { risePx },
                    exit = slideOutVertically(slide) { risePx },
                    label = "popupRise",
                ),
            )
            if (transition.targetState != EnterExitState.Visible) {
                // leaving: eat every touch so nothing underneath or inside fires twice
                Box(
                    Modifier.fillMaxSize().pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) awaitPointerEvent().changes.forEach { it.consume() }
                        }
                    },
                )
            }
        }
    }
}
