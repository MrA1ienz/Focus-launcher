// Blocker.kt - rules: "is this app allowed right now, and what should happen?"
// Phase 9: during a block only the 4 Tab 1 apps work; anything else is closed (HOME),
// the notification shade is dismissed, and Settings / uninstall screens are refused.
// BUG 2 (E-134): nothing happens while the screen is off or the keyguard is locked;
// keyguard/AOD/phone screens are always allowed; the same package triggers at most one
// action per second (debounce) — that is what removed the blink/wake loop.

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

    // E-134: always allowed during a block (never closed, no blink). Own package,
    // system UI/keyguard and the keyboard are handled separately below; these are the
    // remaining system screens that must never be closed.
    private val alwaysAllowed = setOf(
        "com.samsung.android.app.aodservice",     // Samsung Always On Display
        "com.samsung.android.aodservice",
        "com.android.keyguard",                   // legacy keyguard package name
        "com.android.phone",                      // dialer / telecom / in-call
        "com.android.server.telecom",
        "com.android.incallui",
        "com.samsung.android.incallui",
        "com.android.dialer",
        "com.samsung.android.dialer",
        "com.android.emergency",                  // lock-screen emergency calls
    )

    /** Last real app seen in the foreground (not our own, not system UI, not a keyboard). */
    @Volatile private var lastApp: String? = null

    // E-134 debounce: the same package must not trigger two actions within 1 second
    @Volatile private var lastActionPkg: String? = null
    @Volatile private var lastActionAt: Long = 0

    /** True when [pkg] was actioned less than a second ago (E-134 debounce). */
    private fun debounced(pkg: String, now: Long): Boolean =
        lastActionPkg == pkg && now - lastActionAt < 1_000L

    private fun markAction(pkg: String, now: Long) {
        lastActionPkg = pkg
        lastActionAt = now
    }

    /**
     * Block just started: close the app that is already open (SPEC §8 "closed immediately").
     * Window events only fire on a change, so without this it would stay usable.
     * Never acts while the screen is off / keyguard locked, or when the launcher itself
     * is already in front (E-134).
     */
    fun enforceNow(context: Context) {
        if (!BlockState.isActive.value) return
        if (!ScreenGuard.canAct(context)) return
        val pkg = lastApp ?: return
        // If the launcher itself is in front there is nothing to close (E-134)
        if (LimitController.lastForeground == context.packageName) return
        onForeground(context, pkg, null)
    }

    /** Called on every foreground-app change by the AccessibilityService. */
    fun onForeground(context: Context, packageName: String, className: String?) {
        // E-134: while the screen is off or the keyguard is locked, do nothing at all
        // (no lastApp update, no actions). AOD / lock-screen events must not trigger HOME —
        // that was the blink/wake loop. The re-check happens on SCREEN_ON / USER_PRESENT.
        if (!ScreenGuard.canAct(context)) return
        if (packageName != context.packageName && packageName != EventFilter.SYSTEM_UI &&
            !EventFilter.isKeyboard(context, packageName) && packageName !in alwaysAllowed) {
            lastApp = packageName
        }
        if (!BlockState.isActive.value) return

        // Always allowed (trap T9): our own app
        if (packageName == context.packageName) return

        // Lock-screen emergency calls always remain possible (SPEC §8, AGENTS §5.2, trap T9)
        if (packageName == "com.android.emergency" ||
            className?.contains("Emergency", ignoreCase = true) == true) return

        // E-134: keyguard, Samsung AOD and phone/dialer/telecom/in-call screens are always
        // allowed — acting on them (especially AOD while the screen is "off") woke the screen
        if (packageName in alwaysAllowed) return

        // System UI: allow lock screen, but close the pull-down instantly (SPEC §8)
        if (packageName == "com.android.systemui") {
            val cls = className ?: return
            if (cls.contains("NotificationShade") || cls.contains("NotificationPanel") ||
                cls.contains("StatusBar") || cls.contains("QuickSettings")) {
                // E-134 debounce: never act on the same package twice within 1 second
                if (!debounced(packageName, System.currentTimeMillis())) {
                    markAction(packageName, System.currentTimeMillis())
                    sendGlobal(AccessibilityService.GLOBAL_ACTION_DISMISS_NOTIFICATION_SHADE)
                }
            }
            return
        }

        // The current keyboard / any enabled IME stays open (trap T9, review fix 7 —
        // same rule as LimitController via EventFilter)
        if (EventFilter.isKeyboard(context, packageName)) return

        // Settings / uninstall screens: send the user back to Tab 1
        if (packageName in blockedScreens) {
            Log.i("FocusLauncher", "Blocked screen during block: $packageName")
            if (!debounced(packageName, System.currentTimeMillis())) {
                markAction(packageName, System.currentTimeMillis())
                sendGlobal(AccessibilityService.GLOBAL_ACTION_HOME)
            }
            return
        }

        // During a block only the 4 Tab 1 apps work (SPEC §8)
        if (packageName !in allowedDockApps) {
            Log.i("FocusLauncher", "Closing non-dock app during block: $packageName")
            // E-134 debounce: never act on the same package twice within 1 second
            if (!debounced(packageName, System.currentTimeMillis())) {
                markAction(packageName, System.currentTimeMillis())
                sendGlobal(AccessibilityService.GLOBAL_ACTION_HOME)
            }
        }
    }

    private fun sendGlobal(action: Int) {
        dev.local.focuslauncher.service.FocusAccessibilityService.instance
            ?.performGlobalAction(action)
    }
}
