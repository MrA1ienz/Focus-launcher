// FocusTimerService.kt - foreground service so the focus timer keeps counting off-screen.
// Counts against a wall-clock end time (not by adding up delays, which stall while the phone
// sleeps) and backs that with an exact alarm for the end. Alerts with sound + vibration.

package dev.local.focuslauncher.service

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.IBinder
import android.os.VibrationEffect
import android.os.VibratorManager
import android.util.Log
import androidx.core.app.NotificationCompat
import dev.local.focuslauncher.MainActivity
import dev.local.focuslauncher.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class FocusTimerService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tickJob: Job? = null
    private var player: MediaPlayer? = null

    /** Wall-clock time (epoch ms) the running timer ends. Only meaningful while not paused. */
    @Volatile private var endMillis = 0L

    override fun onBind(intent: Intent?): IBinder? = null

    // Channels are created here, not in init: init runs before the Service has a
    // Context, so getSystemService would crash (E-010).
    override fun onCreate() {
        super.onCreate()
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_TIMER, "Focus timer", NotificationManager.IMPORTANCE_LOW)
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_DONE, "Focus timer done", NotificationManager.IMPORTANCE_HIGH)
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val seconds = intent.getIntExtra(EXTRA_SECONDS, 0).coerceAtLeast(0)
                val paused = intent.getBooleanExtra(EXTRA_PAUSED, false)
                stopAlert()
                FocusTimer.totalSec.value = seconds
                FocusTimer.remainingSec.value = seconds
                FocusTimer.isRunning.value = true
                FocusTimer.isPaused.value = paused
                endMillis = System.currentTimeMillis() + seconds * 1000L
                persist()
                startForeground(NOTIF_ID, buildNotification(seconds))
                if (paused) cancelEndAlarm() else scheduleEndAlarm()
                tick()
            }
            ACTION_PAUSE -> if (FocusTimer.isRunning.value && !FocusTimer.isPaused.value) {
                FocusTimer.remainingSec.value = secondsLeft()
                FocusTimer.isPaused.value = true
                cancelEndAlarm()
                persist()
                updateNotification()
            }
            ACTION_RESUME -> if (FocusTimer.isRunning.value && FocusTimer.isPaused.value) {
                endMillis = System.currentTimeMillis() + (FocusTimer.remainingSec.value ?: 0) * 1000L
                FocusTimer.isPaused.value = false
                scheduleEndAlarm()
                persist()
                updateNotification()
            }
            ACTION_STOP -> stopEverything()
            ACTION_FINISH -> {
                // the exact end alarm: the CPU may have been asleep, so finish from here
                if (FocusTimer.isRunning.value) {
                    if (!FocusTimer.isPaused.value && secondsLeft() <= 0) finish()
                } else if (!restoreDueFromDisk()) {
                    // nothing running and nothing due: only stop if no alert is playing
                    if (player == null) stopSelf()
                }
            }
        }
        return START_NOT_STICKY
    }

    /**
     * The Stop button (Change 3): works while running, while paused and after the timer has
     * finished with the alert playing. Cancels the end alarm, silences sound + vibration, clears the
     * state the UI shows and the boot-restore data, removes both notifications, stops the service.
     * @Synchronized so it cannot interleave with finish() (tick thread / alarm).
     */
    @Synchronized
    private fun stopEverything() {
        tickJob?.cancel()
        cancelEndAlarm()
        stopAlert()
        runCatching {
            (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator.cancel()
        }
        FocusTimer.stop()
        clearPersisted()
        stopForeground(STOP_FOREGROUND_REMOVE)
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(NOTIF_ID)
        nm.cancel(NOTIF_DONE_ID)
        Log.i("FocusLauncher", "Focus timer stopped")
        stopSelf()
    }

    /**
     * The process was killed while the timer ran, so the in-memory state is gone. If the saved
     * end time has passed, rebuild the state from disk and finish it (plays the alert).
     * Returns true if it handled a finished timer.
     */
    private fun restoreDueFromDisk(): Boolean {
        val prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_ACTIVE, false) || prefs.getBoolean(KEY_PAUSED, false)) return false
        val end = prefs.getLong(KEY_END, 0)
        if (end == 0L || end > System.currentTimeMillis()) return false
        endMillis = end
        FocusTimer.totalSec.value = 0
        FocusTimer.remainingSec.value = 0
        FocusTimer.isPaused.value = false
        FocusTimer.isRunning.value = true
        finish()
        return true
    }

    private fun secondsLeft(): Int =
        ((endMillis - System.currentTimeMillis() + 999) / 1000).toInt().coerceAtLeast(0)

    /** Re-reads the wall clock twice a second while running and not paused. */
    private fun tick() {
        tickJob?.cancel()
        tickJob = scope.launch {
            while (FocusTimer.isRunning.value) {
                delay(500)
                if (FocusTimer.isPaused.value) continue
                val left = secondsLeft()
                if (left <= 0) {
                    finish()
                    break
                }
                if (FocusTimer.remainingSec.value != left) {
                    FocusTimer.remainingSec.value = left
                    updateNotification()
                }
            }
        }
    }

    @Synchronized
    private fun finish() {
        if (!FocusTimer.isRunning.value) return   // already finished (tick and alarm can race)
        cancelEndAlarm()
        FocusTimer.reset()
        clearPersisted()
        stopForeground(STOP_FOREGROUND_REMOVE)
        val playing = onFinished()
        if (!playing) {
            stopSelf()
        } else {
            // the completion listener stops the service; this is only a safety net
            scope.launch {
                delay(30_000)
                if (!FocusTimer.isRunning.value) stopSelf()
            }
        }
    }

    /** Plays the alarm sound, vibrates, posts the "done" notification. True if a sound is playing. */
    private fun onFinished(): Boolean {
        Log.i("FocusLauncher", "Focus timer finished")
        var playing = false
        try {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            player = MediaPlayer.create(
                this, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                null, attrs, AudioManager.AUDIO_SESSION_ID_GENERATE,
            )?.apply {
                setOnCompletionListener { mp ->
                    mp.release()
                    if (player === mp) {
                        player = null
                        FocusTimer.isAlerting.value = false
                    }
                    if (!FocusTimer.isRunning.value) stopSelf()
                }
                // set BEFORE start() so a very short sound cannot finish first and leave it stuck on
                FocusTimer.isAlerting.value = true
                start()
            }
            playing = player != null
        } catch (e: Exception) {
            Log.w("FocusLauncher", "Timer sound failed: ${e.message}")
            FocusTimer.isAlerting.value = false
        }
        try {
            val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator.vibrate(
                VibrationEffect.createWaveform(longArrayOf(0, 600, 400, 600), -1)
            )
        } catch (e: Exception) {
            Log.w("FocusLauncher", "Timer vibration failed: ${e.message}")
        }
        // Done notification so the owner sees it even without sound
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_DONE_ID, NotificationCompat.Builder(this, CHANNEL_DONE)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Focus timer finished")
            .setAutoCancel(true)
            .build())
        return playing
    }

    private fun stopAlert() {
        player?.release()
        player = null
        FocusTimer.isAlerting.value = false
    }

    private fun updateNotification() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_ID, buildNotification(FocusTimer.remainingSec.value ?: 0))
    }

    private fun buildNotification(seconds: Int): Notification {
        val contentIntent = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE,
        )
        return NotificationCompat.Builder(this, CHANNEL_TIMER)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Focus timer")
            .setContentText(format(seconds) + if (FocusTimer.isPaused.value) " left (paused)" else " left")
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(contentIntent)
            .build()
    }

    private fun endAlarmIntent(): PendingIntent = PendingIntent.getService(
        this, 4001,
        Intent(this, FocusTimerService::class.java).setAction(ACTION_FINISH),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun scheduleEndAlarm() {
        val am = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, endMillis, endAlarmIntent())
    }

    private fun cancelEndAlarm() {
        val am = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(endAlarmIntent())
    }

    /** Save what a reboot needs to restore the countdown (running: end time; paused: seconds left). */
    private fun persist() {
        getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_ACTIVE, true)
            .putLong(KEY_END, endMillis)
            .putBoolean(KEY_PAUSED, FocusTimer.isPaused.value)
            .putInt(KEY_REMAINING, FocusTimer.remainingSec.value ?: 0)
            .apply()
    }

    private fun clearPersisted() {
        getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }

    override fun onDestroy() {
        scope.cancel()
        cancelEndAlarm()
        stopAlert()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "dev.local.focuslauncher.timer.START"
        const val ACTION_PAUSE = "dev.local.focuslauncher.timer.PAUSE"
        const val ACTION_RESUME = "dev.local.focuslauncher.timer.RESUME"
        const val ACTION_STOP = "dev.local.focuslauncher.timer.STOP"
        const val ACTION_FINISH = "dev.local.focuslauncher.timer.FINISH"
        const val EXTRA_SECONDS = "seconds"
        const val EXTRA_PAUSED = "paused"
        private const val CHANNEL_TIMER = "focus_timer"
        private const val CHANNEL_DONE = "focus_done"
        private const val NOTIF_ID = 1
        private const val NOTIF_DONE_ID = 2
        private const val PREFS = "focus_timer"
        private const val KEY_ACTIVE = "active"
        private const val KEY_END = "end_millis"
        private const val KEY_PAUSED = "paused"
        private const val KEY_REMAINING = "remaining_sec"

        fun format(seconds: Int): String =
            "%d:%02d:%02d".format(seconds / 3600, (seconds % 3600) / 60, seconds % 60)

        fun start(context: Context, seconds: Int, paused: Boolean = false) {
            val i = Intent(context, FocusTimerService::class.java)
                .setAction(ACTION_START).putExtra(EXTRA_SECONDS, seconds)
                .putExtra(EXTRA_PAUSED, paused)
            context.startForegroundService(i)
        }
        fun pause(context: Context) =
            context.startService(Intent(context, FocusTimerService::class.java).setAction(ACTION_PAUSE))
        fun resume(context: Context) =
            context.startService(Intent(context, FocusTimerService::class.java).setAction(ACTION_RESUME))
        fun stop(context: Context) =
            context.startService(Intent(context, FocusTimerService::class.java).setAction(ACTION_STOP))

        /** Resume a timer that was running (or paused) when the phone restarted. */
        fun restoreAfterBoot(context: Context) {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            if (!prefs.getBoolean(KEY_ACTIVE, false)) return
            if (prefs.getBoolean(KEY_PAUSED, false)) {
                val remaining = prefs.getInt(KEY_REMAINING, 0)
                if (remaining > 0) {
                    start(context, remaining, paused = true)
                    Log.i("FocusLauncher", "Paused timer restored with $remaining s left")
                } else prefs.edit().clear().apply()
                return
            }
            val end = prefs.getLong(KEY_END, 0)
            if (end <= System.currentTimeMillis()) {
                prefs.edit().clear().apply()
                return
            }
            val secondsLeft = ((end - System.currentTimeMillis() + 999) / 1000).toInt()
            start(context, secondsLeft)
            Log.i("FocusLauncher", "Timer restored with $secondsLeft s left")
        }
    }
}
