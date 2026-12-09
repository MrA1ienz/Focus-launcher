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

    // enabledInputMethodList is not cheap; cache it briefly (accessibility events are frequent)
    @Volatile private var cachedImePkgs: Set<String> = emptySet()
    @Volatile private var cachedAt: Long = 0

    private fun enabledImePackages(context: Context): Set<String> {
        val now = System.currentTimeMillis()
        val cached = cachedImePkgs
        if (cached.isNotEmpty() && now - cachedAt < 10_000) return cached
        return try {
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            val pkgs = imm.enabledInputMethodList.map { it.packageName }.toSet()
            cachedImePkgs = pkgs
            cachedAt = now
            pkgs
        } catch (e: Exception) {
            cached
        }
    }

    /** True if pkg is the current keyboard or ANY enabled input method. */
    fun isKeyboard(context: Context, pkg: String): Boolean {
        if (pkg in enabledImePackages(context)) return true
        // Defensive fallback: the default IME from Secure settings
        val ime = Settings.Secure.getString(context.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD)
        return ime != null && ime.substringBefore('/').contains(pkg)
    }

    /**
     * True if LimitController must ignore this window change entirely (no "left the app"):
     * the keyboard / any enabled IME, and system UI (notification shade, lock screen).
     * Our own launcher is deliberately NOT ignored.
     */
    fun isIgnored(context: Context, pkg: String): Boolean =
        pkg == SYSTEM_UI || isKeyboard(context, pkg)
}
