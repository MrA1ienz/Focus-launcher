// FocusAccessibilityService.kt - Phase 7.2: DETECT ONLY. Logs the foreground app for every
// window change so `adb logcat -s FocusLauncher` names each app. Later phases extend this
// service to enforce limits (Phase 8) and lockdown rules (Phase 9) - the handlers are wired
// through Blocker/LimitController so the growing logic stays in its own file.

package dev.local.focuslauncher.service

import android.accessibilityservice.AccessibilityService
import android.util.Log
import android.view.accessibility.AccessibilityEvent

class FocusAccessibilityService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Only TYPE_WINDOW_STATE_CHANGED - keep the handler fast (trap T8)
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        val cls = event.className?.toString()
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
        // The process may have been restarted without MainActivity: restore block state now
        dev.local.focuslauncher.blocker.BlockScheduler.schedule(applicationContext)
        Log.i("FocusLauncher", "Accessibility service connected")
    }

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }

    companion object {
        @Volatile
        var instance: FocusAccessibilityService? = null
            private set
    }
}
