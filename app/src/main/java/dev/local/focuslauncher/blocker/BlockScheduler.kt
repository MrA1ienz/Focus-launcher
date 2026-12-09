// BlockScheduler.kt - schedules the daily block window with exact alarms (SPEC §8).
// Re-schedules itself after every start/end; boot, app update, clock/timezone change and
// accessibility-service connect all call schedule() again.

package dev.local.focuslauncher.blocker

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import dev.local.focuslauncher.data.apps.DockApps
import dev.local.focuslauncher.data.settings.SettingsRepository
import dev.local.focuslauncher.receiver.BlockAlarmReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.ZoneId

object BlockScheduler {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    // schedule() calls never overlap, so an older run can't overwrite a newer one
    private val lock = Mutex()

    init {
        // Escape hatch: end the block, cancel alarms AND switch the blocker off, otherwise
        // the next schedule() (e.g. MainActivity re-created) would start the block again.
        EmergencyReset.register("blocker") { ctx ->
            BlockState.isActive.value = false
            cancelAlarms(ctx)
            scope.launch { SettingsRepository(ctx).setBlockerEnabled(false) }
        }
    }

    /**
     * (Re)schedule the next start and end alarm from the saved settings; also set isActive now
     * and refresh the allowed dock apps + message, so a restarted process enforces correctly.
     * [onDone] runs when finished (used by receivers to call goAsync().finish()).
     */
    fun schedule(context: Context, onDone: (() -> Unit)? = null) {
        val ctx = context.applicationContext
        scope.launch {
            try {
                lock.withLock {
                    val s = SettingsRepository(ctx).settings.first()
                    Blocker.allowedDockApps = DockApps.effective(ctx, s.dockApps).toSet()
                    BlockState.message.value = s.blockerMessage
                    cancelAlarms(ctx)
                    if (!s.blockerEnabled) {
                        BlockState.isActive.value = false
                        return@withLock
                    }
                    // All window maths lives in BlockWindows.plan (unit-tested).
                    // Active: exactly one END (this window's end) + the next START.
                    val plan = BlockWindows.plan(
                        ZoneId.systemDefault(), System.currentTimeMillis(),
                        s.blockerStartMin, s.blockerEndMin,
                    )
                    BlockState.isActive.value = plan.activeNow
                    if (plan.activeNow) {
                        setAlarm(ctx, plan.activeEndMillis, BlockAlarmReceiver.ACTION_END_BLOCK)
                        setAlarm(ctx, plan.nextStartMillis, BlockAlarmReceiver.ACTION_START_BLOCK)
                    } else {
                        setAlarm(ctx, plan.nextStartMillis, BlockAlarmReceiver.ACTION_START_BLOCK)
                        setAlarm(ctx, plan.nextEndMillis, BlockAlarmReceiver.ACTION_END_BLOCK)
                    }
                    Log.i("FocusLauncher", "Block scheduled; active now = ${plan.activeNow}")
                }
            } finally {
                onDone?.invoke()
            }
        }
    }

    fun onStart(context: Context, onDone: (() -> Unit)? = null) {
        BlockState.isActive.value = true
        Log.i("FocusLauncher", "Block started")
        // SPEC §8: any other open app is closed immediately, not on its next window change
        Blocker.enforceNow(context.applicationContext)
        schedule(context, onDone)
    }

    fun onEnd(context: Context, onDone: (() -> Unit)? = null) {
        BlockState.isActive.value = false
        Log.i("FocusLauncher", "Block ended")
        schedule(context, onDone)
    }

    private fun setAlarm(context: Context, atMillis: Long, action: String) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pendingIntent(context, action))
    }

    private fun cancelAlarms(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pendingIntent(context, BlockAlarmReceiver.ACTION_START_BLOCK))
        am.cancel(pendingIntent(context, BlockAlarmReceiver.ACTION_END_BLOCK))
    }

    private fun pendingIntent(context: Context, action: String): PendingIntent =
        PendingIntent.getBroadcast(
            context, 3001,
            Intent(context, BlockAlarmReceiver::class.java).setAction(action),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
}
