// BlockAlarmReceiver.kt - exact alarms that start and end the daily block window (Phase 9).

package dev.local.focuslauncher.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dev.local.focuslauncher.blocker.BlockScheduler

class BlockAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val ctx = context.applicationContext
        // goAsync keeps the process alive until the (asynchronous) re-scheduling is done
        val pending = goAsync()
        val done = { pending.finish() }
        when (intent.action) {
            ACTION_START_BLOCK -> BlockScheduler.onStart(ctx, done)
            ACTION_END_BLOCK -> BlockScheduler.onEnd(ctx, done)
            else -> done()
        }
    }

    companion object {
        const val ACTION_START_BLOCK = "dev.local.focuslauncher.block.START"
        const val ACTION_END_BLOCK = "dev.local.focuslauncher.block.END"
    }
}
