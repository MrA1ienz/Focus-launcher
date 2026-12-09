// BootReceiver.kt - Phase 10: after a reboot, restore the daily block alarms and the
// focus timer. Cooldowns live in Room, so they survive by themselves.

package dev.local.focuslauncher.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import dev.local.focuslauncher.blocker.BlockScheduler
import dev.local.focuslauncher.service.FocusTimerService

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != "android.intent.action.QUICKBOOT_POWERON") return
        val ctx = context.applicationContext
        Log.i("FocusLauncher", "Boot completed: restoring state")
        // Blocks + alarms (exact alarms are cleared by a reboot, trap T6)
        BlockScheduler.schedule(ctx)
        // Focus timer: resume if one was running when the phone restarted
        FocusTimerService.restoreAfterBoot(ctx)
    }
}
