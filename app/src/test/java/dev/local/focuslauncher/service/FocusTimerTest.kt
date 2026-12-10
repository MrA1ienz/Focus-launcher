// FocusTimerTest.kt - Change 4: JVM unit tests for the shared timer state after Stop
// (running, paused, finished with the alert playing) and for the Tab 3 mode choice.

package dev.local.focuslauncher.service

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class FocusTimerTest {

    @Before fun clean() { FocusTimer.stop() }

    private fun startRunning(seconds: Int, paused: Boolean = false) {
        FocusTimer.totalSec.value = seconds
        FocusTimer.remainingSec.value = seconds
        FocusTimer.isRunning.value = true
        FocusTimer.isPaused.value = paused
    }

    private fun assertIdle() {
        assertNull(FocusTimer.remainingSec.value)
        assertEquals(0, FocusTimer.totalSec.value)
        assertFalse(FocusTimer.isRunning.value)
        assertFalse(FocusTimer.isPaused.value)
        assertFalse(FocusTimer.isAlerting.value)
        assertEquals(TimerMode.IDLE, FocusTimer.mode())
    }

    @Test fun stopWhileRunning_returnsToIdle() {
        startRunning(1800)
        assertEquals(TimerMode.RUNNING, FocusTimer.mode())
        FocusTimer.stop()
        assertIdle()
    }

    @Test fun stopWhilePaused_returnsToIdle() {
        startRunning(1800, paused = true)
        FocusTimer.remainingSec.value = 1234
        assertEquals(TimerMode.RUNNING, FocusTimer.mode())   // paused still shows Pause/Resume + Stop
        FocusTimer.stop()
        assertIdle()
    }

    @Test fun stopAfterFinishWhileAlertPlays_returnsToIdle() {
        startRunning(60)
        FocusTimer.reset()                       // what the service does when the countdown ends ...
        FocusTimer.isAlerting.value = true       // ... then the alert sound starts
        assertEquals(TimerMode.ALERTING, FocusTimer.mode())   // Stop is still on screen
        FocusTimer.stop()
        assertIdle()
    }

    @Test fun resetAloneKeepsTheAlertFlag() {
        FocusTimer.isAlerting.value = true
        FocusTimer.reset()
        assertEquals(TimerMode.ALERTING, FocusTimer.mode())
    }

    @Test fun stopTwice_isHarmless() {
        startRunning(300)
        FocusTimer.stop()
        FocusTimer.stop()
        assertIdle()
    }

    @Test fun newTimerCanStartRightAfterStop() {
        startRunning(1800)
        FocusTimer.stop()
        startRunning(2700)
        assertEquals(TimerMode.RUNNING, FocusTimer.mode())
        assertEquals(2700, FocusTimer.remainingSec.value)
        assertEquals(2700, FocusTimer.totalSec.value)
    }

    @Test fun modeTable() {
        assertEquals(TimerMode.IDLE, timerModeOf(running = false, alerting = false))
        assertEquals(TimerMode.RUNNING, timerModeOf(running = true, alerting = false))
        assertEquals(TimerMode.ALERTING, timerModeOf(running = false, alerting = true))
        // a new timer started over a playing alert: the running timer wins
        assertEquals(TimerMode.RUNNING, timerModeOf(running = true, alerting = true))
    }
}
