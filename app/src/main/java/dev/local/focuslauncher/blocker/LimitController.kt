// LimitController.kt - the usage-limit rules (Phase 8 / SPEC §6):
// app opened from search with a chosen time -> closes when time runs out,
// then cooldown for the full chosen time starting when the user leaves the app
// (even early). Tab 1 dock apps are never limited. DEBUG_UNLOCK clears everything.

package dev.local.focuslauncher.blocker

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import dev.local.focuslauncher.data.db.AppCooldown
import dev.local.focuslauncher.data.db.AppDatabase
import dev.local.focuslauncher.data.settings.SettingsRepository
import dev.local.focuslauncher.receiver.LimitAlarmReceiver
import dev.local.focuslauncher.service.FocusAccessibilityService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object LimitController {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** package -> chosen deadline (epoch millis). Empty when not armed. */
    private val deadlines = mutableMapOf<String, Long>()

    /** package -> chosen limit minutes while armed (needed for the leave-early cooldown). */
    private val armedMinutes = mutableMapOf<String, Int>()

    /** Track the previous foreground app so "left the app" is detectable. */
    @Volatile var lastForeground: String? = null

    init {
        // Escape hatch (debug DEBUG_UNLOCK): drop every limit and cancel EVERY per-app alarm
        EmergencyReset.register("limit") { ctx ->
            val armed = deadlines.keys + armedMinutes.keys
            deadlines.clear(); armedMinutes.clear()
            scope.launch {
                AppDatabase.get(ctx).cooldownDao().clearAll()
                armed.forEach { cancelAlarm(ctx, it) }
            }
        }
    }

    /** ms left in cooldown for pkg, or 0 if none. */
    suspend fun cooldownLeftMillis(context: Context, pkg: String): Long {
        val c = AppDatabase.get(context).cooldownDao().get(pkg) ?: return 0
        return (c.cooldownUntilMillis - System.currentTimeMillis()).coerceAtLeast(0)
    }

    /** User picked a time for pkg: arm the countdown and schedule the close alarm. */
    fun arm(context: Context, pkg: String, minutes: Int) {
        val until = System.currentTimeMillis() + minutes * 60_000L
        deadlines[pkg] = until
        armedMinutes[pkg] = minutes
        scheduleAlarm(context, pkg, until)
        Log.i("FocusLauncher", "Limit armed: $pkg for $minutes min")
    }

    /** Called by the AccessibilityService on every foreground change. */
    fun onForeground(context: Context, newPkg: String) {
        // Review fix 7: keyboard (any enabled IME) and system UI do NOT count as
        // "left the app" — typing or pulling the shade must not start the cooldown.
        // Our own launcher is NOT ignored, so going Home still ends the limit.
        if (EventFilter.isIgnored(context, newPkg)) return
        val prev = lastForeground
        lastForeground = newPkg

        // SPEC §6: an app in cooldown must not stay open, whichever way it was started
        // (notification, Recents, shortcut). Tab 1 apps and our own app are never limited.
        if (newPkg != context.packageName && deadlines[newPkg] == null &&
            newPkg !in Blocker.allowedDockApps) {
            enforceCooldown(context, newPkg)
        }

        val prevDeadline = deadlines[prev]
        if (prev != null && prevDeadline != null) {
            // Left the limited app: cooldown starts NOW for the FULL chosen time (even if early)
            if (System.currentTimeMillis() < prevDeadline) {
                leaveAppEarly(context, prev)
            }
        }

        // Time ran out while inside the limited app (alarm also fires, this is the fallback)
        if (System.currentTimeMillis() >= (deadlines[newPkg] ?: Long.MAX_VALUE)) {
            closeAndCooldown(context, newPkg)
        }
    }

    /** The deadline alarm fired: if the app is (still) open, close it and start the cooldown. */
    fun onDeadlineFired(context: Context, pkg: String) {
        val deadline = deadlines[pkg] ?: return
        if (lastForeground != pkg) {
            // The app was never opened (or is not in front): don't close whatever else is open
            deadlines.remove(pkg); armedMinutes.remove(pkg); cancelAlarm(context, pkg)
            return
        }
        if (System.currentTimeMillis() >= deadline) {
            closeAndCooldown(context, pkg)
        }
    }

    private fun enforceCooldown(context: Context, pkg: String) {
        val app = context.applicationContext
        scope.launch {
            val left = cooldownLeftMillis(app, pkg)
            if (left <= 0) return@launch
            if (!SettingsRepository(app).settings.first().limitEnabled) return@launch
            withContext(Dispatchers.Main) {
                if (lastForeground != pkg) return@withContext
                FocusAccessibilityService.instance?.performGlobalAction(
                    android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_HOME
                )
                val min = ((left + 59_999) / 60_000).toInt()
                android.widget.Toast.makeText(app, "Blocked for $min more minutes", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun leaveAppEarly(context: Context, pkg: String) {
        val minutes = armedMinutes[pkg] ?: return
        deadlines.remove(pkg)
        armedMinutes.remove(pkg)
        cancelAlarm(context, pkg)
        setCooldown(context, pkg, minutes)
        Log.i("FocusLauncher", "Left $pkg early; cooldown $minutes min")
    }

    private fun closeAndCooldown(context: Context, pkg: String) {
        val minutes = armedMinutes.remove(pkg) ?: return
        deadlines.remove(pkg)
        cancelAlarm(context, pkg)
        setCooldown(context, pkg, minutes)
        // Send the user back to Tab 1 (HOME); only possible with Accessibility on
        FocusAccessibilityService.instance?.performGlobalAction(
            android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_HOME
        )
        Log.i("FocusLauncher", "Limit over: $pkg closed, cooldown $minutes min")
    }

    private fun setCooldown(context: Context, pkg: String, minutes: Int) {
        val until = System.currentTimeMillis() + minutes * 60_000L
        scope.launch {
            AppDatabase.get(context).cooldownDao().upsert(AppCooldown(pkg, until))
        }
    }

    private fun scheduleAlarm(context: Context, pkg: String, atMillis: Long) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pendingIntent(context, pkg))
    }

    private fun cancelAlarm(context: Context, pkg: String) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        am.cancel(pendingIntent(context, pkg))
    }

    // Review fix 8: every app gets its own PendingIntent — a per-app requestCode AND a
    // per-app data Uri (extras alone do NOT make PendingIntents differ, so all apps used
    // to share alarm #2001 and arming a second app overwrote the first one's alarm).
    private fun pendingIntent(context: Context, pkg: String): PendingIntent =
        PendingIntent.getBroadcast(
            context, pkg.hashCode(),
            Intent(context, LimitAlarmReceiver::class.java)
                .setData(android.net.Uri.parse("focuslauncher://limit/$pkg"))
                .putExtra("pkg", pkg),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
}
