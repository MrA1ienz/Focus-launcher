// FocusTimer.kt - shared focus-timer state, so the UI and the foreground service stay in sync.
// Pure Kotlin (no Android APIs), so JVM unit tests can check the state after Stop.

package dev.local.focuslauncher.service

import kotlinx.coroutines.flow.MutableStateFlow

/** What Tab 3 shows: presets + Start / Pause-Resume + Stop / only Stop while the end alert plays. */
enum class TimerMode { IDLE, RUNNING, ALERTING }

/** A running (or paused) timer wins; otherwise an alert that is still playing; otherwise idle. */
fun timerModeOf(running: Boolean, alerting: Boolean): TimerMode = when {
    running -> TimerMode.RUNNING
    alerting -> TimerMode.ALERTING
    else -> TimerMode.IDLE
}

object FocusTimer {
    /** Seconds left; null = no timer set. */
    val remainingSec = MutableStateFlow<Int?>(null)
    /** Length of the running timer in seconds (for the ring); 0 = none. */
    val totalSec = MutableStateFlow(0)
    val isRunning = MutableStateFlow(false)
    val isPaused = MutableStateFlow(false)
    /** True while the end-of-timer alarm sound plays (the countdown itself is already finished). */
    val isAlerting = MutableStateFlow(false)

    /** Clears the countdown (used when a timer finishes: the alert state is set separately). */
    fun reset() {
        remainingSec.value = null
        totalSec.value = 0
        isRunning.value = false
        isPaused.value = false
    }

    /** Stop button: ends the countdown (running or paused) AND the end alert, back to idle. */
    fun stop() {
        reset()
        isAlerting.value = false
    }

    fun mode(): TimerMode = timerModeOf(isRunning.value, isAlerting.value)
}
