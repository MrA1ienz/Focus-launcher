// AppRepository.kt - loads the list of launchable apps (name, icon) via PackageManager.

package dev.local.focuslauncher.data.apps

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable
import android.content.pm.PackageManager

data class AppInfo(
    val packageName: String,
    val label: String,
    val icon: Drawable,
)

object AppRepository {
    /** All launchable apps, sorted by label. Package visibility comes from the manifest <queries>. */
    fun loadLaunchableApps(context: Context): List<AppInfo> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolveInfos = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        return resolveInfos.map {
            AppInfo(
                packageName = it.activityInfo.packageName,
                label = it.loadLabel(pm).toString(),
                icon = it.loadIcon(pm),
            )
        }.filter { it.packageName != context.packageName }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }
}
