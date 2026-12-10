// TabTransition.kt - the short slide + fade used when the tab changes (Home / Search / Timer).
// Uses only the shared motion tokens from ui/theme/Theme.kt. Home <-> Search slides vertically
// (the swipe is up), every other change slides sideways. With "Remove animations" on, nothing moves.

package dev.local.focuslauncher.ui.common

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.IntOffset
import dev.local.focuslauncher.ui.theme.Motion

fun tabTransition(from: Int, to: Int, reduceMotion: Boolean): ContentTransform {
    if (reduceMotion) return EnterTransition.None togetherWith ExitTransition.None
    val fade = tween<Float>(Motion.DurationMs, easing = Motion.Easing)
    val slide = tween<IntOffset>(Motion.DurationMs, easing = Motion.Easing)
    val sign = if (to > from) 1 else -1
    val vertical = (from == 0 && to == 1) || (from == 1 && to == 0)
    return if (vertical) {
        (slideInVertically(slide) { sign * it / Motion.SlideFraction } + fadeIn(fade)) togetherWith
            (slideOutVertically(slide) { -sign * it / Motion.SlideFraction } + fadeOut(fade))
    } else {
        (slideInHorizontally(slide) { sign * it / Motion.SlideFraction } + fadeIn(fade)) togetherWith
            (slideOutHorizontally(slide) { -sign * it / Motion.SlideFraction } + fadeOut(fade))
    }
}
