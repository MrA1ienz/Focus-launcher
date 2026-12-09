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
import java.time.LocalDate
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
            val zone = ZoneId.systemDefault()
            // Review fix 6: consider BOTH windows — the one that started yesterday and
            // today's — so a block crossing midnight survives a restart (pure logic in
            // BlockWindows.plan, covered by BlockWindows.selfTest).
            val p = BlockWindows.plan(
                nowMillis = System.currentTimeMillis(),
                startMin = s.blockerStartMin,
                endMin = s.blockerEndMin,
                zone = zone,
                today = LocalDate.now(),
            )
            BlockState.isActive.value = p.activeNow
            if (p.activeNow) {
                setAlarm(ctx, p.endOfActiveMillis, BlockAlarmReceiver.ACTION_END_BLOCK)
            }
            setAlarm(ctx, p.nextStartMillis, BlockAlarmReceiver.ACTION_START_BLOCK)
            setAlarm(ctx, p.nextEndMillis, BlockAlarmReceiver.ACTION_END_BLOCK)
            Log.i("FocusLauncher", "Block scheduled; active now = ${p.activeNow}")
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
