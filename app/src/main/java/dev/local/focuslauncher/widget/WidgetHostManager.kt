// WidgetHostManager.kt - Phase 12: AppWidgetHost wrapper so the launcher can host any
// installed widget in the Tab 1 widget area (SPEC §4).

package dev.local.focuslauncher.widget

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import dev.local.focuslauncher.data.settings.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object WidgetHostManager {
    const val HOST_ID = 1024

    private var host: AppWidgetHost? = null

    fun host(context: Context): AppWidgetHost =
        host ?: AppWidgetHost(context.applicationContext, HOST_ID).also { host = it }

    fun startListening(context: Context) = host(context).startListening()
    fun stopListening(context: Context) = host(context).stopListening()

    /** Renders the saved widget, or null if none saved / provider gone. */
    fun createView(context: Context, appWidgetId: Int): AppWidgetHostView? {
        if (appWidgetId == 0) return null
        val manager = AppWidgetManager.getInstance(context)
        val info: AppWidgetProviderInfo = manager.getAppWidgetInfo(appWidgetId) ?: return null
        return host(context).createView(context, appWidgetId, info)
    }

    /** Allocate an id for the system widget picker, launched from an Activity. */
    fun allocateId(context: Context): Int = host(context).allocateAppWidgetId()

    /** Save the id chosen by the system picker (called from onActivityResult). */
    fun saveChosen(context: Context, appWidgetId: Int) {
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            SettingsRepository(context.applicationContext).setWidgetId(appWidgetId)
        }
    }

    /** Free an id that was allocated for the picker but not used (picker/config cancelled). */
    fun discardId(context: Context, appWidgetId: Int) {
        if (appWidgetId != 0) host(context).deleteAppWidgetId(appWidgetId)
    }

    fun removeCurrent(context: Context, appWidgetId: Int) {
        if (appWidgetId != 0) host(context).deleteAppWidgetId(appWidgetId)
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            SettingsRepository(context.applicationContext).setWidgetId(0)
        }
    }
}
