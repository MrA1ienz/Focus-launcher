// LimitRules.kt - pure timing rules for the usage limit (no Android APIs; JVM-tested).
// Session model (BUG 1 fix, E-133): the timer starts when the limited app comes to the
// foreground; when the session reaches the chosen limit the app is closed and the cooldown
// starts; during the cooldown the app cannot open; after it a new session can start.
// A cooldown is stored as an ABSOLUTE wall-clock end time, so a phone restart during a
// cooldown keeps it (the decision only depends on the stored instant, not the process).

package dev.local.focuslauncher.blocker

object LimitRules {

    const val MINUTES_TO_MILLIS = 60_000L

    /** ms left in a cooldown, 0 when there is none or it is over (stale row never blocks). */
    fun cooldownLeftMillis(nowMillis: Long, cooldownUntilMillis: Long?): Long =
        ((cooldownUntilMillis ?: 0L) - nowMillis).coerceAtLeast(0L)

    /** True while the cooldown still blocks the app. */
    fun isCooldownActive(nowMillis: Long, cooldownUntilMillis: Long?): Boolean =
        cooldownLeftMillis(nowMillis, cooldownUntilMillis) > 0L

    /** Absolute session deadline: session start + the chosen limit. */
    fun sessionDeadlineMillis(sessionStartMillis: Long, limitMinutes: Int): Long =
        sessionStartMillis + limitMinutes * MINUTES_TO_MILLIS

    /** True when the session has reached its limit and the app must be closed. No history (null) never fires. */
    fun limitReached(nowMillis: Long, sessionDeadlineMillis: Long?): Boolean =
        sessionDeadlineMillis != null && nowMillis >= sessionDeadlineMillis

    /** Absolute cooldown end: starts when the session ends (limit fired, or left early). */
    fun cooldownEndMillis(sessionEndMillis: Long, waitMinutes: Int): Long =
        sessionEndMillis + waitMinutes * MINUTES_TO_MILLIS

    /** FEATURE 1B: whole minutes 1-120, or null when the typed wait time is invalid. */
    fun parseWaitMinutes(raw: String): Int? =
        raw.trim().toIntOrNull()?.takeIf { it in 1..120 }
}
