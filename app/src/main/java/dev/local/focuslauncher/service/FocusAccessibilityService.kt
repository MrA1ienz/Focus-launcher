// FocusAccessibilityService.kt - Phase 7.2: DETECT ONLY. Logs the foreground app for every
// window change so `adb logcat -s FocusLauncher` names each app; calls Blocker +
// LimitController. BUG 2 (E-134): while the screen is off or the keyguard is locked the
// events are NOT forwarded (nothing may act then); SCREEN_ON / USER_PRESENT / USER_UNLOCKED
// receivers re-check afterwards. onServiceConnected restores block state.

package dev.local.focuslauncher.service

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.util.Log
import android.view.accessibility.AccessibilityEvent

class FocusAccessibilityService : AccessibilityService() {

    // BUG 2 (E-134): re-check enforcement when the screen comes back / the user unlocks
    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_ON,
                Intent.ACTION_USER_PRESENT,
                Intent.ACTION_USER_UNLOCKED,
                -> dev.local.focuslauncher.blocker.Blocker.enforceNow(applicationContext)
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Only TYPE_WINDOW_STATE_CHANGED - keep the handler fast (trap T8)
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        val cls = event.className?.toString()
        // BUG 2 (E-134): while the screen is off or the keyguard is locked, do not feed the
        // events to Blocker / LimitController — nothing may act (no HOME, no shade dismissal)
        if (!dev.local.focuslauncher.blocker.ScreenGuard.canAct(this)) return
        if (pkg != packageName) Log.i("FocusLauncher", "Foreground: $pkg")
        dev.local.focuslauncher.blocker.Blocker.onForeground(this, pkg, cls)
        dev.local.focuslauncher.blocker.LimitController.onForeground(this, pkg)
    }

    override fun onInterrupt() {
        Log.w("FocusLauncher", "Accessibility service interrupted")
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        // BUG 2 (E-134): re-check the block when the screen turns on / the user unlocks
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
            addAction(Intent.ACTION_USER_UNLOCKED)
        }
        registerReceiver(screenReceiver, filter)
        // The process may have been restarted without MainActivity: restore block state now
        dev.local.focuslauncher.blocker.BlockScheduler.schedule(applicationContext)
        Log.i("FocusLauncher", "Accessibility service connected")
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(screenReceiver) }
        instance = null
        super.onDestroy()
    }

    companion object {
        @Volatile
        var instance: FocusAccessibilityService? = null
            private set
    }
}
