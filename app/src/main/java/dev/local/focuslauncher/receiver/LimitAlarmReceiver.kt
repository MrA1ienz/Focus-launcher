// LimitAlarmReceiver.kt - exact alarm at the end of a usage limit (Phase 8): closes the app.

package dev.local.focuslauncher.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dev.local.focuslauncher.blocker.LimitController

class LimitAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pkg = intent.getStringExtra("pkg") ?: return
        LimitController.onDeadlineFired(context.applicationContext, pkg)
    }
}
