// EmergencyReset.kt - shared registry of "end everything" hooks used by the debug-only
// DEBUG_UNLOCK escape hatch (AGENTS.md §5). Each feature registers one hook; the receiver
// (in app/src/debug, never in release) runs them all: no block, no cooldown, no alarm.

package dev.local.focuslauncher.blocker

import android.content.Context
import android.util.Log

object EmergencyReset {

    private val hooks = mutableMapOf<String, (Context) -> Unit>()

    /** Register a reset hook once per feature (idempotent). */
    @Synchronized
    fun register(id: String, hook: (Context) -> Unit) {
        hooks[id] = hook
    }

    /** Run every hook: ends all blocks, cooldowns, alarms and timers. */
    fun runAll(context: Context) {
        Log.i("FocusLauncher", "DEBUG_UNLOCK: emergency reset running")
        // Hooks register in each object's init, so a freshly started process (the broadcast
        // itself may have created it) has none yet. Touch every feature object first.
        listOf<Any>(BlockState, BlockScheduler, LimitController)
        val snapshot = synchronized(this) { hooks.toList() }
        for ((id, hook) in snapshot) {
            try {
                hook(context)
            } catch (e: Exception) {
                Log.w("FocusLauncher", "Reset hook $id failed: ${e.message}")
            }
        }
    }
}
