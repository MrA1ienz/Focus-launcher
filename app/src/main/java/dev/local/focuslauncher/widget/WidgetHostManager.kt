// WidgetHostManager.kt - Phase 12: AppWidgetHost wrapper so the launcher can host any
// installed widget in the Tab 1 widget area (SPEC §4). Change 2: pick/replace/remove, dead-id cleanup.

package dev.local.focuslauncher.widget

import android.app.Activity
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.util.Log
import dev.local.focuslauncher.data.settings.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object WidgetHostManager {
    const val HOST_ID = 1024
    const val REQUEST_PICK = 5001
    const val REQUEST_CONFIGURE = 5002
    const val REQUEST_BIND = 5003
    private const val TAG = "FocusLauncher"

    private var host: AppWidgetHost? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun host(context: Context): AppWidgetHost =
        host ?: AppWidgetHost(context.applicationContext, HOST_ID).also { host = it }

    fun startListening(context: Context) = host(context).startListening()
    fun stopListening(context: Context) = host(context).stopListening()

    /** Renders the saved widget, or null if none saved / provider gone. */
    fun createView(context: Context, appWidgetId: Int): AppWidgetHostView? {
        if (appWidgetId == 0) return null
        val manager = AppWidgetManager.getInstance(context)
        val info: AppWidgetProviderInfo = manager.getAppWidgetInfo(appWidgetId) ?: return null
        return runCatching { host(context).createView(context, appWidgetId, info) }.getOrNull()
    }

    /** The Activity behind a Compose / wrapped context, or null. */
    fun findActivity(context: Context): Activity? {
        var c: Context? = context
        while (c is ContextWrapper) {
            if (c is Activity) return c
            c = c.baseContext
        }
        return null
    }

    /**
     * Opens the system widget picker (result arrives in the Activity's onActivityResult as
     * [REQUEST_PICK]). Returns the id that was allocated for it (the caller remembers it so a
     * cancelled picker can free it), or 0 if the picker could not be started.
     */
    fun launchPicker(activity: Activity): Int {
        val id = host(activity).allocateAppWidgetId()
        val pick = Intent(AppWidgetManager.ACTION_APPWIDGET_PICK)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
        val started = runCatching { activity.startActivityForResult(pick, REQUEST_PICK) }.isSuccess
        if (!started) {
            discardId(activity, id)
            return 0
        }
        return id
    }

    /**
     * The user picked (and, if needed, configured) [newId]: save it, and only THEN delete the
     * widget that was there before (Change 2: cancelling the picker keeps the old widget).
     */
    fun saveChosen(context: Context, newId: Int) {
        val app = context.applicationContext
        scope.launch {
            val old = SettingsRepository(app).replaceWidgetId(newId)
            val toDelete = WidgetIds.idToDeleteAfterReplace(old, newId)
            if (toDelete != WidgetIds.NONE) host(app).deleteAppWidgetId(toDelete)
        }
    }

    /** Free an id that was allocated for the picker but not used (picker/config cancelled). */
    fun discardId(context: Context, appWidgetId: Int) {
        if (appWidgetId != 0) host(context).deleteAppWidgetId(appWidgetId)
    }

    /**
     * Remove the placed widget: clear the saved id (the home widget area is then empty —
     * there is no placeholder text), then delete that id from the AppWidgetHost. Safe when none is placed.
     */
    fun removeCurrent(context: Context) {
        val app = context.applicationContext
        scope.launch {
            val old = SettingsRepository(app).clearWidgetId()
            if (old != WidgetIds.NONE) host(app).deleteAppWidgetId(old)
        }
    }

    /**
     * The widget [deadId] can no longer be loaded (its app was uninstalled): clear it so the
     * widget area is empty again. Does nothing if a different widget has been saved since.
     */
    fun removeDead(context: Context, deadId: Int) {
        val app = context.applicationContext
        scope.launch {
            val cleared = SettingsRepository(app).clearWidgetIdIfDead(deadId)
            if (cleared != WidgetIds.NONE) {
                Log.i(TAG, "widget $cleared can no longer be loaded: cleared")
                host(app).deleteAppWidgetId(cleared)
            }
        }
    }

    /** At start-up: if the saved widget can no longer be loaded, clear it. */
    fun dropIfDead(context: Context) {
        val app = context.applicationContext
        scope.launch {
            val saved = SettingsRepository(app).currentWidgetId()
            val exists = AppWidgetManager.getInstance(app).getAppWidgetInfo(saved) != null
            if (WidgetIds.isDead(saved, exists)) removeDead(app, saved)
        }
    }
}
