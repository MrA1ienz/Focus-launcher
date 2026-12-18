// LimitRulesTest.kt - JVM tests for the pure usage-limit timing rules (BUG 1 fix, E-133).
// Covers: no history = allowed; the limit fires only after the FULL limit; the cooldown
// blocks for EXACTLY the chosen wait; reopening after the cooldown is allowed; a phone
// restart during a cooldown keeps it (absolute wall-clock end time).

package dev.local.focuslauncher.blocker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LimitRulesTest {

    private val T0 = 1_700_000_000_000L // arbitrary fixed "now" (epoch millis)

    // --- opening with no history is allowed ---

    @Test
    fun `no cooldown record means the app opens`() {
        assertFalse(LimitRules.isCooldownActive(T0, null))
        assertEquals(0L, LimitRules.cooldownLeftMillis(T0, null))
        // and with no session, the limit can never fire
        assertFalse(LimitRules.limitReached(T0, null))
    }

    @Test
    fun `a stale cooldown row with a past end time does not block`() {
        assertFalse(LimitRules.isCooldownActive(T0, T0 - 1))
        assertEquals(0L, LimitRules.cooldownLeftMillis(T0, 0L))
    }

    // --- the limit fires only after the full limit ---

    @Test
    fun `session deadline is session start plus the chosen limit in minutes`() {
        assertEquals(T0 + 15 * 60_000L, LimitRules.sessionDeadlineMillis(T0, 15))
        assertEquals(T0 + 1 * 60_000L, LimitRules.sessionDeadlineMillis(T0, 1))
        assertEquals(T0 + 120 * 60_000L, LimitRules.sessionDeadlineMillis(T0, 120))
    }

    @Test
    fun `limit does not fire one millisecond before the deadline`() {
        val deadline = LimitRules.sessionDeadlineMillis(T0, 15)
        assertFalse(LimitRules.limitReached(deadline - 1, deadline))
    }

    @Test
    fun `limit fires exactly at the deadline`() {
        val deadline = LimitRules.sessionDeadlineMillis(T0, 15)
        assertTrue(LimitRules.limitReached(deadline, deadline))
        assertTrue(LimitRules.limitReached(deadline + 60_000, deadline))
    }

    // --- the cooldown blocks for exactly the chosen wait ---

    @Test
    fun `cooldown end is leave time plus the wait minutes`() {
        assertEquals(T0 + 5 * 60_000L, LimitRules.cooldownEndMillis(T0, 5))
        assertEquals(T0 + 2 * 60_000L, LimitRules.cooldownEndMillis(T0, 2))
        assertEquals(T0 + 120 * 60_000L, LimitRules.cooldownEndMillis(T0, 120))
    }

    @Test
    fun `cooldown still blocks one millisecond before its end`() {
        val end = LimitRules.cooldownEndMillis(T0, 5)
        assertTrue(LimitRules.isCooldownActive(end - 1, end))
        assertEquals(1L, LimitRules.cooldownLeftMillis(end - 1, end))
    }

    @Test
    fun `cooldown expires exactly at its end`() {
        val end = LimitRules.cooldownEndMillis(T0, 5)
        assertFalse(LimitRules.isCooldownActive(end, end))
        assertEquals(0L, LimitRules.cooldownLeftMillis(end, end))
    }

    // --- reopening after the cooldown is allowed ---

    @Test
    fun `reopening after the full cooldown is allowed`() {
        val end = LimitRules.cooldownEndMillis(T0, 10)
        val later = end + 1
        assertFalse(LimitRules.isCooldownActive(later, end))
        // and a fresh session can then be armed and runs its full limit again
        val deadline = LimitRules.sessionDeadlineMillis(later, 15)
        assertFalse(LimitRules.limitReached(later, deadline))
        assertTrue(LimitRules.limitReached(later + 15 * 60_000L, deadline))
    }

    // --- a phone restart during a cooldown keeps it ---

    @Test
    fun `cooldown decision depends only on the stored absolute time, not the process`() {
        // The cooldown was written at T0 with a 5-minute wait; the process dies and a new
        // one evaluates the same Room row at any later moment — same decision either way.
        val end = LimitRules.cooldownEndMillis(T0, 5)
        val justAfterRestart = T0 + 1_000
        val stillBlockedAtRestart = LimitRules.isCooldownActive(justAfterRestart, end)
        val checkedLaterInNewProcess = LimitRules.isCooldownActive(T0 + 60_000, end)
        val afterCooldownInNewProcess = LimitRules.isCooldownActive(end + 60_000, end)
        assertTrue(stillBlockedAtRestart)
        assertTrue(checkedLaterInNewProcess)
        assertFalse(afterCooldownInNewProcess)
    }

    // --- minutes / milliseconds conversion sanity ---

    @Test
    fun `minutes convert to milliseconds without truncation`() {
        assertEquals(60_000L, 1 * LimitRules.MINUTES_TO_MILLIS)
        assertEquals(900_000L, 15 * LimitRules.MINUTES_TO_MILLIS)
        assertEquals(7_200_000L, 120 * LimitRules.MINUTES_TO_MILLIS)
    }

    // --- FEATURE 1B: custom wait time validation ---

    @Test
    fun `custom wait accepts whole minutes 1 to 120`() {
        assertEquals(1, LimitRules.parseWaitMinutes("1"))
        assertEquals(7, LimitRules.parseWaitMinutes(" 7 "))
        assertEquals(120, LimitRules.parseWaitMinutes("120"))
    }

    @Test
    fun `custom wait rejects empty, non-numeric, 0 and over 120 input`() {
        assertEquals(null, LimitRules.parseWaitMinutes(""))
        assertEquals(null, LimitRules.parseWaitMinutes("abc"))
        assertEquals(null, LimitRules.parseWaitMinutes("0"))
        assertEquals(null, LimitRules.parseWaitMinutes("121"))
        assertEquals(null, LimitRules.parseWaitMinutes("1.5"))
    }
}
