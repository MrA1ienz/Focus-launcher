// DockApps.kt - the single source of truth for the EFFECTIVE 4 dock apps.
// Used by HomeViewModel (Tab 1 dock) and MainActivity (Blocker.allowedDockApps)
// so the blocker always allows exactly what the dock shows.

package dev.local.focuslauncher.data.apps

import android.content.Context

object DockApps {

    // Default dock before the owner picks their own 4 apps.
    val FALLBACK = listOf(
        "com.samsung.android.dialer",       // Phone
        "com.samsung.android.messaging",    // Messages
        "com.android.chrome",               // Browser
        "com.samsung.android.app.camera",   // Camera
    )

    /**
     * The exact 4 apps Tab 1 shows: the settings choice if 4 apps are set,
     * otherwise the fallback list, always filled up to 4 with installed apps.
     * Returns package names; installed/uninstalled is resolved by the caller
     * against the launchable-app list.
     */
    fun effective(context: Context, dockPkgs: List<String>): List<String> {
        val apps = AppRepository.loadLaunchableApps(context)
        val preferred = if (dockPkgs.size == 4) dockPkgs else FALLBACK
        val chosen = preferred.mapNotNull { p -> apps.firstOrNull { it.packageName == p } }
            .toMutableList()
        for (a in apps) {
            if (chosen.size >= 4) break
            if (chosen.none { it.packageName == a.packageName }) chosen.add(a)
        }
        return chosen.take(4).map { it.packageName }
    }
}
