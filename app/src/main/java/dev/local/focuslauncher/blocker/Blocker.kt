// Blocker.kt - rules: "is this app allowed right now, and what should happen?"
// Phase 9: during a block only the 4 Tab 1 apps work; anything else is closed (HOME),
// the notification shade is dismissed, and Settings / uninstall screens are refused.

package dev.local.focuslauncher.blocker

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.util.Log

object Blocker {

    /** Dock apps allowed during a block. Kept fresh by MainActivity's settings collector. */
    @Volatile var allowedDockApps: Set<String> = emptySet()

    // Package installer / settings UIs (Google and Samsung, trap T11)
    private val blockedScreens = setOf(
        "com.android.settings",
        "com.samsung.android.lool",               // Samsung Device care / settings plugin
        "com.samsung.android.sm",
        "com.google.android.packageinstaller",
        "com.android.packageinstaller",
        "com.samsung.android.packageinstaller",
        "com.samsung.android.app.installation",
        "com.google.android.apps.nbu.files",      // Files app uninstall path
        "com.samsung.android.app.smartswitch",
    )

    /** Last real app seen in the foreground (not our own, not system UI, not a keyboard). */
    @Volatile private var lastApp: String? = null

    /**
     * Block just started: close the app that is already open (SPEC §8 "closed immediately").
     * Window events only fire on a change, so without this it would stay usable.
     */
    fun enforceNow(context: Context) {
        if (!BlockState.isActive.value) return
        val pkg = lastApp ?: return
        onForeground(context, pkg, null)
    }

    /** Called on every foreground-app change by the AccessibilityService. */
    fun onForeground(context: Context, packageName: String, className: String?) {
        if (packageName != context.packageName && packageName != EventFilter.SYSTEM_UI &&
            !EventFilter.isKeyboard(context, packageName)) {
            lastApp = packageName
        }
        if (!BlockState.isActive.value) return

        // Always allowed (trap T9): our own app
        if (packageName == context.packageName) return

        // Lock-screen emergency calls always remain possible (SPEC §8, AGENTS §5.2, trap T9)
        if (packageName == "com.android.emergency" ||
            className?.contains("Emergency", ignoreCase = true) == true) return

        // System UI: allow lock screen, but close the pull-down instantly (SPEC §8)
        if (packageName == "com.android.systemui") {
            val cls = className ?: return
            if (cls.contains("NotificationShade") || cls.contains("NotificationPanel") ||
                cls.contains("StatusBar") || cls.contains("QuickSettings")) {
                sendGlobal(AccessibilityService.GLOBAL_ACTION_DISMISS_NOTIFICATION_SHADE)
            }
            return
        }

        // The current keyboard / any enabled IME stays open (trap T9, review fix 7 —
        // same rule as LimitController via EventFilter)
        if (EventFilter.isKeyboard(context, packageName)) return

        // Settings / uninstall screens: send the user back to Tab 1
        if (packageName in blockedScreens) {
            Log.i("FocusLauncher", "Blocked screen during block: $packageName")
            sendGlobal(AccessibilityService.GLOBAL_ACTION_HOME)
            return
        }

        // During a block only the 4 Tab 1 apps work (SPEC §8)
        if (packageName !in allowedDockApps) {
            Log.i("FocusLauncher", "Closing non-dock app during block: $packageName")
            sendGlobal(AccessibilityService.GLOBAL_ACTION_HOME)
        }
    }

    private fun sendGlobal(action: Int) {
        dev.local.focuslauncher.service.FocusAccessibilityService.instance
            ?.performGlobalAction(action)
    }
}
