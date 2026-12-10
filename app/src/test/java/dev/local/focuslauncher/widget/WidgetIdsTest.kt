// WidgetIdsTest.kt - Change 4: JVM unit tests for the saved-widget-id rules (no Android needed):
// which old widget is deleted after a change, when a dead id is cleared, and a place/change/remove walk-through.

package dev.local.focuslauncher.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetIdsTest {

    @Test fun replace_deletesTheOldWidget() {
        assertEquals(3, WidgetIds.idToDeleteAfterReplace(oldId = 3, newId = 4))
    }

    @Test fun replace_withNoOldWidget_deletesNothing() {
        assertEquals(WidgetIds.NONE, WidgetIds.idToDeleteAfterReplace(oldId = 0, newId = 4))
    }

    @Test fun replace_withTheSameId_deletesNothing() {
        assertEquals(WidgetIds.NONE, WidgetIds.idToDeleteAfterReplace(oldId = 4, newId = 4))
    }

    @Test fun replace_ignoresNegativeOldIds() {
        assertEquals(WidgetIds.NONE, WidgetIds.idToDeleteAfterReplace(oldId = -1, newId = 4))
    }

    @Test fun deadId_isClearedOnlyWhileItIsStillSaved() {
        assertTrue(WidgetIds.shouldClearDead(savedId = 5, deadId = 5))
        // the user picked a replacement (id 9) while the dead check ran: do NOT wipe it
        assertFalse(WidgetIds.shouldClearDead(savedId = 9, deadId = 5))
        // nothing saved, or nothing dead: nothing to clear
        assertFalse(WidgetIds.shouldClearDead(savedId = 0, deadId = 5))
        assertFalse(WidgetIds.shouldClearDead(savedId = 0, deadId = 0))
        assertFalse(WidgetIds.shouldClearDead(savedId = 5, deadId = 0))
    }

    @Test fun isDead_needsASavedIdAndAMissingProvider() {
        assertTrue(WidgetIds.isDead(savedId = 5, providerExists = false))
        assertFalse(WidgetIds.isDead(savedId = 5, providerExists = true))
        assertFalse(WidgetIds.isDead(savedId = 0, providerExists = false))
    }

    /** A tiny model of what WidgetHostManager + SettingsRepository do, built only from the pure rules. */
    private class FakeStore {
        var saved = WidgetIds.NONE
        val deletedFromHost = mutableListOf<Int>()

        fun saveChosen(newId: Int) {
            val old = saved
            saved = newId
            val toDelete = WidgetIds.idToDeleteAfterReplace(old, newId)
            if (toDelete != WidgetIds.NONE) deletedFromHost += toDelete
        }

        fun cancelPicker(allocatedId: Int) { deletedFromHost += allocatedId }   // discardId; saved is untouched

        fun removeCurrent() {
            val old = saved
            saved = WidgetIds.NONE
            if (old != WidgetIds.NONE) deletedFromHost += old
        }

        fun removeDead(deadId: Int) {
            if (WidgetIds.shouldClearDead(saved, deadId)) { deletedFromHost += saved; saved = WidgetIds.NONE }
        }
    }

    @Test fun place_change_cancel_remove_walkThrough() {
        val s = FakeStore()
        s.saveChosen(3)                                   // place
        assertEquals(3, s.saved)
        s.cancelPicker(4)                                 // start a change, cancel: old widget stays
        assertEquals(3, s.saved)
        assertEquals(listOf(4), s.deletedFromHost)        // only the unused new id was freed
        s.saveChosen(5)                                   // change for real
        assertEquals(5, s.saved)
        assertEquals(listOf(4, 3), s.deletedFromHost)     // old widget 3 deleted only now
        s.removeCurrent()                                 // remove
        assertEquals(WidgetIds.NONE, s.saved)             // cleared: placeholder shows again
        assertEquals(listOf(4, 3, 5), s.deletedFromHost)
        s.removeCurrent()                                 // removing again is harmless
        assertEquals(WidgetIds.NONE, s.saved)
        assertEquals(listOf(4, 3, 5), s.deletedFromHost)
    }

    @Test fun deadCleanup_doesNotWipeAFreshPick() {
        val s = FakeStore()
        s.saveChosen(3)
        s.saveChosen(8)       // user replaced it ...
        s.removeDead(3)       // ... a late dead-check for the OLD id arrives
        assertEquals(8, s.saved)
    }

    @Test fun deadCleanup_clearsTheDeadWidget() {
        val s = FakeStore()
        s.saveChosen(3)
        s.removeDead(3)
        assertEquals(WidgetIds.NONE, s.saved)
    }
}
