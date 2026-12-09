// FocusTimer.kt - shared focus-timer state, so the UI and the foreground service stay in sync.

package dev.local.focuslauncher.service

import kotlinx.coroutines.flow.MutableStateFlow

object FocusTimer {
    /** Seconds left; null = no timer set. */
    val remainingSec = MutableStateFlow<Int?>(null)
    val isRunning = MutableStateFlow(false)
    val isPaused = MutableStateFlow(false)

    fun reset() {
        remainingSec.value = null
        isRunning.value = false
        isPaused.value = false
    }
}
