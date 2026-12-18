// EventFilter.kt - the shared "ignore this window event" rule (review fix 7).
// Used by Blocker (keep keyboard open) and LimitController (keyboard / shade events
// must NOT count as "left the app"). Our own launcher package is NOT ignored there,
// so going Home still counts as leaving a limited app.

package dev.local.focuslauncher.blocker

import android.content.Context
import android.provider.Settings
import android.view.inputmethod.InputMethodManager

object EventFilter {

    const val SYSTEM_UI = "com.android.systemui"

    // E-133: transient system windows are NOT real app switches. They must not count as
    // "left the app" in the usage limit (a permission dialog at app open used to start
    // the cooldown immediately). Also the always-allowed screens of BUG 2: keyguard,
    // Samsung AOD, phone/dialer/telecom/in-call and emergency screens.
    val TRANSIENT_PACKAGES = setOf(
        "com.android.permissioncontroller",          // runtime permission dialogs (AOSP)
        "com.google.android.permissioncontroller",   // runtime permission dialogs (Google)
        "com.android.keyguard",                      // legacy keyguard package name
        "com.samsung.android.app.aodservice",        // Samsung Always On Display
        "com.samsung.android.aodservice",
        "com.android.phone",                         // dialer / telecom / in-call
        "com.android.server.telecom",
        "com.android.incallui",
        "com.samsung.android.incallui",
        "com.android.dialer",
        "com.samsung.android.dialer",
        "com.android.emergency",                     // lock-screen emergency calls
    )

    // enabledInputMethodList / Secure settings are not cheap; cache both briefly
    // (accessibility events are frequent, trap T8)
    @Volatile private var cachedImePkgs: Set<String> = emptySet()
    @Volatile private var cachedDefaultImePkg: String? = null
    @Volatile private var cachedAt: Long = 0

    private fun refresh(context: Context) {
        val now = System.currentTimeMillis()
        if (cachedAt != 0L && now - cachedAt < 10_000) return
        try {
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            cachedImePkgs = imm.enabledInputMethodList.map { it.packageName }.toSet()
            cachedDefaultImePkg = Settings.Secure
                .getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
                ?.substringBefore('/')
            cachedAt = now
        } catch (e: Exception) {
            // keep the old cache
        }
    }

    /** True if pkg is the current keyboard or ANY enabled input method (exact match). */
    fun isKeyboard(context: Context, pkg: String): Boolean {
        refresh(context)
        return pkg in cachedImePkgs || pkg == cachedDefaultImePkg
    }

    /**
     * True if LimitController must ignore this window change entirely (no "left the app"):
     * the keyboard / any enabled IME, system UI (notification shade, lock screen) and the
     * transient system windows of E-133 (permission dialogs, AOD, phone calls). Our own
     * launcher is deliberately NOT ignored.
     */
    fun isIgnored(context: Context, pkg: String): Boolean =
        pkg == SYSTEM_UI || pkg in TRANSIENT_PACKAGES || isKeyboard(context, pkg)
}
