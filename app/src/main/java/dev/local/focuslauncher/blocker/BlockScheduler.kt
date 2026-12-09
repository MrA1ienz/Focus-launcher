// BlockScheduler.kt - schedules the daily block window with exact alarms (SPEC §8).
// Re-schedules itself after every start/end; on boot Phase 10 calls schedule() again.

package dev.local.focuslauncher.blocker

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import dev.local.focuslauncher.data.settings.SettingsRepository
import dev.local.focuslauncher.receiver.BlockAlarmReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.ZoneId

object BlockScheduler {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    init {
        EmergencyReset.register("blocker") { ctx ->
            BlockState.isActive.value = false
            cancelAlarms(ctx)
        }
    }

    /** (Re)schedule the next start and end alarm from the saved settings; also set isActive now. */
    fun schedule(context: Context) {
        scope.launch {
            val ctx = context.applicationContext
            val s = SettingsRepository(ctx).settings.first()
            cancelAlarms(ctx)
            if (!s.blockerEnabled) {
                BlockState.isActive.value = false
                return@launch
            }
            // FIX A: all window maths lives in BlockWindows.plan (unit-tested).
            // When a block is ACTIVE: exactly one END alarm (the end of THIS window)
            // plus the next START. onEnd() re-schedules the following window.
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
    }

    fun onStart(context: Context) {
        BlockState.isActive.value = true
        Log.i("FocusLauncher", "Block started")
        schedule(context)
    }

    fun onEnd(context: Context) {
        BlockState.isActive.value = false
        Log.i("FocusLauncher", "Block ended")
        schedule(context)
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
