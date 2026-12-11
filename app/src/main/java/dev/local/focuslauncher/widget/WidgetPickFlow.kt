// WidgetPickFlow.kt - System widget picker -> bind permission (if needed) -> configure -> save.
// The NEW id is saved first and the OLD widget is deleted only after that; a cancelled picker,
// bind, or setup screen frees the new id and keeps the old widget.

package dev.local.focuslauncher.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Intent
import android.os.Bundle
import dev.local.focuslauncher.blocker.BlockState

class WidgetPickFlow {
    private var pickId = 0     // id allocated for the picker, freed if it is cancelled
    private var bindId = 0     // id waiting for bind permission
    private var configId = 0   // id waiting for its setup (configure) screen

    /** Opens the system picker. Returns false (and does nothing) during a block or if it cannot start. */
    fun start(activity: Activity): Boolean {
        if (BlockState.isActive.value) return false
        pickId = WidgetHostManager.launchPicker(activity)
        return pickId != 0
    }

    /** Handles [WidgetHostManager.REQUEST_PICK], [WidgetHostManager.REQUEST_BIND], [WidgetHostManager.REQUEST_CONFIGURE]. */
    fun onResult(activity: Activity, requestCode: Int, resultCode: Int, data: Intent?): Boolean {
        when (requestCode) {
            WidgetHostManager.REQUEST_PICK -> {
                val fromData = data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0) ?: 0
                val id = if (fromData != 0) fromData else pickId
                pickId = 0
                if (id == 0) return true
                // cancelled, or a block started while the picker was open: keep what is there
                if (resultCode != Activity.RESULT_OK || BlockState.isActive.value) {
                    WidgetHostManager.discardId(activity, id)
                    return true
                }
                bindOrConfigure(activity, id, data)
                return true
            }
            WidgetHostManager.REQUEST_BIND -> {
                val id = bindId
                bindId = 0
                if (id == 0) return true
                if (resultCode == Activity.RESULT_OK && !BlockState.isActive.value) {
                    configureOrSave(activity, id)
                } else {
                    WidgetHostManager.discardId(activity, id)
                }
                return true
            }
            WidgetHostManager.REQUEST_CONFIGURE -> {
                val id = configId
                configId = 0
                if (id == 0) return true
                if (resultCode == Activity.RESULT_OK && !BlockState.isActive.value) {
                    WidgetHostManager.saveChosen(activity, id)
                } else {
                    WidgetHostManager.discardId(activity, id)
                }
                return true
            }
        }
        return false
    }

    private fun bindOrConfigure(activity: Activity, id: Int, data: Intent?) {
        val manager = AppWidgetManager.getInstance(activity)
        val info = manager.getAppWidgetInfo(id)
        if (info == null) {
            // Might need explicit bind
            val provider = data?.getParcelableExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, android.content.ComponentName::class.java)
            if (provider != null) {
                val bound = manager.bindAppWidgetIdIfAllowed(id, provider)
                if (bound) {
                    configureOrSave(activity, id)
                } else {
                    bindId = id
                    val bindIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, provider)
                    }
                    val started = runCatching {
                        activity.startActivityForResult(bindIntent, WidgetHostManager.REQUEST_BIND)
                    }.isSuccess
                    if (!started) {
                        bindId = 0
                        WidgetHostManager.discardId(activity, id)
                    }
                }
                return
            }
        }
        configureOrSave(activity, id)
    }

    private fun configureOrSave(activity: Activity, id: Int) {
        val info: AppWidgetProviderInfo? = AppWidgetManager.getInstance(activity).getAppWidgetInfo(id)
        if (info?.configure != null) {
            configId = id
            val started = runCatching {
                WidgetHostManager.host(activity)
                    .startAppWidgetConfigureActivityForResult(activity, id, 0, WidgetHostManager.REQUEST_CONFIGURE, null)
            }.isSuccess
            if (!started) {
                configId = 0
                WidgetHostManager.saveChosen(activity, id)
            }
        } else {
            WidgetHostManager.saveChosen(activity, id)
        }
    }

    /** True while the system is showing a bind or setup screen, so the caller keeps its page on return. */
    fun waitingForConfigure(): Boolean = configId != 0 || bindId != 0

    fun saveState(out: Bundle) {
        out.putInt(STATE_PICK_ID, pickId)
        out.putInt(STATE_BIND_ID, bindId)
        out.putInt(STATE_CONFIG_ID, configId)
    }

    fun restoreState(saved: Bundle) {
        pickId = saved.getInt(STATE_PICK_ID, 0)
        bindId = saved.getInt(STATE_BIND_ID, 0)
        configId = saved.getInt(STATE_CONFIG_ID, 0)
    }

    private companion object {
        const val STATE_PICK_ID = "state_widget_pick_id"
        const val STATE_BIND_ID = "state_widget_bind_id"
        const val STATE_CONFIG_ID = "state_widget_config_id"
    }
}
