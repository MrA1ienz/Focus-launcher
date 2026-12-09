// BootReceiver.kt - after a reboot, app update, or clock/timezone change, restore the daily
// block alarms (and after a reboot also the focus timer). Cooldowns live in Room.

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
        val isBoot = action == Intent.ACTION_BOOT_COMPLETED ||
            action == "android.intent.action.QUICKBOOT_POWERON"
        val isReschedule = isBoot ||
            action == Intent.ACTION_MY_PACKAGE_REPLACED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        if (!isReschedule) return
        val ctx = context.applicationContext
        Log.i("FocusLauncher", "Restoring state after: $action")
        // Blocks + alarms (reboot and app update clear exact alarms, trap T6)
        val pending = goAsync()
        BlockScheduler.schedule(ctx) { pending.finish() }
        // Focus timer: resume if one was running when the phone restarted
        if (isBoot) FocusTimerService.restoreAfterBoot(ctx)
    }
}
