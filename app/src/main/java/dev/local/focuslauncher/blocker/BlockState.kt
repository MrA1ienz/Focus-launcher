// BlockState.kt - shared, process-wide state: is a blocker window active right now?
// Read by the UI (lock tabs/settings) and the AccessibilityService (enforce lockdown).

package dev.local.focuslauncher.blocker

import android.content.Context
import android.content.Intent
import dev.local.focuslauncher.service.FocusTimer
import dev.local.focuslauncher.service.FocusTimerService
import kotlinx.coroutines.flow.MutableStateFlow

object BlockState {
    /** True only while a scheduled block window is running. Default (and after DEBUG_UNLOCK): false. */
    val isActive = MutableStateFlow(false)

    /** The custom message shown in the widget area during a block (SPEC §8). */
    val message = MutableStateFlow("Time to focus.")

    init {
        // Escape-hatch hooks (run only from the debug DEBUG_UNLOCK receiver)
        EmergencyReset.register("blockstate") { isActive.value = false }
        EmergencyReset.register("focustimer") { ctx ->
            FocusTimer.reset()
            ctx.stopService(Intent(ctx, FocusTimerService::class.java))
            ctx.getSharedPreferences("focus_timer", Context.MODE_PRIVATE).edit().clear().apply()
        }
    }
}
