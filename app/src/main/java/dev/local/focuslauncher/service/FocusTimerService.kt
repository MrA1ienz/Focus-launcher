// FocusTimerService.kt - foreground service so the focus timer keeps counting off-screen.
// Shows a silent countdown notification and alerts (sound + vibration) at the end.

package dev.local.focuslauncher.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.Log
import androidx.core.app.NotificationCompat
import dev.local.focuslauncher.MainActivity
import dev.local.focuslauncher.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class FocusTimerService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var player: MediaPlayer? = null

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
                val seconds = intent.getIntExtra(EXTRA_SECONDS, 0)
                FocusTimer.remainingSec.value = seconds
                FocusTimer.isRunning.value = true
                FocusTimer.isPaused.value = false
                persist(endMillis = System.currentTimeMillis() + seconds * 1000L, paused = false)
                startForeground(NOTIF_ID, buildNotification(seconds))
                tick()
            }
            ACTION_PAUSE -> {
                FocusTimer.isPaused.value = true
                persist(endMillis = System.currentTimeMillis() + (FocusTimer.remainingSec.value ?: 0) * 1000L, paused = true)
                updateNotification()
            }
            ACTION_RESUME -> {
                FocusTimer.isPaused.value = false
                persist(endMillis = System.currentTimeMillis() + (FocusTimer.remainingSec.value ?: 0) * 1000L, paused = false)
                updateNotification()
            }
            ACTION_CLOSE -> {
                FocusTimer.reset()
                persist(endMillis = 0, paused = false)
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    /** One tick per second while running and not paused. */
    private fun tick() {
        scope.launch {
            while (FocusTimer.isRunning.value) {
                delay(1000)
                if (FocusTimer.isPaused.value) continue
                val left = FocusTimer.remainingSec.value ?: break
                if (left <= 1) {
                    FocusTimer.reset()
                    persist(endMillis = 0, paused = false)
                    onFinished()
                    stopSelf()
                    break
                }
                FocusTimer.remainingSec.value = left - 1
                updateNotification()
            }
        }
    }

    private fun onFinished() {
        Log.i("FocusLauncher", "Focus timer finished")
        try {
            player = MediaPlayer.create(this, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM))
                ?.apply {
                    setAudioAttributes(AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM).build())
                    start()
                }
            val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            vibrator?.vibrate(
                VibrationEffect.createWaveform(longArrayOf(0, 600, 400, 600), -1)
            )
        } catch (e: Exception) {
            Log.w("FocusLauncher", "Timer alert failed: ${e.message}")
        }
        // Done notification so the owner sees it even without sound
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_DONE_ID, NotificationCompat.Builder(this, CHANNEL_DONE)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Focus timer finished")
            .setAutoCancel(true)
            .build())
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
            .setContentText(format(seconds) + " left")
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(contentIntent)
            .build()
    }

    /** Save the end time so a reboot can restore the countdown (Phase 10). */
    private fun persist(endMillis: Long, paused: Boolean) {
        getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putLong(KEY_END, endMillis).putBoolean(KEY_PAUSED, paused).apply()
    }

    override fun onDestroy() {
        scope.cancel()
        player?.release()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "dev.local.focuslauncher.timer.START"
        const val ACTION_PAUSE = "dev.local.focuslauncher.timer.PAUSE"
        const val ACTION_RESUME = "dev.local.focuslauncher.timer.RESUME"
        const val ACTION_CLOSE = "dev.local.focuslauncher.timer.CLOSE"
        const val EXTRA_SECONDS = "seconds"
        private const val CHANNEL_TIMER = "focus_timer"
        private const val CHANNEL_DONE = "focus_done"
        private const val NOTIF_ID = 1
        private const val NOTIF_DONE_ID = 2
        private const val PREFS = "focus_timer"
        private const val KEY_END = "end_millis"
        private const val KEY_PAUSED = "paused"

        fun format(seconds: Int): String =
            "%d:%02d:%02d".format(seconds / 3600, (seconds % 3600) / 60, seconds % 60)

        fun start(context: Context, seconds: Int) {
            val i = Intent(context, FocusTimerService::class.java)
                .setAction(ACTION_START).putExtra(EXTRA_SECONDS, seconds)
            context.startForegroundService(i)
        }
        fun pause(context: Context) =
            context.startService(Intent(context, FocusTimerService::class.java).setAction(ACTION_PAUSE))
        fun resume(context: Context) =
            context.startService(Intent(context, FocusTimerService::class.java).setAction(ACTION_RESUME))
        fun close(context: Context) =
            context.startService(Intent(context, FocusTimerService::class.java).setAction(ACTION_CLOSE))

        /** Phase 10: resume a timer that was running when the phone restarted. */
        fun restoreAfterBoot(context: Context) {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val end = prefs.getLong(KEY_END, 0)
            if (end <= System.currentTimeMillis()) {
                prefs.edit().clear().apply()
                return
            }
            val secondsLeft = ((end - System.currentTimeMillis()) / 1000).toInt()
            start(context, secondsLeft)
            Log.i("FocusLauncher", "Timer restored with $secondsLeft s left")
        }
    }
}
