// BlockWindows.kt - pure block-window maths (no Android APIs), so it can be unit-tested.
// Given the daily start/end times and "now", decides whether a block is active right now
// and which START/END alarms the scheduler must set. Tests: BlockWindowsTest (FIX C).

package dev.local.focuslauncher.blocker

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** What plan() decided. Times are epoch millis. */
data class BlockPlan(
    val activeNow: Boolean,
    val activeStartMillis: Long,   // start of the window that contains now (0 if none)
    val activeEndMillis: Long,     // end of the window that contains now (0 if none)
    val nextStartMillis: Long,     // the next window start after now
    val nextEndMillis: Long,       // end of that next window
)

object BlockWindows {

    /**
     * The block repeats every day: start time-of-day -> end time-of-day, at most 12 h
     * (SPEC §8), and it may cross midnight (22:00-06:00 runs into the next day).
     * Days are handled as LocalDates converted per day, NOT with +/- 24 h — a day can
     * be 23 or 25 hours around a DST change (FIX D).
     */
    fun plan(zone: ZoneId, nowMillis: Long, startMin: Int, endMin: Int): BlockPlan {
        // window length in wall-clock minutes; crossing midnight wraps (22:00-06:00 = 8 h)
        val durationMin = ((endMin - startMin + 24 * 60) % (24 * 60))

        fun startAt(day: LocalDate): Long =
            day.atTime(LocalTime.of(startMin / 60, startMin % 60)).atZone(zone).toInstant().toEpochMilli()

        /** End time-of-day, rolling into the next day when the window crosses midnight. */
        fun endAt(day: LocalDate): Long {
            val endMinOfDay = startMin + durationMin
            val day2 = if (endMinOfDay >= 24 * 60) day.plusDays(1) else day
            val t = endMinOfDay % (24 * 60)
            return day2.atTime(LocalTime.of(t / 60, t % 60)).atZone(zone).toInstant().toEpochMilli()
        }

        val today = LocalDate.ofInstant(Instant.ofEpochMilli(nowMillis), zone)

        var activeNow = false
        var activeStart = 0L
        var activeEnd = 0L
        var nextStart = 0L
        var nextEnd = 0L

        // yesterday's window may still be running past midnight (22:00-06:00 at 02:00)
        for (day in listOf(today.minusDays(1), today, today.plusDays(1))) {
            val s = startAt(day)
            val e = endAt(day)
            if (nowMillis >= s && nowMillis < e) {
                activeNow = true
                activeStart = s
                activeEnd = e
            }
            if (s > nowMillis && (nextStart == 0L || s < nextStart)) {
                nextStart = s
                nextEnd = e
            }
        }
        return BlockPlan(activeNow, activeStart, activeEnd, nextStart, nextEnd)
    }
}
