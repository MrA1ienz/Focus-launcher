// DebugUnlockReceiver.kt - DEBUG_ONLY ESCAPE HATCH (AGENTS.md §5.1). Lives in app/src/debug
// only, never in release. Ends every block, limit and cooldown at once:
//   adb shell am broadcast -a dev.local.focuslauncher.DEBUG_UNLOCK -p dev.local.focuslauncher

package dev.local.focuslauncher.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import dev.local.focuslauncher.blocker.EmergencyReset

class DebugUnlockReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == "dev.local.focuslauncher.DEBUG_UNLOCK") {
            Log.i("FocusLauncher", "DEBUG_UNLOCK received: clearing all blocks")
            EmergencyReset.runAll(context.applicationContext)
        }
    }
}
