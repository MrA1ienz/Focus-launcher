// FocusTimer.kt - shared focus-timer state, so the UI and the foreground service stay in sync.

package dev.local.focuslauncher.service

import kotlinx.coroutines.flow.MutableStateFlow

object FocusTimer {
    /** Seconds left; null = no timer set. */
    val remainingSec = MutableStateFlow<Int?>(null)
    /** Length of the running timer in seconds (for the ring); 0 = none. */
    val totalSec = MutableStateFlow(0)
    val isRunning = MutableStateFlow(false)
    val isPaused = MutableStateFlow(false)

    fun reset() {
        remainingSec.value = null
        totalSec.value = 0
        isRunning.value = false
        isPaused.value = false
    }
}
