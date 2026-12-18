// LimitController.kt - the usage-limit rules (Phase 8 / SPEC §6, session model per E-133):
// app opened from search with a chosen time -> the session timer starts when the app comes
// to the foreground; when the session reaches the limit the app is closed (HOME) and the
// cooldown starts; leaving early also starts the cooldown. Transient system windows
// (permission dialogs, phone calls, AOD, keyguard) do NOT count as leaving. Tab 1 dock
// apps are never limited. DEBUG_UNLOCK clears everything. Timing maths lives in LimitRules.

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

    /** What the "limit reached" pop-up shows (FEATURE 1A): app, used minutes, wait, unlock time. */
    data class LimitReachedInfo(
        val pkg: String,
        val usedMinutes: Int,
        val waitMinutes: Int,
        val cooldownUntilMillis: Long,
    )

    /** One-shot pop-up event, cleared when the user taps OK / turns the limit off. */
    val limitReached = kotlinx.coroutines.flow.MutableStateFlow<LimitReachedInfo?>(null)

    /** package -> absolute session deadline while a session runs. Empty when not in a session. */
    private val deadlines = mutableMapOf<String, Long>()

    /** package -> chosen limit minutes while armed (session may not have started yet). */
    private val armedMinutes = mutableMapOf<String, Int>()

    /** Track the previous foreground app so "left the app" is detectable. */
    @Volatile var lastForeground: String? = null

    init {
        // Escape hatch (debug DEBUG_UNLOCK): drop every limit and cancel EVERY per-app alarm
        EmergencyReset.register("limit") { ctx ->
            val armed = deadlines.keys + armedMinutes.keys
            deadlines.clear(); armedMinutes.clear()
            limitReached.value = null
            scope.launch {
                AppDatabase.get(ctx).cooldownDao().clearAll()
                armed.forEach { cancelAlarm(ctx, it) }
            }
        }
    }

    /** ms left in cooldown for pkg, or 0 if none (pure maths in LimitRules). */
    suspend fun cooldownLeftMillis(context: Context, pkg: String): Long {
        val c = AppDatabase.get(context).cooldownDao().get(pkg) ?: return 0
        return LimitRules.cooldownLeftMillis(System.currentTimeMillis(), c.cooldownUntilMillis)
    }

    /** User picked a time for pkg: arm it. The session timer starts when the app comes to the foreground. */
    fun arm(context: Context, pkg: String, minutes: Int) {
        armedMinutes[pkg] = minutes
        deadlines.remove(pkg)
        // Fallback alarm at now+limit (old behaviour): if the app never reaches the
        // foreground it just clears the arm. A real session re-arms on its first event.
        scheduleAlarm(context, pkg, LimitRules.sessionDeadlineMillis(System.currentTimeMillis(), minutes))
        Log.i("FocusLauncher", "Limit armed: $pkg for $minutes min (session starts in foreground)")
    }

    /** Called by the AccessibilityService on every foreground change. */
    fun onForeground(context: Context, newPkg: String) {
        // E-133: only REAL app switches count. Transient system windows (permission
        // dialogs, phone calls, AOD, keyguard) and the keyboard are filtered out, so they
        // neither start the session nor "leave" it.
        if (EventFilter.isIgnored(context, newPkg)) return
        val prev = lastForeground
        lastForeground = newPkg

        // Session start: an armed app came to the foreground — the timer starts NOW
        val limit = armedMinutes[newPkg]
        if (limit != null && deadlines[newPkg] == null && newPkg != context.packageName) {
            startSession(context, newPkg, limit)
        }

        // SPEC §6: an app in cooldown must not stay open, whichever way it was started
        // (notification, Recents, shortcut). Tab 1 apps and our own app are never limited.
        if (newPkg != context.packageName && deadlines[newPkg] == null &&
            armedMinutes[newPkg] == null && newPkg !in Blocker.allowedDockApps) {
            enforceCooldown(context, newPkg)
        }

        val prevDeadline = deadlines[prev]
        if (prev != null && prevDeadline != null) {
            // Left the limited app: the session ends NOW and the cooldown starts
            // (covers leaving early AND a late alarm after the deadline already passed).
            endSession(context, prev)
        }

        // Time ran out while inside the limited app (alarm also fires, this is the fallback)
        if (LimitRules.limitReached(System.currentTimeMillis(), deadlines[newPkg])) {
            closeAndCooldown(context, newPkg)
        }
    }

    /** The deadline alarm fired: close a running session; a never-started one just clears the arm. */
    fun onDeadlineFired(context: Context, pkg: String) {
        val deadline = deadlines[pkg]
        if (deadline == null) {
            // The app never came to the foreground: drop the stale arm, no cooldown
            armedMinutes.remove(pkg)
            return
        }
        if (lastForeground != pkg) {
            // Session already ended (endSession removed the deadline) or app not in front:
            // don't close whatever else is open
            deadlines.remove(pkg); armedMinutes.remove(pkg)
            return
        }
        if (System.currentTimeMillis() >= deadline) {
            closeAndCooldown(context, pkg)
        }
    }

    private fun startSession(context: Context, pkg: String, limitMinutes: Int) {
        val deadline = LimitRules.sessionDeadlineMillis(System.currentTimeMillis(), limitMinutes)
        deadlines[pkg] = deadline
        scheduleAlarm(context, pkg, deadline)
        Log.i("FocusLauncher", "Limit session started: $pkg, $limitMinutes min")
    }

    private fun enforceCooldown(context: Context, pkg: String) {
        val app = context.applicationContext
        scope.launch {
            val left = cooldownLeftMillis(app, pkg)
            if (left <= 0) return@launch
            if (!SettingsRepository(app).settings.first().limitEnabled) return@launch
            withContext(Dispatchers.Main) {
                if (lastForeground != pkg) return@withContext
                // BUG 2 (E-134): no actions while the screen is off / keyguard locked
                if (!ScreenGuard.canAct(app)) return@withContext
                FocusAccessibilityService.instance?.performGlobalAction(
                    android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_HOME
                )
                val min = ((left + 59_999) / 60_000).toInt()
                android.widget.Toast.makeText(app, "Blocked for $min more minutes", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    /** Session ended by leaving the app (early or after a late alarm): cooldown starts now. */
    private fun endSession(context: Context, pkg: String) {
        val minutes = armedMinutes.remove(pkg) ?: return
        deadlines.remove(pkg)
        cancelAlarm(context, pkg)
        val app = context.applicationContext
        scope.launch {
            // FEATURE 1B: the cooldown is its own setting ("wait after limit"), not the limit
            val wait = SettingsRepository(app).settings.first().waitMinutes.coerceAtLeast(1)
            AppDatabase.get(app).cooldownDao().upsert(
                AppCooldown(pkg, LimitRules.cooldownEndMillis(System.currentTimeMillis(), wait))
            )
        }
        Log.i("FocusLauncher", "Left $pkg; cooldown = wait setting")
    }

    /** Session reached its limit: close the app and start the cooldown (+ pop-up event). */
    private fun closeAndCooldown(context: Context, pkg: String) {
        val usedMinutes = armedMinutes.remove(pkg) ?: return
        deadlines.remove(pkg)
        cancelAlarm(context, pkg)
        val app = context.applicationContext
        scope.launch {
            // FEATURE 1B: the cooldown is its own setting ("wait after limit"), not the limit
            val wait = SettingsRepository(app).settings.first().waitMinutes.coerceAtLeast(1)
            val until = LimitRules.cooldownEndMillis(System.currentTimeMillis(), wait)
            AppDatabase.get(app).cooldownDao().upsert(AppCooldown(pkg, until))
            limitReached.value = LimitReachedInfo(pkg, usedMinutes, wait, until)
        }
        // Send the user back to Tab 1 (HOME); only possible with Accessibility on.
        // BUG 2 (E-134): the state (cooldown) is written either way, but no action may
        // happen while the screen is off or the keyguard is locked.
        if (ScreenGuard.canAct(app)) {
            FocusAccessibilityService.instance?.performGlobalAction(
                android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_HOME
            )
        }
        Log.i("FocusLauncher", "Limit over: $pkg closed, cooldown = wait setting")
    }

    /**
     * FEATURE 1A: "Turn off usage limit" from the pop-up — saves the setting as off and
     * clears every active cooldown (and armed sessions) immediately.
     */
    fun turnOff(context: Context) {
        val app = context.applicationContext
        val armed = deadlines.keys + armedMinutes.keys
        deadlines.clear(); armedMinutes.clear()
        limitReached.value = null
        scope.launch {
            armed.forEach { cancelAlarm(app, it) }
            AppDatabase.get(app).cooldownDao().clearAll()
            SettingsRepository(app).setLimitEnabled(false)
        }
        Log.i("FocusLauncher", "Usage limit turned off from pop-up; cooldowns cleared")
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
