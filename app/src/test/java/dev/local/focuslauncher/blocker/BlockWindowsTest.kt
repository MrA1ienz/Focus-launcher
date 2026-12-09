// BlockWindowsTest.kt - FIX C: JVM unit tests for BlockWindows.plan().
// Pure Java-time tests (no Android). Note: the old selfTest() expected that for
// 22:00-06:00 at 23:00 the next START is TODAY 22:00 - that was wrong: today's
// window is already running, so the next START is TOMORROW 22:00.
// FIX D adds DST coverage: Europe/London 2026-03-29 (clocks go forward, 23-hour day).

package dev.local.focuslauncher.blocker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class BlockWindowsTest {

    // A plain zone with no DST change on the test dates (FIX D has its own DST test)
    private val zone = ZoneId.of("Europe/Berlin")

    private fun at(zone: ZoneId, day: LocalDate, h: Int, m: Int): Long =
        LocalDateTime.of(day, LocalTime.of(h, m)).atZone(zone).toInstant().toEpochMilli()

    private fun at(day: LocalDate, h: Int, m: Int): Long = at(zone, day, h, m)

    /** What the scheduler sets, mirroring BlockScheduler.schedule()'s two branches. */
    private fun schedulerAlarms(p: BlockPlan): List<Pair<String, Long>> =
        if (p.activeNow) {
            listOf("END" to p.activeEndMillis, "START" to p.nextStartMillis)
        } else {
            listOf("START" to p.nextStartMillis, "END" to p.nextEndMillis)
        }

    // ---- 22:00-06:00 (crosses midnight) ----

    @Test
    fun `2200-0600 at 2300 is active, next start is TOMORROW 2200`() {
        val day = LocalDate.of(2026, 6, 10)
        val p = BlockWindows.plan(zone, at(day, 23, 0), 22 * 60, 6 * 60)
        assertTrue(p.activeNow)
        assertEquals(at(day.plusDays(1), 6, 0), p.activeEndMillis)
        assertEquals(at(day.plusDays(1), 22, 0), p.nextStartMillis) // corrected expectation
        assertEquals(at(day.plusDays(2), 6, 0), p.nextEndMillis)
    }

    @Test
    fun `2200-0600 at 0200 is still yesterday's window, ends today 0600`() {
        val day = LocalDate.of(2026, 6, 10)
        val p = BlockWindows.plan(zone, at(day, 2, 0), 22 * 60, 6 * 60)
        assertTrue(p.activeNow)
        assertEquals(at(day, 6, 0), p.activeEndMillis)
        assertEquals(at(day, 22, 0), p.nextStartMillis)
        assertEquals(at(day.plusDays(1), 6, 0), p.nextEndMillis)
    }

    @Test
    fun `2200-0600 at 0700 is idle, next window is tonight`() {
        val day = LocalDate.of(2026, 6, 10)
        val p = BlockWindows.plan(zone, at(day, 7, 0), 22 * 60, 6 * 60)
        assertFalse(p.activeNow)
        assertEquals(at(day, 22, 0), p.nextStartMillis)
        assertEquals(at(day.plusDays(1), 6, 0), p.nextEndMillis)
    }

    // ---- 09:00-21:00 ----

    @Test
    fun `0900-2100 at 0800 is idle, starts today 0900`() {
        val day = LocalDate.of(2026, 6, 10)
        val p = BlockWindows.plan(zone, at(day, 8, 0), 9 * 60, 21 * 60)
        assertFalse(p.activeNow)
        assertEquals(at(day, 9, 0), p.nextStartMillis)
        assertEquals(at(day, 21, 0), p.nextEndMillis)
    }

    @Test
    fun `0900-2100 at 1200 is active, ends today 2100`() {
        val day = LocalDate.of(2026, 6, 10)
        val p = BlockWindows.plan(zone, at(day, 12, 0), 9 * 60, 21 * 60)
        assertTrue(p.activeNow)
        assertEquals(at(day, 21, 0), p.activeEndMillis)
        assertEquals(at(day.plusDays(1), 9, 0), p.nextStartMillis)
    }

    @Test
    fun `0900-2100 at 2200 is idle, next start is TOMORROW 0900`() {
        val day = LocalDate.of(2026, 6, 10)
        val p = BlockWindows.plan(zone, at(day, 22, 0), 9 * 60, 21 * 60)
        assertFalse(p.activeNow)
        assertEquals(at(day.plusDays(1), 9, 0), p.nextStartMillis)
        assertEquals(at(day.plusDays(1), 21, 0), p.nextEndMillis)
    }

    // ---- exactly 12 hours (the maximum allowed by SPEC §8) ----

    @Test
    fun `exactly 12h window 0600-1800 is active at noon and ends today 1800`() {
        val day = LocalDate.of(2026, 6, 10)
        val p = BlockWindows.plan(zone, at(day, 12, 0), 6 * 60, 18 * 60)
        assertTrue(p.activeNow)
        assertEquals(at(day, 18, 0), p.activeEndMillis)
        assertEquals(at(day.plusDays(1), 6, 0), p.nextStartMillis)
    }

    // ---- FIX D: DST - Europe/London 2026-03-29, clocks go forward 01:00 -> 02:00 ----

    @Test
    fun `DST day - 0000-1200 window still ends at wall-clock 1200`() {
        val london = ZoneId.of("Europe/London")
        val day = LocalDate.of(2026, 3, 29) // 23-hour day
        val p = BlockWindows.plan(london, at(london, day, 0, 30), 0, 12 * 60)
        assertTrue("should be active at 00:30 on the DST day", p.activeNow)
        // END is 12:00 LOCAL (11:00 UTC), not start + 12*3600s of real time
        assertEquals(at(london, day, 12, 0), p.activeEndMillis)
        assertEquals(at(london, day.plusDays(1), 0, 0), p.nextStartMillis)
    }

    @Test
    fun `DST day - afternoon is idle and the next day maths still work`() {
        val london = ZoneId.of("Europe/London")
        val day = LocalDate.of(2026, 3, 29)
        val p = BlockWindows.plan(london, at(london, day, 13, 0), 0, 12 * 60)
        assertFalse(p.activeNow)
        assertEquals(at(london, day.plusDays(1), 0, 0), p.nextStartMillis)
        assertEquals(at(london, day.plusDays(1), 12, 0), p.nextEndMillis)
    }

    // ---- the scheduler sets exactly one START and one END, whatever the case ----

    @Test
    fun `every case yields exactly one START and one END alarm`() {
        val day = LocalDate.of(2026, 6, 10)
        val london = ZoneId.of("Europe/London")
        val dstDay = LocalDate.of(2026, 3, 29)
        // (zone, startMin, endMin, now) - each case is planned in the SAME zone as its timestamp
        data class Case(val zone: ZoneId, val startMin: Int, val endMin: Int, val now: Long)
        val cases = listOf(
            Case(zone, 22 * 60, 6 * 60, at(day, 23, 0)),
            Case(zone, 22 * 60, 6 * 60, at(day, 2, 0)),
            Case(zone, 22 * 60, 6 * 60, at(day, 7, 0)),
            Case(zone, 9 * 60, 21 * 60, at(day, 8, 0)),
            Case(zone, 9 * 60, 21 * 60, at(day, 12, 0)),
            Case(zone, 9 * 60, 21 * 60, at(day, 22, 0)),
            Case(zone, 6 * 60, 18 * 60, at(day, 12, 0)),
            Case(london, 0, 12 * 60, at(london, dstDay, 0, 30)),   // DST day cases too
            Case(london, 0, 12 * 60, at(london, dstDay, 13, 0)),
        )
        for (c in cases) {
            val plan = BlockWindows.plan(c.zone, c.now, c.startMin, c.endMin)
            val msg = "zone=${c.zone} start=${c.startMin} end=${c.endMin} now=${c.now}"
            val alarms = schedulerAlarms(plan)
            assertEquals(msg, 2, alarms.size)
            assertEquals(msg, 1, alarms.count { it.first == "START" })
            assertEquals(msg, 1, alarms.count { it.first == "END" })
            // every alarm lies in the future
            assertTrue(msg, alarms.all { it.second > c.now })
            // when active, the END alarm is the end of THIS window
            if (plan.activeNow) assertEquals(msg, plan.activeEndMillis, alarms.first { it.first == "END" }.second)
        }
    }
}
