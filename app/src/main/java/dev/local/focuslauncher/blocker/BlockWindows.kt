// BlockWindows.kt - PURE functions for the daily block window (no Android imports).
// Split out of BlockScheduler (review fix 6) so the midnight-crossing logic can be
// checked without a device: selfTest() asserts the required cases and can run on the JVM.

package dev.local.focuslauncher.blocker

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

object BlockWindows {

    const val DAY_MIN = 24 * 60
    const val DAY_MS = DAY_MIN * 60_000L

    /** Window length in minutes; start == end wraps to a full day (not 0). */
    fun windowMinutes(startMin: Int, endMin: Int): Int =
        ((endMin - startMin) % DAY_MIN).let { if (it <= 0) it + DAY_MIN else it }

    /** The decision for "now", considering BOTH the window that started yesterday and today's. */
    data class Plan(
        val activeNow: Boolean,
        val endOfActiveMillis: Long,   // end alarm while active (yesterday's or today's window)
        val nextStartMillis: Long,     // the next daily start alarm
        val nextEndMillis: Long,       // the end alarm belonging to nextStartMillis
    )

    fun plan(nowMillis: Long, startMin: Int, endMin: Int, zone: ZoneId, today: LocalDate): Plan {
        val windowMs = windowMinutes(startMin, endMin) * 60_000L
        val todayStart = atMillis(today, startMin, zone)
        val yesterdayStart = todayStart - DAY_MS
        val yesterdayEnd = yesterdayStart + windowMs
        val todayEnd = todayStart + windowMs

        return when {
            // Still inside the window that STARTED YESTERDAY (e.g. 22:00-06:00 at 02:00)
            nowMillis >= yesterdayStart && nowMillis < yesterdayEnd -> Plan(
                activeNow = true,
                endOfActiveMillis = yesterdayEnd,
                nextStartMillis = todayStart,
                nextEndMillis = todayEnd,
            )
            // Inside TODAY'S window
            nowMillis >= todayStart && nowMillis < todayEnd -> Plan(
                activeNow = true,
                endOfActiveMillis = todayEnd,
                nextStartMillis = todayStart + DAY_MS,
                nextEndMillis = todayEnd + DAY_MS,
            )
            // Between windows: the next start is today's if still ahead, else tomorrow's
            else -> {
                val nextStart = if (nowMillis < todayStart) todayStart else todayStart + DAY_MS
                Plan(
                    activeNow = false,
                    endOfActiveMillis = 0,
                    nextStartMillis = nextStart,
                    nextEndMillis = nextStart + windowMs,
                )
            }
        }
    }

    fun atMillis(day: LocalDate, minutesOfDay: Int, zone: ZoneId): Long =
        day.atTime(LocalTime.of(minutesOfDay / 60, minutesOfDay % 60))
            .atZone(zone).toInstant().toEpochMilli()

    /**
     * JVM-runnable checks (no JUnit needed — `check()` throws). Covers 22:00-06:00 at
     * 23:00 / 02:00 / 07:00 and 09:00-21:00 at 08:00 / 12:00 / 22:00.
     */
    fun selfTest() {
        val zone = ZoneId.of("UTC")
        val today = LocalDate.of(2026, 12, 9)
        fun at(hour: Int, min: Int = 0) = atMillis(today, hour * 60 + min, zone)

        // 22:00-06:00 (crosses midnight)
        val p1 = plan(at(23), 22 * 60, 6 * 60, zone, today)
        check(p1.activeNow) { "22-06 @23:00 must be active" }
        check(p1.endOfActiveMillis == at(6) + DAY_MS) { "22-06 @23:00 ends 06:00 tomorrow" }
        check(p1.nextStartMillis == at(22)) { "22-06 @23:00 next start today 22:00" }

        val p2 = plan(at(2), 22 * 60, 6 * 60, zone, today)
        check(p2.activeNow) { "22-06 @02:00 must be active (yesterday's window)" }
        check(p2.endOfActiveMillis == at(6)) { "22-06 @02:00 ends today 06:00" }
        check(p2.nextStartMillis == at(22)) { "22-06 @02:00 next start today 22:00" }

        val p3 = plan(at(7), 22 * 60, 6 * 60, zone, today)
        check(!p3.activeNow) { "22-06 @07:00 must be inactive" }
        check(p3.nextStartMillis == at(22)) { "22-06 @07:00 next start today 22:00" }

        // 09:00-21:00 (same day)
        val p4 = plan(at(8), 9 * 60, 21 * 60, zone, today)
        check(!p4.activeNow) { "09-21 @08:00 must be inactive" }
        check(p4.nextStartMillis == at(9)) { "09-21 @08:00 next start today 09:00" }

        val p5 = plan(at(12), 9 * 60, 21 * 60, zone, today)
        check(p5.activeNow) { "09-21 @12:00 must be active" }
        check(p5.endOfActiveMillis == at(21)) { "09-21 @12:00 ends today 21:00" }
        check(p5.nextStartMillis == at(9) + DAY_MS) { "09-21 @12:00 next start tomorrow 09:00" }

        val p6 = plan(at(22), 9 * 60, 21 * 60, zone, today)
        check(!p6.activeNow) { "09-21 @22:00 must be inactive" }
        check(p6.nextStartMillis == at(9) + DAY_MS) { "09-21 @22:00 next start tomorrow 09:00" }
    }
}
